# IncidenciasCentro

API REST para registrar y gestionar incidencias de un centro educativo. El backend está desarrollado con Java 25 y Spring Boot 4; usa MariaDB, Spring Data JPA y Spring Security con JWT. El frontend HTML/CSS/JavaScript, las pruebas de aceptación manuales y la reflexión teórica son partes pendientes.

## Estado de la entrega

| Parte | Estado |
| --- | --- |
| Backend REST, persistencia y validaciones | Implementado |
| Registro, BCrypt, login y JWT | Implementado |
| Autorización por rol y propiedad de incidencias | Implementado |
| Frontend básico | Pendiente |
| Pruebas manuales del enunciado | Pendientes de ejecutar y documentar |
| Pruebas automatizadas | No previstas para esta práctica |
| Reflexión «Para pensar» | Pendiente |
| Repositorio GitHub y vídeo | Preparar para la entrega final |

## Funcionalidad

- Registro público con rol `ROLE_USER`; las contraseñas se guardan usando BCrypt.
- Login que devuelve un JWT firmado. Contiene el identificador, los roles, expiración, emisor y el claim no sensible `nombre`.
- Creación de incidencias con autor tomado de la identidad autenticada, fecha automática y estado inicial `ABIERTA`.
- `USER` lista y consulta sus incidencias; `TECNICO` y `ADMIN` pueden consultar todas y cambiar estados.
- Solo `ADMIN` puede borrar incidencias, listar usuarios y cambiar roles.
- Validación de entrada y respuestas de error para datos inválidos, credenciales, permisos, recursos inexistentes y duplicados.
- Gestión de detalle de usuario adicional: cada usuario gestiona su propio detalle y el administrador puede acceder a los detalles de otros usuarios.

## Tecnologías

- Java 25, Spring Boot 4.2.0 y Maven Wrapper.
- Spring MVC, Spring Security, OAuth2 Resource Server y Nimbus para validar JWT.
- JJWT 0.13.0 para firmar tokens con HS256.
- Spring Data JPA / Hibernate y MariaDB 11.
- Jakarta Validation y Lombok.
- Docker Compose opcional para ejecutar MariaDB.

## Requisitos previos

- JDK 25.
- MariaDB local o Docker con Docker Compose.
- Git para clonar el repositorio.

## Configuración y ejecución

### 1. Base de datos

Se puede usar una instalación local de MariaDB. La configuración por defecto de `src/main/resources/application.properties` conecta a `localhost:3306`, usuario `root`, contraseña `1234` y crea la base `incidencias` si no existe.

También se puede iniciar MariaDB con Docker Compose:

```bash
cp .env.example .env
docker compose -f docker/compose.yaml up -d
```

Edita `.env` para establecer la contraseña de MariaDB. La configuración de Spring debe coincidir con esos datos. El directorio `docker/mariadb-data/` contiene los datos persistentes y no se versiona.

### 2. Backend

Desde la raíz del proyecto:

```bash
./mvnw spring-boot:run
```

En Windows:

```powershell
 .\mvnw.cmd spring-boot:run
```

La API se inicia por defecto en `http://localhost:8080`. Hibernate crea o actualiza el esquema (`ddl-auto=update`). La aplicación actualmente usa valores locales de desarrollo en `application.properties`; son adecuados para la práctica local y deben cambiarse si se reutiliza el proyecto fuera de ese entorno.

## API

Las rutas protegidas requieren `Authorization: Bearer <JWT>`.

| Método | Ruta | Acceso | Descripción |
| --- | --- | --- | --- |
| `POST` | `/auth/register` | Público | Registrar usuario básico |
| `POST` | `/auth/login` | Público | Autenticar y obtener token |
| `POST` | `/incidencias` | Cualquier rol | Crear incidencia |
| `GET` | `/incidencias` | Cualquier rol | Listar las propias o todas según el rol |
| `GET` | `/incidencias/{id}` | Cualquier rol | Consultar una incidencia; `USER` solo si es autor |
| `PATCH` | `/incidencias/{id}/estado` | Técnico o admin | Cambiar estado |
| `DELETE` | `/incidencias/{id}` | Admin | Eliminar incidencia |
| `GET` | `/usuarios` | Admin | Listar usuarios (admite filtro opcional `?nombre=`) |
| `PATCH` | `/usuarios/{id}/rol` | Admin | Asignar uno de los roles admitidos |
| `POST/GET/DELETE` | `/usuarios/{id}/detalle-usuario` | Propietario o admin | Crear/actualizar, consultar o borrar detalle de usuario |

Los DTO de entrada de incidencia no incluyen autor, estado ni fecha: esos valores se deciden en el backend. Los errores de autenticación y autorización son distintos: `401` indica que no se ha autenticado correctamente; `403`, que la identidad autenticada no tiene permiso para la operación o el recurso.

### Ejemplos con curl

Registro (el DNI debe ser válido y único):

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

Usa el valor `token` de la respuesta en las rutas protegidas:

```bash
curl -i http://localhost:8080/incidencias \
  -H 'Authorization: Bearer <JWT>'
```

Crear una incidencia:

```bash
curl -i -X POST http://localhost:8080/incidencias \
  -H 'Authorization: Bearer <JWT>' \
  -H 'Content-Type: application/json' \
  -d '{"titulo":"Proyector averiado","descripcion":"El proyector del aula 2 no enciende."}'
```

## Preparar los perfiles para la demostración

1. Registra cuatro cuentas desde `/auth/register`: dos usuarios básicos, una cuenta que será técnico y una que será administrador.
2. Asigna el primer administrador directamente en la base de datos de desarrollo, como pide el enunciado. Localiza su ID con `SELECT id, email, rol FROM usuarios;` y actualiza el rol por email:

   ```sql
   UPDATE usuarios SET rol = 'ROLE_ADMIN' WHERE email = 'admin@example.com';
   ```

3. Vuelve a iniciar sesión con la cuenta admin para obtener un JWT con el rol actualizado. Desde esa cuenta, llama a `PATCH /usuarios/{id}/rol` con `{"rol":"ROLE_TECNICO"}` para promover la cuenta técnica. El enum rechaza valores que no sean `ROLE_USER`, `ROLE_TECNICO` o `ROLE_ADMIN`.
4. Inicia sesión de nuevo con la cuenta técnica para obtener su token.

El registro público siempre asigna `ROLE_USER`, aunque el cliente intente enviar un rol.

## Comprobaciones manuales pendientes

Antes de grabar el vídeo, recorre y anota el resultado de estos casos con Postman o curl:

1. Ruta protegida sin token → `401`.
2. Registro duplicado → `409`; login con contraseña incorrecta → `401`.
3. Cada usuario crea incidencias y solo ve las suyas en el listado.
4. Un usuario intenta obtener por ID una incidencia ajena → `403`; una propia → `200`.
5. Técnico consulta incidencias de ambos usuarios y cambia su estado; un usuario básico intenta cambiarlo → `403`.
6. Solo el admin elimina incidencias, lista usuarios y cambia roles; un usuario sin permisos recibe `403`.
7. Token malformado o caducado → `401`.
8. Reinicia la aplicación conservando la misma clave de firma y comprueba que un token aún vigente sigue aceptándose.
9. Una vez implementado el frontend, verifica los flujos por rol y los mensajes de error.

No hay pruebas automatizadas en el proyecto; estos casos son la comprobación manual recomendada por el enunciado.

## Estructura

```text
src/main/java/org/example/
├── config/       # Seguridad, JWT, BCrypt y CORS
├── controller/   # Endpoints REST
├── dto/          # Peticiones y respuestas HTTP
├── entity/       # Entidades y enums JPA
├── exception/    # Excepciones y respuestas de error
├── mapper/       # Conversión entre entidades y DTOs
├── repository/   # Repositorios Spring Data
└── service/      # Autenticación y lógica de negocio
```

## Documentación de la práctica

- [`enunciado.md`](enunciado.md): enunciado original formateado en Markdown.
- [`AGENTS.md`](AGENTS.md): instrucciones y restricciones para herramientas de IA.
- [`CONTEXT.md`](CONTEXT.md): contexto técnico actualizado.
- [`PROMPTS.md`](PROMPTS.md): registro de prompts relevantes y cambios asistidos por IA.

La herramienta de IA usada durante el desarrollo es **Antigravity**, un agente de desarrollo integrado en el entorno de trabajo. El historial de peticiones está en `PROMPTS.md`.

### Principales peticiones realizadas a la IA

- **Analizar el enunciado y preparar la documentación inicial**: convertir la especificación en una hoja de ruta, crear el contexto e instrucciones para el agente y mantener un registro de las peticiones. Resultado: `README.md`, `enunciado.md`, `AGENTS.md`, `CONTEXT.md` y `PROMPTS.md`.
- **Configurar el proyecto y las dependencias**: preparar Maven para Java 25 y las tecnologías acordadas para persistencia, seguridad, JWT y validación. Resultado: `pom.xml` y configuración de la aplicación.
- **Implementar la API por capas**: desarrollar entidades, DTOs, repositorios, servicios y controladores, cuidando validaciones, permisos y la autoría de incidencias. Resultado: paquetes `entity`, `dto`, `repository`, `service`, `controller`, `mapper` y `exception`.
- **Completar autenticación y seguridad**: implementar registro con BCrypt, login y emisión/validación de JWT; configurar CORS para el futuro frontend. Resultado: servicios de autenticación/JWT y configuración en `config`.
- **Preparar el repositorio para la entrega**: actualizar la guía, resumir el estado real y excluir archivos locales y artefactos. Resultado: `README.md`, `.gitignore`, `.env.example` y actualización de contexto e historial.

El registro `PROMPTS.md` conserva las peticiones relevantes, el motivo de cada cambio y los archivos afectados. El código debe revisarse y comprenderse antes de presentarlo, tal como exige el enunciado.

## Reflexión «Para pensar»

Pendiente de redactar. Debe explicar qué ocurre con los permisos incluidos en un JWT ya emitido cuando se cambia el rol en la base de datos, y comparar alternativas para aplicar el cambio sin esperar a que el token caduque o el usuario vuelva a iniciar sesión. Incluye ventajas, inconvenientes y una solución elegida.

## Entrega final

Completa el frontend, la reflexión y las comprobaciones manuales. Después sube el proyecto a GitHub con commits que muestren la evolución y graba un vídeo de YouTube no listado. En el vídeo demuestra las respuestas `401` y `403` y señala dónde se producen, explica la protección de incidencias ajenas y cómo se asigna el autor, y responde a la cuestión de los cambios de rol con JWT vigente.
