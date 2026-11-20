# IncidenciasCentro — API de incidencias del centro con JWT

Aplicación web para registrar y gestionar incidencias de un centro educativo (averías en aulas, problemas con equipos informáticos, etc.) mediante una **API REST en Spring Boot** autenticada con **JWT** y un **frontend básico en HTML y JavaScript**.

> [!NOTE]
> Este proyecto está en fase inicial. El presente `README.md` recoge la definición de la aplicación, la guía paso a paso para desarrollarla en orden y las secciones requeridas para la entrega, que se irán completando conforme avance la práctica.

---

## 1. Resumen de la aplicación y funcionalidades

La aplicación permite gestionar incidencias con tres niveles de acceso (`ROLE_USER`, `ROLE_TECNICO` y `ROLE_ADMIN`):

- **Incidencias**: cuentan como mínimo con `titulo`, `descripcion`, `fechaCreacion`, `estado` (`ABIERTA`, `EN_PROCESO`, `RESUELTA`) y `autor`.
- **Seguridad con JWT**:
  - Registro público asignando siempre `ROLE_USER` y cifrando contraseñas con **BCrypt**.
  - Login que devuelve un **JWT** firmado con una clave configurada en propiedades (incluye `id` de usuario, `roles`, expiración y un claim adicional no sensible).
  - Control de acceso en backend tanto por rol como por **autoría**: un `USER` solo puede consultar sus propias incidencias (listado y detalle por ID); `TECNICO` y `ADMIN` ven todas y cambian estados; solo `ADMIN` elimina incidencias y gestiona roles de usuarios.
- **Frontend básico (HTML + JS)**: interfaz web que almacena el JWT, lo envía en `Authorization: Bearer <token>`, adapta las vistas al rol y muestra los errores devueltos por la API.

---

## 2. Hoja de ruta paso a paso (orden recomendado)

Sigue estos pasos en orden para construir y entender cada capa de la aplicación sin prisas. Se recomienda hacer al menos un **commit en Git** al terminar cada paso importante.

### Paso 1: Configurar el proyecto Spring Boot y la base de datos
1. Revisar [`pom.xml`](pom.xml) para añadir `lombok` y `spring-boot-starter-security-oauth2-resource-server` junto a las dependencias ya configuradas (`spring-boot-starter-webmvc`, `spring-boot-starter-security`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `mariadb-java-client` y `jjwt` `0.13.0`), siguiendo el proyecto de ejemplo de clase.
2. Configurar [`src/main/resources/application.properties`](src/main/resources/application.properties) (conexión a MariaDB con `createDatabaseIfNotExist=true`, JPA/Hibernate con `ddl-auto=update` y propiedades `jwt.secret` y `jwt.expiration`).
3. Crear la estructura de paquetes por capas vista en clase: `entity`, `repository`, `dto`, `service`, `controller`, `config`, `exception`.

### Paso 2: Modelar la base de datos (Entidades y Repositorios)
1. Crear los enums `Rol` (`ROLE_USER`, `ROLE_TECNICO`, `ROLE_ADMIN`) y `EstadoIncidencia` (`ABIERTA`, `EN_PROCESO`, `RESUELTA`).
2. Crear la entidad `Usuario` (implementando `UserDetails` y con patrón `@Builder`) y su `UsuarioRepository`.
3. Crear la entidad `Incidencia` (con `@ManyToOne` hacia `Usuario` como autor) y su `IncidenciaRepository` (incluyendo consulta por autor para los usuarios básicos).

### Paso 3: Seguridad base, contraseñas, CORS y JWT
1. Configurar `PasswordEncoder` (`BCryptPasswordEncoder`), `AuthenticationManager` y `CustomUserDetailsService` para cargar usuarios desde la base de datos.
2. Implementar `JwtService`: generar el token con `jjwt` (`subject`, `issuer`, `issuedAt`, `expiration`, claim `roles` filtrando `ROLE_`, `id` de usuario y un claim extra no sensible) usando la clave leída desde `application.properties`.
3. Configurar `SecurityConfig` (`@EnableWebSecurity`, `@EnableMethodSecurity`) en modo `STATELESS`, habilitando CORS (`CorsConfig`), dejando públicas las rutas `/auth/**` y validando los JWT mediante `.oauth2ResourceServer(...)` con `NimbusJwtDecoder`, `JwtValidators` y `JwtAuthenticationConverter`.

### Paso 4: Registro y Login (`/auth`)
1. Crear DTOs de registro (`UsuarioRequest`), login (`LoginRequest`) y respuesta (`UsuarioResponse`).
2. Implementar `AuthService` y `AuthController`:
   - `POST /auth/register`: comprobar que el email no exista (`409 Conflict` si está repetido), cifrar contraseña con BCrypt y asignar **siempre** `ROLE_USER`.
   - `POST /auth/login`: autenticar credenciales con `AuthenticationManager` y devolver el JWT (`200 OK` o `401 Unauthorized` si fallan).

### Paso 5: Lógica y endpoints de Incidencias (`/incidencias`)
1. Crear DTOs de creación, respuesta y cambio de estado (evitar exponer entidades directamente ni datos sensibles del autor).
2. Implementar `IncidenciaService` y `IncidenciaController` (protegiendo permisos por rol con `@PreAuthorize` / `requestMatchers`):
   - **Crear**: tomar el autor desde la autenticación (`SecurityContextHolder` / `Authentication`), nunca desde el JSON del cliente; fecha automática (`@PrePersist`) y estado `ABIERTA`.
   - **Listar**: si el usuario tiene `ROLE_USER`, devolver solo sus incidencias; si es `TECNICO` o `ADMIN`, devolver todas.
   - **Consultar por ID (`GET /incidencias/{id}`)**: **Reto principal** — comprobar en el backend si el usuario es `TECNICO`/`ADMIN` o si `incidencia.autor.id` coincide con el del usuario autenticado; si no, lanzar excepción controlada que devuelva `403 Forbidden`.
   - **Cambiar estado**: restringido a `TECNICO` y `ADMIN`, validando el estado recibido.
   - **Eliminar**: restringido a `ADMIN`.

### Paso 6: Administración de usuarios y roles (`/usuarios`)
1. Implementar endpoints protegidos para `ROLE_ADMIN`:
   - `GET /usuarios`: listar usuarios sin contraseña.
   - `PATCH /usuarios/{id}/rol`: validar en backend que el rol sea admitido (`ROLE_USER`, `ROLE_TECNICO`, `ROLE_ADMIN`) y actualizarlo.

### Paso 7: Frontend básico (HTML + CSS + JS)
1. Crear la interfaz en `frontend/` (`index.html`, `css/styles.css`, `js/config.js`, `js/api.js`, `js/app.js`) siguiendo la estructura del proyecto de ejemplo: formularios de registro/login, almacenamiento del JWT en `localStorage`, envío en `Authorization: Bearer <token>`, panel de incidencias según rol, acciones de cambio de estado/borrado y panel de gestión de usuarios para `ADMIN`.
2. Mostrar de forma clara los mensajes de error (`400`, `401`, `403`, `404`, `409`) devueltos por la API y cerrar sesión automáticamente ante un `401`.

### Paso 8: Pruebas y comprobaciones del enunciado
1. Crear al menos 2 usuarios `USER`, 1 `TECNICO` (promovido por el admin) y 1 `ADMIN` (asignado inicialmente en BD).
2. Verificar con Postman/curl y con el frontend todas las comprobaciones de [`enunciado.md`](enunciado.md#comprobaciones) (incluida la persistencia de validez del token tras reiniciar la app con la misma clave).

### Paso 9: Reflexión teórica y preparación del vídeo de entrega
1. Investigar y redactar en este README la respuesta al apartado *Para pensar* (cambio de rol con JWT aún válido y alternativas para aplicarlo inmediatamente).
2. Preparar la demostración en Postman + frontend para responder las 3 preguntas del vídeo en YouTube.

---

## 3. Requisitos, instalación y ejecución

- **Requisitos previos**:
  - JDK 25+ (el proyecto compila con `java.version=25`).
  - Maven 3.9+ (o wrapper `./mvnw`).
  - Servidor **MariaDB** en ejecución para la base de datos de desarrollo.
- **Stack previsto según [`pom.xml`](pom.xml) y el proyecto de ejemplo de clase**:
  - **Spring Boot `4.2.0`** (`spring-boot-starter-webmvc`, `spring-boot-starter-security`, `spring-boot-starter-security-oauth2-resource-server`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation` y `spring-boot-starter-webmvc-test`).
  - **MariaDB**: `mariadb-java-client` (versión gestionada por Spring Boot).
  - **JWT**: `jjwt` `0.13.0` (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`) para generar tokens y `oauth2-resource-server` (`NimbusJwtDecoder`) para validarlos.
  - **Lombok**: para `@Builder`, getters/setters y constructores limpios.
- **Configuración**: pendiente de completar `src/main/resources/application.properties` con conexión a MariaDB, `jwt.secret` y `jwt.expiration`.
- **Ejecución backend**: `./mvnw spring-boot:run` (una vez completada la configuración en `application.properties`).
- **Ejecución frontend**: pendiente de implementar en `frontend/` (servible por ejemplo con `python3 -m http.server 5500` dentro de `frontend/`).

---

## 4. Endpoints principales (diseño previsto)

| Método | Ruta | Descripción | Permisos |
| --- | --- | --- | --- |
| `POST` | `/auth/register` | Registro de usuario (`ROLE_USER` fijo) | Público |
| `POST` | `/auth/login` | Inicio de sesión y obtención de JWT | Público |
| `POST` | `/incidencias` | Crear incidencia (autor tomado del JWT) | `USER`, `TECNICO`, `ADMIN` |
| `GET` | `/incidencias` | Listar incidencias (propias si `USER`, todas si `TECNICO`/`ADMIN`) | `USER`, `TECNICO`, `ADMIN` |
| `GET` | `/incidencias/{id}` | Ver detalle (si `USER`, solo si es autor; si no, `403`) | `USER` (propia), `TECNICO`, `ADMIN` |
| `PATCH` | `/incidencias/{id}/estado` | Cambiar estado (`ABIERTA`, `EN_PROCESO`, `RESUELTA`) | `TECNICO`, `ADMIN` |
| `DELETE` | `/incidencias/{id}` | Eliminar una incidencia | `ADMIN` |
| `GET` | `/usuarios` | Listar usuarios del sistema | `ADMIN` |
| `PATCH` | `/usuarios/{id}/rol` | Modificar el rol de un usuario | `ADMIN` |

*(Las rutas exactas pueden ajustarse ligeramente durante la implementación; se actualizará esta tabla si cambia alguna).*

---

## 5. Uso de Inteligencia Artificial

- **Herramienta utilizada**: **Antigravity**
- **Tipo de herramienta**: Agente de desarrollo integrado en el entorno de trabajo (IDE / workspace), configurado mediante [`AGENTS.md`](AGENTS.md) y [`CONTEXT.md`](CONTEXT.md).

### Principales prompts reales utilizados

El registro completo y detallado de todas las peticiones, motivos y cambios aplicados se mantiene en [`PROMPTS.md`](PROMPTS.md).

1. **Inicialización y documentación de la práctica**:
   > Esto es una práctica que tengo que realizar. En un directorio más arriba de este proyecto, tengo un .txt con el enunciado completo sobre lo que hay que hacer exactamente con detalle. Quiero que lo analices y crees un README con lo que va a ser la app. un enunciado.md que contendrá exactamente el mismo enunciado pero formateado en .md, un AGENTS.md con instrucciones para los agentes, un CONTEXT.md con el contexto del proyecto también para los agentes y un archivo también en Markdown con las peticiones que le vaya haciendo a la IA bien documentadas con lo que he pedido, el porqué, lo que se ha hecho y modificado. Te tienes que basar en el enunciado para entender el proyecto completo y saber cómo documentar estos archivos. En el README vas a incorporar los pasos que debo seguir en orden si puede ser para ir haciéndolos uno a uno tranquilamente y entendiendo todo. Te preguntaré sobre todo dudas para entender cómo hacer todo. Haz que no sean super extensos pero que contengan toda la información relevante y necesaria que pienses que es importante además de los detalles.
2. **Configuración de dependencias en `pom.xml`**:
   > Necesito que me añadas las dependencias al pom que utilizaré en las últimas versiones estables compatibles con java 25.

---

## 6. Decisiones técnicas y problemas encontrados

### Decisiones técnicas iniciales
- **Arquitectura por capas** (`entity`, `repository`, `dto`, `service`, `controller`, `config`, `exception`): elegida siguiendo el proyecto de ejemplo de clase para separar responsabilidades, mantener los controladores limpios y evitar exponer entidades JPA (y campos sensibles como contraseñas) en las respuestas JSON.
- **Documentación viva para trabajar con IA** (`AGENTS.md`, `CONTEXT.md`, `PROMPTS.md`): creada al inicio para asegurar que la IA respete las tecnologías vistas en clase, mantenga el contexto del proyecto y registre fielmente los prompts reales.
- **Spring Boot `4.2.0` + `jjwt` `0.13.0` + `oauth2-resource-server` + Lombok + MariaDB**: se optó por Spring Boot `4.2.0` por ser la última versión estable compatible con Java 25, manteniendo las mismas herramientas vistas en clase (generación JWT con `jjwt`, validación con `oauth2-resource-server` / `NimbusJwtDecoder`, entidades con Lombok y driver de MariaDB). En Spring Boot 4 el starter web pasa a llamarse `spring-boot-starter-webmvc` (y los de test se dividen por módulo, como `spring-boot-starter-webmvc-test` y `spring-boot-starter-security-test`).

### Problemas encontrados y soluciones
- *(Se irá completando conforme surjan incidencias durante el desarrollo).*

---

## 7. Reflexión teórica (Para pensar)

> *(Pendiente de completar en el Paso 9 tras analizar en profundidad el flujo JWT implementado: comportamiento cuando cambia el rol de un usuario con token activo y comparación de soluciones como JWT de corta duración + refresh token, consulta de roles en BD en el filtro o lista negra/versión de token).*
