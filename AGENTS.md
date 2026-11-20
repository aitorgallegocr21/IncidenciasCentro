# AGENTS.md — Instrucciones para agentes de IA

Este archivo define las reglas, convenciones y límites que debe respetar cualquier agente de IA que colabore en **IncidenciasCentro**.

## 1. Modo de trabajo y rol educativo

- Este proyecto es una **práctica académica**. El alumno debe comprender y ser capaz de explicar cada línea de código del backend.
- **No generes bloques enormes de golpe sin explicarlos.** Avanza paso a paso, manteniendo cambios limpios, legibles y fáciles de entender.
- Cuando introduzcas una clase, anotación o configuración relevante, explica brevemente **qué hace y por qué se necesita**.
- Mantén un historial limpio de peticiones: tras cada interacción relevante en la que el usuario pida implementar, modificar o corregir algo, actualiza [`PROMPTS.md`](PROMPTS.md) con el prompt literal, el motivo, lo realizado y los archivos modificados. Actualiza [`CONTEXT.md`](CONTEXT.md) si cambia el estado arquitectónico o las dependencias del proyecto.

## 2. Stack tecnológico y restricciones de clase

- **Lenguaje y Framework**: Java + Spring Boot (Spring Web, Spring Security, Spring Data JPA).
- **Seguridad**:
  - Autenticación **stateless** mediante **JWT** (sin sesiones HTTP en servidor).
  - Cifrado de contraseñas con **BCrypt** (`BCryptPasswordEncoder`).
- **Persistencia**: Spring Data JPA (`JpaRepository`). La base de datos concreta (H2, MySQL/MariaDB o PostgreSQL) se configurará en `application.properties` según lo visto en clase.
- **Frontend**: HTML + CSS + JavaScript puro (Vanilla JS con `fetch`), servido de forma estática o independiente sin frameworks SPA (no usar React, Angular, Vue ni similares salvo indicación expresa).
- **Restricción estricta**: **No utilices tecnologías, librerías, anotaciones avanzadas ni patrones que no sean habituales de clase** (p. ej. no usar MapStruct, Lombok si no se ha pedido, WebFlux, OAuth2 Authorization Server, Redis, etc.). Si en algún punto hace falta introducir una librería o técnica nueva (por ejemplo la librería JWT), explícala brevemente antes de incorporarla.

## 3. Arquitectura y convenciones de código

Organizar el backend siguiendo la arquitectura por capas dentro del paquete base del proyecto:

- `entity/` — Entidades JPA (`Usuario`, `Incidencia`, enums como `EstadoIncidencia` o `Rol`).
- `repository/` — Interfaces `JpaRepository`.
- `dto/` — Objetos de transferencia para peticiones y respuestas (no exponer entidades JPA ni contraseñas en las respuestas JSON).
- `service/` — Lógica de negocio, validaciones de dominio y comprobaciones de propiedad/autoría.
- `controller/` — Controladores `@RestController` con rutas limpias, códigos HTTP adecuados (`200`, `201`, `204`, `400`, `401`, `403`, `404`) y validación de entrada.
- `security/` — `SecurityConfig`, filtro JWT (`OncePerRequestFilter`), utilidades/servicio JWT, `UserDetailsService` y manejo de respuestas `401`/`403` si aplica.
- `exception/` — Manejo global de excepciones (`@RestControllerAdvice`) para devolver errores claros en JSON (especialmente útil para que el frontend los muestre).

Convenciones generales:
- Nombres de clases en `PascalCase`, métodos y variables en `camelCase`, constantes/enums en `UPPER_SNAKE_CASE`.
- Roles con prefijo estándar de Spring Security: `ROLE_USER`, `ROLE_TECNICO`, `ROLE_ADMIN`.
- Usar inyección de dependencias por constructor.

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
