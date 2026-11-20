# CONTEXT.md — Contexto del proyecto

Resumen técnico vivo del proyecto **IncidenciasCentro** para orientar rápidamente a cualquier agente de IA al iniciar una sesión.

## 1. Qué es el proyecto

API REST en **Spring Boot** con autenticación **JWT** y un frontend básico en **HTML + JavaScript** para registrar y gestionar incidencias de un centro educativo (averías en aulas, problemas con equipos informáticos, etc.).

Referencia completa de requisitos: [`enunciado.md`](enunciado.md).
Guía paso a paso y documentación principal: [`README.md`](README.md).

## 2. Estado actual del repositorio

- **Fase actual**: 1 (en curso) — Dependencias configuradas en [`pom.xml`](pom.xml); pendiente configurar `application.properties` y crear la estructura de paquetes.
- **Stack configurado en `pom.xml`**:
  - **Spring Boot `4.2.0`** (compatible con Java 25; usa `spring-boot-starter-webmvc` en lugar de `spring-boot-starter-web`).
  - **Seguridad y JPA**: `spring-boot-starter-security`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`.
  - **Base de datos**: MariaDB (`org.mariadb.jdbc:mariadb-java-client`).
  - **JWT**: `io.jsonwebtoken` (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`) versión `0.13.0` (Spring Boot 4 usa Jackson 3 por defecto, pero gestiona Jackson 2 en su BOM para coexistir con `jjwt-jackson`).
- **Código existente**: [`Main.java`](src/main/java/org/example/Main.java) sigue siendo la plantilla inicial; falta crear la clase `@SpringBootApplication` y los paquetes por capas.
- **Documentación**: `README.md`, `enunciado.md`, `AGENTS.md`, `CONTEXT.md` y `PROMPTS.md`.

## 3. Modelo de dominio previsto

- **Usuario** (`Usuario`):
  - `id`, `username` (o `email`), `password` (hash BCrypt), `rol` (`ROLE_USER`, `ROLE_TECNICO`, `ROLE_ADMIN`), y opcionalmente un campo no sensible (p. ej. `nombreCompleto` o `departamento`) útil para el claim adicional del JWT.
- **Incidencia** (`Incidencia`):
  - `id`, `titulo`, `descripcion`, `fechaCreacion`, `estado` (`EstadoIncidencia`: `ABIERTA`, `EN_PROCESO`, `RESUELTA`), `autor` (relación `@ManyToOne` con `Usuario`).

## 4. Matriz de permisos

| Operación | `ROLE_USER` | `ROLE_TECNICO` | `ROLE_ADMIN` |
| --- | :---: | :---: | :---: |
| Registro y Login (`/auth/**`) | Público | Público | Público |
| Crear incidencia | Sí (autor = usuario logueado) | Sí | Sí |
| Listar incidencias | Solo las suyas | Todas | Todas |
| Consultar incidencia por ID | Solo si es el autor (`403` si no) | Cualquiera | Cualquiera |
| Cambiar estado de incidencia | No (`403`) | Sí | Sí |
| Eliminar incidencia | No (`403`) | No (`403`) | Sí |
| Consultar usuarios y cambiar roles | No (`403`) | No (`403`) | Sí |

## 5. Diseño de endpoints previstos

- **Autenticación (públicos)**:
  - `POST /auth/register` — Registro con `ROLE_USER` fijo y contraseña BCrypt.
  - `POST /auth/login` — Validación de credenciales y devolución de JWT.
- **Incidencias (autenticados)**:
  - `POST /incidencias` — Crear incidencia (autor tomado del token).
  - `GET /incidencias` — Si es `USER`, solo sus incidencias; si es `TECNICO`/`ADMIN`, todas.
  - `GET /incidencias/{id}` — Detalle; si es `USER`, comprobar que `incidencia.autor.id == usuarioAutenticado.id` (si no, `403`).
  - `PATCH /incidencias/{id}/estado` (o `PUT`) — Cambiar estado (`TECNICO` / `ADMIN`).
  - `DELETE /incidencias/{id}` — Eliminar incidencia (`ADMIN`).
- **Administración de usuarios (`ROLE_ADMIN`)**:
  - `GET /usuarios` (o `/admin/usuarios`) — Listar usuarios (sin contraseñas).
  - `PATCH /usuarios/{id}/rol` (o `/admin/usuarios/{id}/rol`) — Cambiar rol validando que exista en los roles admitidos.

## 6. Puntos críticos a vigilar

1. **Reto principal (IDOR en `GET /incidencias/{id}`)**: No basta con filtrar en el listado o en el frontend; el backend debe comprobar la identidad autenticada al consultar un ID concreto.
2. **Propiedad `jwt.secret` persistente**: Configurar una clave estable en `application.properties` para que los tokens válidos sigan funcionando tras reiniciar la aplicación.
3. **Diferencia `401` vs `403`**: Asegurar un `AuthenticationEntryPoint` (`401` cuando falta el token o es inválido/caducado) y un `AccessDeniedHandler` / excepción controlada (`403` cuando el rol o la autoría no permiten la operación).
4. **Cuestión teórica de reflexión**: Qué pasa cuando a un usuario con un JWT válido se le cambia el rol en BD (el JWT conserva el rol antiguo hasta que caduca o vuelve a hacer login, salvo que se consulte el rol en BD en cada petición o se invalide/revoque el token).
