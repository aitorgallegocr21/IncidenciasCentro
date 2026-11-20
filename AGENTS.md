# AGENTS.md — Instrucciones para agentes de IA

Este archivo define las reglas, convenciones y límites que debe respetar cualquier agente de IA que colabore en **IncidenciasCentro**.

## 1. Modo de trabajo y rol educativo

- Este proyecto es una **práctica académica**. El alumno debe comprender y ser capaz de explicar cada línea de código del backend.
- **No generes bloques enormes de golpe sin explicarlos.** Avanza paso a paso, manteniendo cambios limpios, legibles y fáciles de entender.
- Cuando introduzcas una clase, anotación o configuración relevante, explica brevemente **qué hace y por qué se necesita**.
- Mantén un historial limpio de peticiones: tras cada interacción relevante en la que el usuario pida implementar, modificar o corregir algo, actualiza [`PROMPTS.md`](PROMPTS.md) con el prompt literal, el motivo, lo realizado y los archivos modificados. Actualiza [`CONTEXT.md`](CONTEXT.md) si cambia el estado arquitectónico o las dependencias del proyecto.

## 2. Stack tecnológico y restricciones de clase

Tomando como referencia el proyecto de ejemplo de clase (`Repo Ejemplo / MatriculasSpring`):

- **Lenguaje y Framework**: Java 25 + Spring Boot 4 (`spring-boot-starter-webmvc`, `spring-boot-starter-security`, `spring-boot-starter-security-oauth2-resource-server`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`).
- **Productividad**: **Lombok** (`@Getter`, `@Setter`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@RequiredArgsConstructor` en entidades/servicios, y `@Data` solo en DTOs sin relaciones).
- **Seguridad y JWT**:
  - Autenticación **stateless** mediante **JWT** (sin sesiones HTTP en servidor).
  - Generación y firma de tokens en `JwtService` con **JJWT** (`io.jsonwebtoken` `0.13.0`, HS256).
  - Validación automática de tokens en `SecurityConfig` mediante **Spring Security OAuth2 Resource Server** (`.oauth2ResourceServer(oauth2 -> oauth2.jwt(...))`, `NimbusJwtDecoder` + `JwtValidators` + `JwtAuthenticationConverter`) en lugar de un filtro manual.
  - Autorización por rutas (`requestMatchers`) y por método con `@EnableMethodSecurity` + `@PreAuthorize`.
  - Cifrado de contraseñas con **BCrypt** (`BCryptPasswordEncoder`).
- **Persistencia**: Spring Data JPA (`JpaRepository`) con MariaDB (`mariadb-java-client`, equivalente en clase a MySQL).
- **CORS**: `CorsConfig` implementando `WebMvcConfigurer` (`addCorsMappings`) + `.cors(Customizer.withDefaults())` en `SecurityConfig`.
- **Frontend**: HTML + CSS + JavaScript puro (Vanilla JS con `fetch`, sin frameworks ni librerías CSS), organizado en carpeta `frontend/` (`index.html`, `css/styles.css`, `js/config.js`, `js/api.js`, `js/app.js`).
- **Restricción estricta**: **No utilices tecnologías, librerías, anotaciones avanzadas ni patrones que no se hayan visto en clase** (p. ej. no usar MapStruct, WebFlux, Redis, frameworks frontend SPA, etc.). Si hace falta introducir algo nuevo no cubierto por el proyecto de ejemplo, explícalo brevemente antes de incorporarlo.

## 3. Arquitectura y convenciones de código

Organizar el backend siguiendo la estructura por capas vista en clase dentro del paquete base del proyecto:

- `entity/` — Entidades JPA con patrón `@Builder` de Lombok (`Usuario implements UserDetails`, `Incidencia`, enums como `EstadoIncidencia` o `Rol`). Usar `@JsonIgnore` en colecciones bidireccionales y en `password` para evitar recursión y exposición de datos sensibles.
- `repository/` — Interfaces `JpaRepository` anotadas con `@Repository`.
- `dto/` — Objetos de transferencia (`*Request` para entrada, como `record` o clase con `@Data` y validaciones Jakarta; `*Response` para salida). No exponer entidades con contraseñas ni datos sensibles.
- `service/` — Toda la lógica de negocio, acceso a repositorios, `AuthService`, `CustomUserDetailsService` y `JwtService`. Los controladores nunca acceden directamente a los repositorios.
- `controller/` — Controladores `@RestController` con rutas en plural, códigos HTTP explícitos con `ResponseEntity` (`200`, `201`, `204`, `400`, `401`, `403`, `404`, `409`), `@Valid` en entradas y `@PreAuthorize` cuando aplique.
- `config/` — `SecurityConfig` (`SecurityFilterChain`, `JwtDecoder`, `JwtAuthenticationConverter`, `PasswordEncoder`, `AuthenticationManager`) y `CorsConfig` (`WebMvcConfigurer`).
- `exception/` — `GlobalExceptionHandler` (`@RestControllerAdvice`) y excepciones de dominio (`ResourceNotFoundException`, excepciones de conflicto/autoría, etc.).

Convenciones generales:
- Nombres de clases en `PascalCase`, métodos y variables en `camelCase`, constantes/enums en `UPPER_SNAKE_CASE`.
- Roles con prefijo estándar de Spring Security: `ROLE_USER`, `ROLE_TECNICO`, `ROLE_ADMIN`.
- Inyección de dependencias **siempre por constructor** (directa o mediante `@RequiredArgsConstructor` de Lombok en atributos `private final`), nunca por campos con `@Autowired`.
- No usar `Optional.get()` sin comprobar antes o usar `.map(...)` / `.orElseThrow(...)`.

## 4. Reglas de seguridad obligatorias (requisitos del enunciado)

1. **Registro público**: Siempre asigna `ROLE_USER`. Ignora o rechaza cualquier campo de rol enviado por el cliente. Cifra la contraseña con BCrypt antes de guardar.
2. **JWT**: Firmado con clave secreta definida en `application.properties` (ej. `jwt.secret`, `jwt.expiration`). Debe incluir al menos: identificador del usuario, roles, fecha de expiración (`exp`) y un claim adicional no sensible (p. ej. `nombre` o `email`).
3. **Creación de incidencias**: El autor se obtiene **siempre** del usuario autenticado (`Authentication` / `SecurityContextHolder`), nunca del cuerpo de la petición. Estado inicial `ABIERTA` y fecha automática en servidor.
4. **Control de propiedad (`USER`)**: Un usuario con `ROLE_USER` solo puede listar sus propias incidencias y solo puede consultar por ID (`GET /incidencias/{id}`) una incidencia cuyo autor sea él mismo. Si intenta acceder a una ajena, devolver `403 Forbidden`.
5. **Permisos por rol**:
   - `TECNICO` y `ADMIN` pueden ver todas las incidencias y cambiar su estado (`ABIERTA`, `EN_PROCESO`, `RESUELTA`).
   - Solo `ADMIN` puede eliminar incidencias, listar usuarios y modificar roles (validando en backend que el rol sea uno de los permitidos).
6. **Diferencia 401 vs 403**:
   - `401 Unauthorized`: no autenticado (sin token, token malformado, firma inválida o caducado).
   - `403 Forbidden`: autenticado correctamente, pero sin rol suficiente o intentando acceder a un recurso de otro usuario.

## 5. Git y entregas

- Fomentar commits pequeños, frecuentes y descriptivos por cada hito completado (p. ej., `feat: configurar Spring Boot y dependencias`, `feat: añadir entidad Usuario y registro con BCrypt`, etc.).
- No subir credenciales reales de producción ni archivos locales innecesarios.
