# IncidenciasCentro

Aplicación web y API REST para registrar y gestionar incidencias de un centro educativo (averías en aulas, problemas con equipos informáticos, etc.). El backend está desarrollado con **Java 25** y **Spring Boot 4.2.0** utilizando **MariaDB**, **Spring Data JPA** y **Spring Security con JWT**; el frontend está construido en **HTML, CSS y JavaScript puro** y se sirve directamente desde la propia aplicación.

## Estado del proyecto

| Parte | Estado |
| --- | --- |
| Backend REST, persistencia y validaciones | Implementado |
| Registro, BCrypt, login y JWT | Implementado |
| Autorización por rol y protección anti-IDOR | Implementado |
| Frontend básico (HTML + CSS + JS) | Implementado en `src/main/resources/static/` |
| Reflexión «Para pensar» y documentación técnica | Implementado en este `README.md` |
| Pruebas manuales del enunciado | Listas para verificar en ejecución antes del vídeo |
| Repositorio GitHub y vídeo | Listo para preparar entrega final |

## Funcionalidad

- Registro público con rol fijo `ROLE_USER` y contraseñas cifradas con **BCrypt**.
- Login que devuelve un **JWT** firmado con HS256. Incluye `id`, `roles`, `iss`, `sub` (email), `iat`, `exp` y el claim no sensible `nombre`.
- Creación de incidencias tomando el autor desde la identidad autenticada (`Authentication`), con fecha de creación automática y estado inicial `ABIERTA` (y `fechaResolucion` automática al pasar a `RESUELTA`).
- Control de acceso por rol y propiedad:
  - `ROLE_USER`: crea incidencias y solo lista/consulta las suyas (`403 Forbidden` si solicita por ID una incidencia ajena).
  - `ROLE_TECNICO`: crea incidencias, consulta todas las del centro y cambia su estado (`ABIERTA`, `EN_PROCESO`, `RESUELTA`).
  - `ROLE_ADMIN`: todo lo anterior, además de eliminar incidencias, listar/filtrar usuarios y modificar roles.
- Gestión de detalle de usuario (`/usuarios/{id}/detalle-usuario`): cada usuario gestiona su propio detalle y `ROLE_ADMIN` puede consultar/editar/eliminar cualquiera.
- Frontend web completo con gestión por roles, inspector del payload del JWT, consulta directa por ID, consola HTTP integrada tipo Postman e historial en crudo de peticiones/respuestas.

## Tecnologías

- **Backend**: Java 25, Spring Boot 4.2.0, Maven Wrapper (`./mvnw`).
- **Web y Validación**: Spring Web MVC, Jakarta Validation (`@Valid`, `@NotBlank`, `@Pattern`, etc.).
- **Seguridad**: Spring Security 7, OAuth2 Resource Server (`NimbusJwtDecoder` + `JwtValidators`), JJWT `0.13.0` (firma HS256) y `BCryptPasswordEncoder`.
- **Persistencia**: Spring Data JPA / Hibernate y MariaDB 11 (`mariadb-java-client`).
- **Productividad**: Lombok y `spring-boot-docker-compose`.
- **Frontend**: HTML5, CSS3 y JavaScript Vanilla (`fetch` + `localStorage`).

## Requisitos previos

- **JDK 25**.
- **MariaDB** local o **Docker** con Docker Compose.
- **Git** (opcional para clonar/versionar).

## Configuración y ejecución (Backend y Frontend)

### 1. Base de datos (MariaDB)

Puedes usar una instalación local de MariaDB o levantar MariaDB 11 con Docker Compose:

```bash
cp docker/.env.example docker/.env
docker compose -f docker/compose.yaml up -d
```

> Si arrancas el backend directamente con `./mvnw spring-boot:run`, Spring Boot también incluye `spring-boot-docker-compose` apuntando a `docker/compose.yaml` (asegúrate de tener Docker activo y `docker/.env` con la contraseña configurada).

Por defecto, `src/main/resources/application.properties` conecta a `localhost:3306`, base de datos `incidencias` (`createDatabaseIfNotExist=true`), usuario `root` y contraseña `1234`. Hibernate crea y actualiza las tablas automáticamente (`ddl-auto=update`).

### 2. Backend

Desde la raíz del proyecto:

```bash
./mvnw spring-boot:run
```

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

La API arranca por defecto en `http://localhost:8080`.

### 3. Frontend

El frontend está integrado en `src/main/resources/static/` (`index.html`, `css/styles.css`, `js/config.js`, `js/api.js`, `js/app.js`) y `SecurityConfig` permite el acceso público a esos recursos estáticos:

1. Con el backend arrancado, abre en el navegador **`http://localhost:8080/`**.
2. Si prefieres servir la carpeta `src/main/resources/static/` desde otro puerto (por ejemplo con Live Server o `python3 -m http.server 5500`), el backend ya tiene configurado CORS (`CorsConfig`) y puedes ajustar la **URL Base API** directamente desde la barra lateral izquierda de la interfaz.
3. Desde la interfaz puedes registrarte, iniciar sesión, inspeccionar los claims del JWT, crear/consultar incidencias, cambiar estados (`TECNICO`/`ADMIN`), administrar usuarios y roles (`ADMIN`) y probar peticiones con la consola integrada.

## API: endpoints principales y permisos

Todas las rutas protegidas requieren la cabecera `Authorization: Bearer <JWT>`.

| Método | Ruta | Acceso | Descripción |
| --- | --- | --- | --- |
| `POST` | `/auth/register` | Público | Registrar usuario (asigna `ROLE_USER` fijo y cifra con BCrypt) |
| `POST` | `/auth/login` | Público | Validar credenciales y devolver token JWT |
| `POST` | `/incidencias` | Autenticado (`USER`, `TECNICO`, `ADMIN`) | Crear incidencia (autor tomado del JWT, estado `ABIERTA`) |
| `GET` | `/incidencias` | Autenticado (`USER`, `TECNICO`, `ADMIN`) | `USER` ve solo las suyas; `TECNICO`/`ADMIN` ven todas |
| `GET` | `/incidencias/{id}` | Autenticado (`USER`, `TECNICO`, `ADMIN`) | Detalle de incidencia; `USER` solo si es autor (`403` si no) |
| `PATCH` | `/incidencias/{id}/estado` | `ROLE_TECNICO`, `ROLE_ADMIN` | Cambiar estado (`ABIERTA`, `EN_PROCESO`, `RESUELTA`) |
| `DELETE` | `/incidencias/{id}` | `ROLE_ADMIN` | Eliminar incidencia (`204 No Content`) |
| `GET` | `/usuarios` | `ROLE_ADMIN` | Listar usuarios sin contraseña (admite `?nombre=`) |
| `PATCH` | `/usuarios/{id}/rol` | `ROLE_ADMIN` | Cambiar rol (`ROLE_USER`, `ROLE_TECNICO`, `ROLE_ADMIN`) |
| `POST` / `GET` / `DELETE` | `/usuarios/{id}/detalle-usuario` | Propietario o `ROLE_ADMIN` | Crear/actualizar, consultar o borrar detalle de usuario |

> Los errores de autenticación (`401 Unauthorized`: sin token, token inválido/caducado o credenciales erróneas en login) están separados de los de autorización (`403 Forbidden`: autenticado, pero sin el rol requerido o intentando acceder a un recurso de otro usuario).

### Ejemplos rápidos con `curl`

Registro (`ROLE_USER` fijo):

```bash
curl -i -X POST http://localhost:8080/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"ana@example.com","dni":"12345678Z","nombre":"Ana","apellidos":"Prueba","fechaNacimiento":"2000-01-01","password":"ClaveSegura123"}'
```

Login:

```bash
curl -s -X POST http://localhost:8080/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"ana@example.com","password":"ClaveSegura123"}'
```

Listar incidencias con token:

```bash
curl -i http://localhost:8080/incidencias \
  -H 'Authorization: Bearer <JWT>'
```

Crear incidencia:

```bash
curl -i -X POST http://localhost:8080/incidencias \
  -H 'Authorization: Bearer <JWT>' \
  -H 'Content-Type: application/json' \
  -d '{"titulo":"Proyector averiado","descripcion":"El proyector del aula 2 no enciende."}'
```

## Preparar los perfiles para la demostración

1. Registra cuatro cuentas desde `POST /auth/register` (o desde el modal de registro del frontend): dos usuarios básicos, una cuenta que será técnico y una que será administrador.
2. Asigna el primer `ROLE_ADMIN` directamente en la base de datos de desarrollo:

   ```sql
   UPDATE usuarios SET rol = 'ROLE_ADMIN' WHERE email = 'admin@example.com';
   ```

3. Vuelve a iniciar sesión con la cuenta de administrador para obtener un JWT actualizado con `ROLE_ADMIN`.
4. Desde esa sesión de administrador (por frontend o con `PATCH /usuarios/{id}/rol`), asigna `ROLE_TECNICO` a la cuenta técnica.
5. Inicia sesión con la cuenta técnica para que su nuevo JWT incluya `ROLE_TECNICO`.

## Lista de comprobación recomendada antes de grabar

1. Ruta protegida sin token o con token alterado/caducado → `401 Unauthorized`.
2. Registro duplicado → `409 Conflict`; login con contraseña incorrecta → `401 Unauthorized`.
3. Dos usuarios básicos crean incidencias y cada uno solo ve las suyas en `GET /incidencias`.
4. Un `USER` consulta por ID una incidencia ajena (`GET /incidencias/{id}`) → `403 Forbidden`; una propia → `200 OK`.
5. `TECNICO` consulta incidencias de ambos usuarios y cambia el estado; un `USER` intentando cambiar el estado → `403 Forbidden`.
6. Solo `ADMIN` elimina incidencias (`DELETE /incidencias/{id}`), lista usuarios (`GET /usuarios`) y cambia roles (`PATCH /usuarios/{id}/rol`); otro rol recibe `403 Forbidden`.
7. Enviar un rol no admitido o JSON malformado en `PATCH /usuarios/{id}/rol` → `400 Bad Request`.
8. Reiniciar el backend manteniendo `jwt.secret` y comprobar que un JWT aún vigente sigue siendo aceptado.
9. Verificar todos los flujos y mensajes de error desde el frontend en `http://localhost:8080/`.

## Estructura del proyecto

```text
src/main/
├── java/org/example/
│   ├── config/       # Seguridad, JWT decoder/converter, BCrypt y CORS
│   ├── controller/   # Endpoints REST (/auth, /incidencias, /usuarios)
│   ├── dto/          # Objetos *Request y *Response con validaciones
│   ├── entity/       # Entidades JPA (Usuario, DetalleUsuario, Incidencia) y enums
│   ├── exception/    # GlobalExceptionHandler y excepciones de dominio
│   ├── mapper/       # Conversión entre entidades y DTOs
│   ├── repository/   # Repositorios Spring Data JPA
│   └── service/      # Lógica de negocio, AuthService, JwtService y UsuarioAutenticadoService
└── resources/
    ├── application.properties
    └── static/       # Frontend HTML + CSS + JS puro (index.html, css/, js/)
```

## Uso de Inteligencia Artificial

- **Herramienta utilizada**: **Antigravity** (agente de desarrollo integrado en el IDE / entorno de trabajo).
- **Documentación del proceso**: [`AGENTS.md`](AGENTS.md) fija las reglas del stack visto en clase, [`CONTEXT.md`](CONTEXT.md) resume el estado técnico del repositorio y [`PROMPTS.md`](PROMPTS.md) conserva el historial completo de interacciones.

### Principales prompts reales utilizados

Los prompts reales más relevantes empleados durante el desarrollo (reproducidos literalmente desde [`PROMPTS.md`](PROMPTS.md)) son:

1. **Análisis del enunciado y planificación inicial**:
   > Esto es una práctica que tengo que realizar. En un directorio más arriba de este proyecto, tengo un .txt con el enunciado completo sobre lo que hay que hacer exactamente con detalle. Quiero que lo analices y crees un README con lo que va a ser la app. un enunciado.md que contendrá exactamente el mismo enunciado pero formateado en .md, un AGENTS.md con instrucciones para los agentes, un CONTEXT.md con el contexto del proyecto también para los agentes y un archivo también en Markdown con las peticiones que le vaya haciendo a la IA bien documentadas con lo que he pedido, el porqué, lo que se ha hecho y modificado.
2. **Configuración de dependencias para Java 25**:
   > Necesito que me añadas las dependencias al pom que utilizaré en las últimas versiones estables compatibles con java 25.
3. **Validaciones con expresiones regulares en entidades**:
   > Crea los Pattern en cada campo necesario en las clases de Usuario y Detalle, como email, dni, teléfono, ...
4. **Diseño incremental de `Incidencia` y DTOs**:
   > Puedes crearme los atributos de Incidencia con sus anotaciones y validaciones y la clase entera menos la relación con Usuario que eso lo intento hacer yo? Yo también intentaré diseñar IncidenciaController y demás. El Repository ya lo tengo creado. Si ves algún error o recomendación de mejora, coméntamela. Puedes crearme también los DTOs necesarios para Incidencia?
5. **Refactorización de autorización por propietario y centralización de seguridad**:
   > ¿Cómo valoras el método y el endpoint para cambiar el rol? ¿Cumplen los requisitos de seguridad y funcionamiento? Aplica en `UsuarioService` los principios de seguridad y validación de `IncidenciaService`, adaptados a las operaciones de usuario. Después, reduce la duplicación trasladando las comprobaciones de seguridad compartidas a `UsuarioAutenticadoService` o a una alternativa común que resulte profesional, ordenada y segura.
6. **Ruta de aprendizaje guiada sobre BCrypt, Spring Security y JWT**:
   > Ya tengo estructurado todo sobre los endpoints y demás. Ahora pasamos al tema de seguridad y registro y login. En esta parte estoy totalmente perdido. Me tienes que guiar y explicar todo para que yo lo entienda.
7. **Revisión final y pulido de backend y documentación**:
   > Buenas. Mira si tengo el proyecto completamente terminado con todos los requisitos que se pedían terminados y completos y sin errores. Voy a intentar hacer el vídeo que se pide cuanto antes. Mira si falta algo por pulir y cómo tiene que ser el vídeo.
   >
   > Me parece bien que pulas esos detalles en el backend y actualizar la documentación al estado actual y real, junto con todo lo demás que comentas.

## Problemas encontrados y decisiones técnicas

1. **Clave JWT persistente frente a clave generada en memoria**:
   - *Problema*: generar una `SecretKey` aleatoria al arrancar la aplicación invalida todos los tokens emitidos cada vez que se reinicia el servidor.
   - *Decisión*: configurar `jwt.secret` (en Base64 para HS256), `jwt.expiration` y `jwt.issuer` en `application.properties`, compartidos entre `JwtService` (emisor con JJWT `0.13.0`) y `SecurityConfig` (validador con `NimbusJwtDecoder`). Así los tokens vigentes siguen funcionando tras reiniciar la aplicación.
2. **Autoridades técnicas en Spring Security 7 / Spring Boot 4 (`FACTOR_PASSWORD`)**:
   - *Problema*: tras autenticar con `AuthenticationManager`, Spring Security puede incluir autoridades adicionales como `FACTOR_PASSWORD` además de los roles `ROLE_*`.
   - *Decisión*: en `JwtService.generarToken`, filtrar `authentication.getAuthorities()` con `.filter(a -> a.startsWith("ROLE_"))` antes de guardar el claim `roles`, y configurar `JwtGrantedAuthoritiesConverter` en `SecurityConfig` con `setAuthoritiesClaimName("roles")` y `setAuthorityPrefix("")` para que `@PreAuthorize` evalúe exactamente `ROLE_USER`, `ROLE_TECNICO` y `ROLE_ADMIN`.
3. **Control anti-IDOR y defensa en profundidad en servicios**:
   - *Problema*: ocultar botones en el frontend o filtrar solo `GET /incidencias` no impide que un usuario consulte `GET /incidencias/{id}` o acceda al detalle de otro usuario manipulando el ID de la URL; además, proteger solo en el controlador deja desprotegido el servicio ante llamadas internas.
   - *Decisión*: centralizar en `UsuarioAutenticadoService` la resolución del usuario autenticado desde `Authentication` y las comprobaciones de rol/propiedad, aplicándolas dentro de `IncidenciaService` y `UsuarioService` además de `@PreAuthorize` en los controladores. Para un `USER` que solicita un recurso ajeno, se lanza `AccessDeniedException` (`403 Forbidden`).
4. **Separación de DTOs de entrada/salida y entidades JPA**:
   - *Problema*: exponer entidades directamente podría filtrar el hash `password`, causar recursión JSON en relaciones bidireccionales o aceptar campos sensibles como `rol` o `autor` enviados por el cliente.
   - *Decisión*: usar DTOs dedicados (`UsuarioRequest`, `UsuarioResponse`, `IncidenciaRequest`, `IncidenciaResponse`, etc.) y mappers (`UsuarioMapper`, `IncidenciaMapper`). El registro fija siempre `Rol.ROLE_USER` y la creación de incidencias toma el autor del usuario autenticado.
5. **Gestión homogénea de errores HTTP (`400`, `401`, `403`, `404`, `409`)**:
   - *Problema*: los errores de deserialización JSON o enums inválidos (por ejemplo, enviar un rol inexistente a `PATCH /usuarios/{id}/rol`) y las rutas públicas con errores podrían desviarse a `/error` sin el formato uniforme `ApiError`.
   - *Decisión*: ampliar `GlobalExceptionHandler` con `HttpMessageNotReadableException` y `MethodArgumentTypeMismatchException` devolviendo `400 Bad Request` con `ApiError`, y permitir `/error` en `SecurityConfig` para evitar que un fallo de validación en ruta pública se enmascare como `401`.
6. **Frontend integrado en `static/` con CORS habilitado**:
   - *Decisión*: alojar el frontend HTML/CSS/JS en `src/main/resources/static/` para poder ejecutar toda la práctica con un único arranque (`./mvnw spring-boot:run`), manteniendo además `CorsConfig` para poder abrirlo también desde otro puerto local si se desea.

## Reflexión «Para pensar»

### ¿Qué ocurre si se cambia el rol de un usuario mientras conserva un JWT válido?

El usuario **seguirá teniendo los permisos del rol anterior** hasta que su JWT caduque o vuelva a iniciar sesión. Esto ocurre porque el JWT es un token **stateless** (autónomo y firmado): `SecurityConfig` valida la firma y la fecha de expiración con `NimbusJwtDecoder` y extrae los roles directamente del claim `roles` del propio token (`JwtAuthenticationConverter`), sin consultar la base de datos en cada petición HTTP.

### Comparativa de soluciones para aplicar el cambio de inmediato

| Alternativa | Cómo funciona | Ventajas | Inconvenientes |
| --- | --- | --- | --- |
| **1. Consultar BD en cada petición (o al validar el JWT)** | En cada petición autenticada se lee el rol actual del usuario desde la base de datos (o se compara un campo `tokenVersion`) en lugar de confiar solo en el claim `roles`. | Cambio de rol o revocación **100% inmediata**; simple de implementar sobre la arquitectura JPA actual. | Pierde el enfoque puramente *stateless* del JWT y añade una consulta SQL en cada petición (mayor latencia y carga en BD). |
| **2. Lista de revocación / versión de token en caché (Redis)** | Guardar en memoria/Redis un `tokenVersion` por usuario o los `jti` invalidados; al cambiar el rol se incrementa la versión y las peticiones con versión antigua se rechazan con `401`. | Aplicación inmediata y mucho más rápida que consultar una BD relacional en cada petición. | Introduce nueva infraestructura (Redis) y estado compartido entre servidores; obliga al usuario a renovar el token cuando cambia el rol. |
| **3. Access Token muy corto + Refresh Token** | El JWT de acceso caduca en pocos minutos (p. ej. 5–15 min) y el cliente lo renueva automáticamente usando un Refresh Token almacenado en BD (que sí consulta los roles actuales al emitir el nuevo JWT). | Mantiene los endpoints de negocio totalmente *stateless*; el cliente no nota cortes de sesión si renueva en segundo plano; permite revocar el Refresh Token. | El cambio no es estrictamente instantáneo (tiene una ventana máxima igual a la vida del Access Token) y requiere implementar un endpoint `/auth/refresh` y lógica de renovación en frontend. |

### Solución elegida

Para una aplicación real de tamaño medio, la opción más equilibrada es **combinar Access Tokens cortos con Refresh Tokens** (y, si se trata de una revocación crítica de seguridad —como degradar a un administrador o bloquear una cuenta—, complementarlo con una comprobación de `tokenVersion` en caché o en BD). En el contexto concreto de esta práctica académica (sin Redis y con pocos usuarios), si se exigiera efecto inmediato sin relogin, la solución más directa y coherente con el stack visto en clase sería **consultar el usuario/rol o un `tokenVersion` en BD mediante un `JwtAuthenticationConverter` personalizado**, asumiendo el pequeño coste de una lectura por clave primaria en cada petición.
