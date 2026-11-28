# CONTEXT.md — Contexto del proyecto

Resumen técnico vivo del proyecto **IncidenciasCentro** para orientar rápidamente a cualquier agente de IA al iniciar una sesión.

## 1. Qué es el proyecto

API REST en **Spring Boot** con autenticación **JWT** y frontend en **HTML + CSS + JavaScript puro** (servido desde `src/main/resources/static/`), para registrar y gestionar incidencias de un centro educativo (averías en aulas, problemas con equipos informáticos, etc.).

Referencia completa de requisitos: [`enunciado.md`](enunciado.md).
Guía de ejecución, pruebas y entrega: [`README.md`](README.md).

## 2. Estado actual del repositorio

- **Fase actual**: backend, frontend (`src/main/resources/static/`) y documentación (`README.md`, `AGENTS.md`, `CONTEXT.md`, `PROMPTS.md`) implementados; listo para verificación en vivo (con MariaDB arrancada) y grabación del vídeo de entrega. No se han solicitado pruebas automatizadas.
- **Stack configurado actualmente en `pom.xml`**:
  - **Spring Boot `4.2.0`** (Java 25; usa `spring-boot-starter-webmvc`).
  - **Seguridad, JPA y Validación**: `spring-boot-starter-security`, `spring-boot-starter-security-oauth2-resource-server`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`.
  - **Productividad y entorno**: `lombok` (con `annotationProcessorPaths` en `maven-compiler-plugin`), `spring-boot-devtools`, `spring-boot-docker-compose`.
  - **Base de datos**: MariaDB (`org.mariadb.jdbc:mariadb-java-client`).
  - **JWT**: `io.jsonwebtoken` (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`) versión `0.13.0` para generar tokens + `oauth2-resource-server` para validarlos.
- **Código existente**: entidades de usuarios, detalles e incidencias; DTOs; mappers; repositorios; servicios; controladores REST; configuración de seguridad JWT/BCrypt/CORS; manejo global de excepciones (incluyendo JSON malformado, enums no admitidos y parámetros con tipo inválido); frontend estático completo en `src/main/resources/static/`.
- **Configuración**: [`application.properties`](src/main/resources/application.properties) usa MariaDB local (`spring.docker.compose.file=docker/compose.yaml`), JPA y `jwt.secret`/`jwt.expiration`/`jwt.issuer`. Valores orientados a la práctica local.
- **Docker**: [`docker/compose.yaml`](docker/compose.yaml), `docker/.env.example` y `.env.example` para MariaDB 11. `.env`, `docker/.env` y `docker/mariadb-data/` son locales y están excluidos de Git.
- **Documentación**: `README.md` recoge la guía de ejecución, uso del frontend, endpoints, prompts reales, decisiones técnicas y la reflexión «Para pensar»; `enunciado.md` conserva la especificación; `AGENTS.md` define convenciones; `PROMPTS.md` registra el trabajo asistido por IA.
- **Git**: `.gitignore` excluye compilación, archivos de IDE, secretos locales y datos de MariaDB.

## 3. Referencia del proyecto de ejemplo de clase (`Repo Ejemplo / MatriculasSpring`)

Patrones reales utilizados por el profesor en el proyecto de referencia (`PDAU/Repo Ejemplo`) que debemos seguir para no salirnos del guion:

1. **Dependencias y compilación (`pom.xml`)**:
   - **Lombok** (`org.projectlombok:lombok` como `optional` + `annotationProcessorPaths` en `maven-compiler-plugin`).
   - **OAuth2 Resource Server** (`spring-boot-starter-security-oauth2-resource-server`) para **validar y decodificar JWT** automáticamente en Spring Security, combinado con **JJWT (`0.13.0`)** en `JwtService` para **generar/firmar** los tokens con HS256.
   - `spring-boot-devtools` opcional y `spring-boot-starter-webmvc-test` para tests con `MockMvc` (`@WebMvcTest`).
2. **Seguridad y flujo JWT (`config/SecurityConfig` + `service/JwtService`)**:
   - `SecurityConfig` con `@Configuration`, `@EnableWebSecurity`, `@EnableMethodSecurity` (habilita `@PreAuthorize` en controladores).
   - Sin `OncePerRequestFilter` manual: se usa `.oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.decoder(jwtDecoder()).jwtAuthenticationConverter(jwtAuthenticationConverter())))`.
   - `NimbusJwtDecoder.withSecretKey(secretKey).build()` + `JwtValidators.createDefaultWithIssuer(...)` para validar firma, expiración (`exp`) y emisor (`iss`).
   - `JwtAuthenticationConverter` + `JwtGrantedAuthoritiesConverter` configurado con `setAuthoritiesClaimName("roles")` y `setAuthorityPrefix("")` (porque los roles ya llevan `ROLE_`).
   - En `JwtService.generateToken(Authentication)`: al leer `authentication.getAuthorities()`, **se filtra con `.filter(a -> a.startsWith("ROLE_"))`** porque Spring Security 7 / Boot 4 añade `"FACTOR_PASSWORD"` tras el login.
   - **Diferencia con el ejemplo (requisito de nuestra práctica)**: en `Repo Ejemplo` `SecretKey` se generaba en memoria al arrancar (`Jwts.SIG.HS256.key().build()`), pero en `IncidenciasCentro` (y en su `Ejercicio.md`) debe leerse una clave persistente desde `application.properties` (ej. `jwt.secret`, `jwt.expiration`) y añadir un claim extra no sensible (más el `id` de usuario).
   - **CORS**: `CorsConfig` (`WebMvcConfigurer`) con `allowedOriginPatterns("*")` y métodos `GET, POST, PUT, PATCH, DELETE` + `.cors(Customizer.withDefaults())` en `SecurityConfig` (permite `http://localhost:5500` y `file://` con `Origin: null`).
3. **Autenticación y Registro (`AuthController`, `AuthService`, `CustomUserDetailsService`)**:
   - `Usuario implements UserDetails` (con `@PrePersist` / `@PreUpdate` para fechas automáticas, `isEnabled()` ligado a `activo`, `getUsername()` devolviendo `email`).
   - `CustomUserDetailsService` carga el usuario por email (`findByEmailIgnoreCase`).
   - `POST /auth/login`: recibe `LoginRequest` (`record` con `@NotBlank @Email` y `@NotBlank`), llama a `authenticationManager.authenticate(...)`, captura `AuthenticationException` devolviendo `401` (`{"error": "Credenciales incorrectas"}`) o `200` con `{"token": "..."}`.
   - `POST /auth/register`: valida DTO (`UsuarioRequest`), comprueba email duplicado lanzando excepción (`409 Conflict` desde `GlobalExceptionHandler`), cifra password con `PasswordEncoder` (`BCryptPasswordEncoder`), fuerza `ROLE_USER` y `activo = true`, y devuelve `201 Created` con `UsuarioResponse`.
4. **Controladores, Servicios, DTOs y Excepciones**:
   - Paquetes: `config/`, `controller/`, `service/`, `entity/`, `repository/`, `dto/`, `exception/`.
   - DTOs nombrados como `*Request` y `*Response` (`record` o clases con `@Data @Builder`).
   - Entidades con Lombok (`@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor`, nunca `@Data` en entidades JPA).
   - `GlobalExceptionHandler` (`@RestControllerAdvice`) que devuelve `400` con mapa campo->mensaje en `MethodArgumentNotValidException`, `400` en JSON malformado o argumentos inválidos, `404` en `ResourceNotFoundException` y `409` en duplicados.
   - Obtención del usuario autenticado en servicios mediante `SecurityContextHolder.getContext().getAuthentication()` (o `Authentication` en el controlador).
5. **Base de datos (`application.properties`)**:
   - Patrón de propiedades: `spring.datasource.url=...createDatabaseIfNotExist=true`, `spring.jpa.hibernate.ddl-auto=update`, `spring.jpa.show-sql=true`, `spring.jpa.properties.hibernate.format_sql=true`.
6. **Frontend (`frontend/`)**:
   - Carpeta independiente en la raíz: `index.html`, `css/styles.css`, `js/config.js` (`API_URL`, `CLAVE_TOKEN`), `js/api.js` (wrapper `fetch` con `localStorage`, `Authorization: Bearer ...`, cierre de sesión automático ante `401` y extracción de errores JSON/texto plano), `js/app.js`. Se ejecuta por ejemplo con `python3 -m http.server 5500`.

## 4. Modelo de dominio previsto

- **Usuario** (`Usuario implements UserDetails`):
  - `id`, `email` (único, usado como username de login), `nombre`, `password` (hash BCrypt, `@JsonIgnore`), `roles` (o `rol`: `ROLE_USER`, `ROLE_TECNICO`, `ROLE_ADMIN`), `activo` (`true`), fechas de auditoría.
- **Incidencia** (`Incidencia`):
  - `id`, `titulo`, `descripcion`, `fechaCreacion` (`@PrePersist`), `estado` (`EstadoIncidencia`: `ABIERTA`, `EN_PROCESO`, `RESUELTA`), `autor` (`@ManyToOne` hacia `Usuario`).

## 5. Matriz de permisos

| Operación | `ROLE_USER` | `ROLE_TECNICO` | `ROLE_ADMIN` |
| --- | :---: | :---: | :---: |
| Registro y Login (`/auth/**`) | Público | Público | Público |
| Crear incidencia | Sí (autor = usuario logueado) | Sí | Sí |
| Listar incidencias | Solo las suyas | Todas | Todas |
| Consultar incidencia por ID | Solo si es el autor (`403` si no) | Cualquiera | Cualquiera |
| Cambiar estado de incidencia | No (`403`) | Sí | Sí |
| Eliminar incidencia | No (`403`) | No (`403`) | Sí |
| Consultar usuarios y cambiar roles | No (`403`) | No (`403`) | Sí |

## 6. Diseño de endpoints previstos

- **Autenticación (públicos)**:
  - `POST /auth/register` — Registro con `ROLE_USER` fijo y contraseña BCrypt (`201 Created`).
  - `POST /auth/login` — Validación de credenciales y devolución de JWT (`200 OK` / `401 Unauthorized`).
- **Incidencias (autenticados)**:
  - `POST /incidencias` — Crear incidencia (autor tomado del usuario autenticado, `201 Created`).
  - `GET /incidencias` — Si es `USER`, solo sus incidencias; si es `TECNICO`/`ADMIN`, todas (`200 OK`).
  - `GET /incidencias/{id}` — Detalle; si es `USER`, comprobar que `incidencia.autor.id == usuarioAutenticado.id` (si no, `403 Forbidden`).
  - `PATCH /incidencias/{id}/estado` — Cambiar estado (`TECNICO` / `ADMIN` vía `@PreAuthorize`).
  - `DELETE /incidencias/{id}` — Eliminar incidencia (`ADMIN` vía `@PreAuthorize`, `204 No Content`).
- **Administración de usuarios (`ROLE_ADMIN`)**:
  - `GET /usuarios` — Listar usuarios sin contraseñas (`ADMIN`).
  - `PATCH /usuarios/{id}/rol` — Cambiar rol validando que exista en los roles admitidos (`ADMIN`).

## 7. Puntos críticos a vigilar

1. **Reto principal (IDOR en `GET /incidencias/{id}`)**: No basta con filtrar en el listado o en el frontend; el backend debe comprobar la identidad autenticada al consultar un ID concreto y lanzar una excepción que devuelva `403 Forbidden` si un `USER` pide una incidencia ajena.
2. **Propiedad `jwt.secret` persistente**: Configurar una clave estable en `application.properties` (en vez de generarla aleatoria al arrancar como en el ejemplo inicial) para que los tokens válidos sigan funcionando tras reiniciar la aplicación.
3. **Diferencia `401` vs `403`**: Con `oauth2ResourceServer`, Spring Security devuelve `401 Unauthorized` si falta el token o es inválido/caducado en `JwtDecoder` (y en `/auth/login` si fallan las credenciales), y `403 Forbidden` cuando falla un `@PreAuthorize` / `requestMatchers` o cuando el backend rechaza el acceso a una incidencia ajena.
4. **Cuestión teórica de reflexión**: Qué pasa cuando a un usuario con un JWT válido se le cambia el rol en BD (el JWT conserva el claim `roles` antiguo hasta que caduca o vuelve a hacer login, salvo que se consulte en BD o se invalide/revoque el token).

## 8. Control de acceso en los endpoints de detalle de usuario

- `POST`, `GET` y `DELETE /usuarios/{usuarioId}/detalle-usuario` permiten actuar sobre el propio detalle al usuario autenticado y sobre cualquier detalle a `ADMIN`.
- `UsuarioService.obtenerUsuarioAutorizado(...)` centraliza la búsqueda del solicitante por email, la búsqueda del usuario destino y la regla `ROLE_ADMIN o mismo ID`; la verificación se aplica en el servicio para no depender solo del controller.
- `findDetalleUsuario` lee el detalle mediante `destino.getDetalleUsuario()`; no debe usar `DetalleUsuarioRepository.findById(usuarioId)`, porque el ID del usuario y el ID del detalle son distintos.
- Las operaciones administrativas `GET /usuarios` y `PATCH /usuarios/{id}/rol` siguen limitadas a `ADMIN`.
- `UsuarioService` vuelve a comprobar el rol `ADMIN` en las operaciones de listado y cambio de rol, además del `@PreAuthorize` del controlador; así la autorización se mantiene también si el servicio se invoca desde otro punto.
- `PATCH /usuarios/{id}/rol` acepta solo valores del enum `Rol`; `@NotNull` en el DTO genera `400` para un cuerpo sin rol y el servicio rechaza también una petición nula o sin rol.

## 9. Utilidades del usuario autenticado

- `UsuarioAutenticadoService` centraliza la carga del usuario a partir de `Authentication`, las comprobaciones de rol (`ADMIN`, `TECNICO` o ambos) y la regla de acceso al usuario propio o a `ADMIN`.
- `UsuarioService` usa este componente al gestionar detalles de usuario; `IncidenciaService` lo usa para resolver el autor y decidir si devuelve incidencias propias o todas.
- La regla de listado sigue el diseño del README: `ROLE_USER` ve las propias y `ROLE_TECNICO`/`ROLE_ADMIN` ven todas.
- También centraliza `comprobarUsuarioAutenticado`, `comprobarAdministrador` y `comprobarTecnicoOAdmin`, para aplicar la misma defensa de autenticación y roles desde `UsuarioService` e `IncidenciaService`, además del `@PreAuthorize` del controlador. Las validaciones específicas de requests e IDs permanecen en cada servicio de dominio.

## 10. Registro y BCrypt (en progreso)

- Se añadió `config/PasswordEncoderConfig`, que publica un `PasswordEncoder` basado en `BCryptPasswordEncoder` como bean de Spring.
- `service/AuthService.registrar` inyecta ese bean, rechaza email o DNI duplicados, guarda `passwordEncoder.encode(request.getPassword())`, asigna siempre `ROLE_USER` y devuelve `UsuarioResponse` sin la contraseña.
- `DuplicateResourceException` se convierte en HTTP `409 Conflict` por `GlobalExceptionHandler`.
- El mapeo de entidades a DTOs de respuesta se centraliza en `mapper/UsuarioMapper` y `mapper/IncidenciaMapper`; `AuthService`, `UsuarioService` e `IncidenciaService` los reutilizan para evitar duplicar conversiones.
- `POST /auth/register` está expuesto por `AuthController` y es público.
- `config/SecurityConfig` hace que la API sea stateless, valida JWT firmados con la clave Base64 de `jwt.secret` y exige el emisor configurado en `jwt.issuer`; también convierte el claim `roles` en autoridades de Spring.
- `service/CustomUserDetailsService` implementa `UserDetailsService` y busca `Usuario` por email para el flujo de autenticación con contraseña.
- `SecurityConfig` publica un `AuthenticationManager` basado en `DaoAuthenticationProvider`, que combina `CustomUserDetailsService` y `PasswordEncoder` para verificar email y contraseña.
- `AuthService.login` delega la validación de credenciales al `AuthenticationManager` y devuelve un JWT generado por `JwtService`. El token incluye `id`, `roles`, `iss`, `sub`, `iat`, `exp` y `nombre`.
- `JwtService` y `SecurityConfig` interpretan `jwt.secret` como una clave Base64 común; se generó una nueva clave de desarrollo aleatoria de 256 bits. Cambiar la clave invalida los tokens anteriores.
- `config/CorsConfig` registra CORS para las rutas de la API y `SecurityConfig` habilita su integración antes de la autenticación; sigue el alcance de desarrollo indicado por `AGENTS.md`.
