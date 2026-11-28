# Registro de peticiones y uso de IA (`PROMPTS.md`)

Este archivo documenta cronológicamente las peticiones reales realizadas a la IA (**Antigravity**), el motivo de cada una, qué se ha hecho y qué archivos se han creado o modificado. Sirve también como fuente fiel para la sección de prompts del `README.md`.

---

## Petición #1 — Análisis del enunciado y documentación inicial del proyecto

- **Fecha**: 2026-11-20
- **Prompt literal**:
  > Esto es una práctica que tengo que realizar. En un directorio más arriba de este proyecto, tengo un .txt con el enunciado completo sobre lo que hay que hacer exactamente con detalle. Quiero que lo analices y crees un README con lo que va a ser la app. un enunciado.md que contendrá exactamente el mismo enunciado pero formateado en .md, un AGENTS.md con instrucciones para los agentes, un CONTEXT.md con el contexto del proyecto también para los agentes y un archivo también en Markdown con las peticiones que le vaya haciendo a la IA bien documentadas con lo que he pedido, el porqué, lo que se ha hecho y modificado. Te tienes que basar en el enunciado para entender el proyecto completo y saber cómo documentar estos archivos. En el README vas a incorporar los pasos que debo seguir en orden si puede ser para ir haciéndolos uno a uno tranquilamente y entendiendo todo. Te preguntaré sobre todo dudas para entender cómo hacer todo. Haz que no sean super extensos pero que contengan toda la información relevante y necesaria que pienses que es importante además de los detalles.
- **Aclaraciones del usuario**:
  - Stack visto en clase: **Spring Boot (Web, Security, Data JPA)**.
  - Arquitectura por capas: `controller`, `service`, `repository`, `entity`, `dto`, `security`.
  - Herramienta de IA a declarar: **Antigravity** (agente integrado en el entorno de desarrollo).
  - Nombre de este archivo de registro: `PROMPTS.md`.
- **Por qué**:
  - Establecer desde el inicio una base documental clara antes de programar: tener el enunciado en Markdown, fijar las reglas para los agentes de IA (`AGENTS.md`, `CONTEXT.md`), disponer de un `README.md` con una hoja de ruta ordenada paso a paso para ir aprendiendo todo sin prisas, y empezar a registrar fielmente el uso de la IA.
- **Qué se ha hecho**:
  - Se leyó y analizó `../enunciado.txt`, `pom.xml` y la estructura inicial del proyecto Maven.
  - Se consultó al usuario el stack concreto y la arquitectura vista en clase.
  - Se redactaron los archivos base de documentación y guías del proyecto.
- **Archivos creados/modificados**:
  - Creado [`enunciado.md`](enunciado.md)
  - Creado [`README.md`](README.md)
  - Creado [`AGENTS.md`](AGENTS.md)
  - Creado [`CONTEXT.md`](CONTEXT.md)
  - Creado [`PROMPTS.md`](PROMPTS.md)

---

## Petición #2 — Añadir dependencias al `pom.xml` compatibles con Java 25

- **Fecha**: 2026-11-20
- **Prompt literal**:
  > Necesito que me añadas las dependencias al pom que utilizaré en las últimas versiones estables compatibles con java 25.
- **Aclaraciones del usuario**:
  - Driver de base de datos: **MariaDB** (`mariadb-java-client`).
  - Librería JWT: **io.jsonwebtoken (`jjwt` `0.13.0`)** (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`).
- **Por qué**:
  - Completar la primera parte del Paso 1 de la hoja de ruta: preparar el proyecto Maven como aplicación Spring Boot compatible con Java 25 y con todas las dependencias necesarias para API REST, seguridad, JPA, validaciones, MariaDB, JWT y testing.
- **Qué se ha hecho**:
  - Se comprobó la última versión estable de Spring Boot compatible con Java 25 (**`4.2.0`**) y la última versión estable de `jjwt` (**`0.13.0`**).
  - Se actualizó `pom.xml` añadiendo `spring-boot-starter-parent:4.2.0`, las dependencias (`spring-boot-starter-webmvc`, `spring-boot-starter-security`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `mariadb-java-client`, `jjwt-api`, `jjwt-impl`, `jjwt-jackson`, `spring-boot-starter-webmvc-test`, `spring-boot-starter-security-test`) y `spring-boot-maven-plugin`.
  - Se verificó la resolución de dependencias y compilación con Java 25 ejecutando `mvn test-compile` (`BUILD SUCCESS`).
- **Archivos creados/modificados**:
  - Modificado [`pom.xml`](pom.xml)
  - Actualizado [`CONTEXT.md`](CONTEXT.md)
  - Actualizado [`README.md`](README.md)
  - Actualizado [`PROMPTS.md`](PROMPTS.md)

---

## Petición #3 — Añadir anotaciones `@Pattern` en `Usuario` y `DetalleUsuario`

- **Fecha**: 2026-11-20
- **Prompt literal**:
  > Crea los Pattern en cada campo necesario en las clases de Usuario y Detalle, como email, dni, teléfono, ...
- **Por qué**:
  - Definir expresiones regulares (`@Pattern`) precisas para validar el formato de los campos de `Usuario` y `DetalleUsuario` (email con dominio válido, DNI/NIE, nombres, dirección, teléfono español y código postal) evitando errores de sintaxis en patrones complejos.
- **Qué se ha hecho**:
  - Se añadieron las anotaciones `@Pattern` con sus mensajes de validación en [`Usuario`](src/main/java/org/example/entity/Usuario.java) (`email`, `dni`, `nombre`, `apellidos`) y en [`DetalleUsuario`](src/main/java/org/example/entity/DetalleUsuario.java) (`calle`, `numero`, `poblacion`, `provincia`, `telefono`, `codigoPostal`).
- **Archivos creados/modificados**:
  - Modificado [`src/main/java/org/example/entity/Usuario.java`](src/main/java/org/example/entity/Usuario.java)
  - Modificado [`src/main/java/org/example/entity/DetalleUsuario.java`](src/main/java/org/example/entity/DetalleUsuario.java)
  - Actualizado [`PROMPTS.md`](PROMPTS.md)

---

## Petición #4 — Revisión, refactorización, dudas técnicas y comentarios en `Usuario` y `DetalleUsuario`

- **Fecha**: 2026-11-20
- **Prompts literales (hilo unificado de revisión y limpieza)**:
  > Cómo ves todas las clases que he ido creando antes de crear incidencias y demás, enfocándome en Usuario y DetalleUsuario?
  >
  > He corregido yo solo los errores críticos. Puedes arreglar los puntos problemáticos y aplicar la limpieza que me has comentado?
  >
  > Para qué sirve `@Valid` en `UsuarioController`?
  >
  > Y las funciones de `UserDetails` que hay en `Usuario` de `getAuthorities` y demás? Para qué son y qué hacen?
  >
  > Puedes poner algunos comentarios muy simples explicando algunas anotaciones más raras o métodos implementados y demás en todas las clases que tenemos?
  >
  > Me pone este aviso en los métodos de `UserDetails` en `Usuario`: `Not annotated method overrides method annotated with @NullMarked`. Qué significa?
- **Por qué**:
  - Auditar todo el código creado de `Usuario` y `DetalleUsuario` antes de avanzar a `Incidencia` y JWT, corregir inconsistencias de tipos/validaciones/DTOs, dejar la entidad preparada para Spring Security (`UserDetails`), entender cada pieza incorporada (`@Valid`, `UserDetails`, `@NullMarked`) y documentar el código con comentarios simples para poder explicarlo con claridad.
- **Qué se ha hecho**:
  - **Revisión inicial y correcciones del alumno**: Se detectaron incompatibilidades de IDs (`Long` vs `String`), `@GetMapping` duplicado y `@PreAuthorize` con `ROLE_ADMIN`; el alumno corrigió los fallos críticos iniciales.
  - **Limpieza y repositorios**: Se eliminaron las clases vacías `DetalleUsuarioService` y `DetalleUsuarioController`; se limpiaron imports sobrantes en `UsuarioRepository` añadiendo `findByEmailIgnoreCase`, `existsByEmailIgnoreCase` y `existsByDniIgnoreCase`; se añadió `@Repository` a `DetalleUsuarioRepository`.
  - **Preparación de `Usuario` para seguridad**: Se implementó `UserDetails` (`getAuthorities`, `getUsername`, `isAccountNonExpired`, `isAccountNonLocked`, `isCredentialsNonExpired`, `isEnabled`) con `@JsonIgnore`.
  - **DTOs y validación**: Se alineó `UsuarioRequest` con `Usuario` (`dni`, `@NotBlank`, `@NotNull`, `@Pattern`); se amplió `UsuarioResponse` con `Long id`, `dni`, `rol`, `activo`, `fechaNacimiento` y `fechaRegistro`; se crearon `DetalleUsuarioRequest`, `DetalleUsuarioResponse` y `CambioRolRequest` para no exponer entidades JPA ni provocar conflictos con `@NotNull` en `DetalleUsuario.usuario`.
  - **Servicio y controlador**: Se actualizaron `UsuarioService` y `UsuarioController` con DTOs, `@Valid`, `asignarDetalleUsuario`, filtro opcional `?nombre=` en `GET /usuarios`, `updateRol` implementado y `@PreAuthorize("hasRole('ADMIN')")` en `deleteDetalleUsuario`, `updateRol` y `findAll`.
  - **Dudas resueltas**: Se explicó el papel de `@Valid` en entradas `@RequestBody`, la función de cada método de `UserDetails` para Spring Security/BCrypt/JWT y el aviso estático `@NullMarked` de JSpecify en IntelliJ con Spring Boot 4 / Spring Security 7.
  - **Comentarios educativos y verificación**: Se añadieron comentarios simples en todas las clases sobre anotaciones y métodos clave, verificando la compilación con `./mvnw test-compile` (`BUILD SUCCESS`).
- **Archivos creados/modificados**:
  - Eliminados `src/main/java/org/example/service/DetalleUsuarioService.java` y `src/main/java/org/example/controller/DetalleUsuarioController.java`
  - Creados [`DetalleUsuarioRequest.java`](src/main/java/org/example/dto/DetalleUsuarioRequest.java), [`DetalleUsuarioResponse.java`](src/main/java/org/example/dto/DetalleUsuarioResponse.java), [`CambioRolRequest.java`](src/main/java/org/example/dto/CambioRolRequest.java)
  - Modificados [`Usuario.java`](src/main/java/org/example/entity/Usuario.java), [`DetalleUsuario.java`](src/main/java/org/example/entity/DetalleUsuario.java), [`Rol.java`](src/main/java/org/example/entity/Rol.java), [`UsuarioRepository.java`](src/main/java/org/example/repository/UsuarioRepository.java), [`DetalleUsuarioRepository.java`](src/main/java/org/example/repository/DetalleUsuarioRepository.java), [`UsuarioRequest.java`](src/main/java/org/example/dto/UsuarioRequest.java), [`UsuarioResponse.java`](src/main/java/org/example/dto/UsuarioResponse.java), [`UsuarioService.java`](src/main/java/org/example/service/UsuarioService.java), [`UsuarioController.java`](src/main/java/org/example/controller/UsuarioController.java), [`ResourceNotFoundException.java`](src/main/java/org/example/exception/ResourceNotFoundException.java)
  - Actualizado [`PROMPTS.md`](PROMPTS.md)

---

## Petición #5 — Implementación base de la entidad `Incidencia`, sus DTOs y revisión de avances

- **Fecha**: 2026-11-22
- **Prompt literal**:
  > Puedes crearme los atributos de Incidencia con sus anotaciones y validaciones y la clase entera menos la relación con Usuario que eso lo intento hacer yo? Yo también intentaré diseñar IncidenciaController y demás. El Repository ya lo tengo creado. Si ves algún error o recomendación de mejora, coméntamela. Puedes crearme también los DTOs necesarios para Incidencia?
- **Por qué**:
  - Construir los atributos básicos, validaciones y callbacks JPA (`@PrePersist`) de la entidad `Incidencia` junto con sus DTOs de entrada y salida siguiendo las convenciones del proyecto, dejando la relación `@ManyToOne` con `Usuario` y la lógica del controlador/servicio para que las implemente el alumno, y revisar `IncidenciaRepository` y `UsuarioController`.
- **Qué se ha hecho**:
  - Se implementó [`Incidencia.java`](src/main/java/org/example/entity/Incidencia.java) con `id`, `titulo`, `descripcion`, `fechaCreacion` (`updatable = false`), `estado` (`@Enumerated(EnumType.STRING)` con valor inicial `EstadoIncidencia.ABIERTA`), `@PrePersist` (`onCreate()`) y un comentario `TODO` donde añadir la relación con `Usuario`.
  - Se crearon los DTOs [`IncidenciaRequest.java`](src/main/java/org/example/dto/IncidenciaRequest.java) (`titulo`, `descripcion` validados), [`IncidenciaResponse.java`](src/main/java/org/example/dto/IncidenciaResponse.java) (`id`, `titulo`, `descripcion`, `fechaCreacion`, `estado`, `autorId`, `autorNombre`, `autorEmail`) y [`CambioEstadoRequest.java`](src/main/java/org/example/dto/CambioEstadoRequest.java) (`estado` para `PATCH /incidencias/{id}/estado`).
  - Se revisaron [`IncidenciaRepository.java`](src/main/java/org/example/repository/IncidenciaRepository.java) y [`UsuarioController.java`](src/main/java/org/example/controller/UsuarioController.java), aportando recomendaciones de mejora y compilando con `./mvnw test-compile` (`BUILD SUCCESS`).
- **Archivos creados/modificados**:
  - Modificado [`src/main/java/org/example/entity/Incidencia.java`](src/main/java/org/example/entity/Incidencia.java)
  - Creados [`IncidenciaRequest.java`](src/main/java/org/example/dto/IncidenciaRequest.java), [`IncidenciaResponse.java`](src/main/java/org/example/dto/IncidenciaResponse.java), [`CambioEstadoRequest.java`](src/main/java/org/example/dto/CambioEstadoRequest.java)
  - Actualizado [`PROMPTS.md`](PROMPTS.md)

---

## Petición #6 — Unificar autorización por propietario en los endpoints de detalle de usuario

- **Fecha**: 2026-11-23
- **Prompt literal**:
  > Vale. Puedes aplicar esta comprobación en los demás métodos y qutiar y extraer el código repetido en funciones y demás? Ya que se hacerlo perfectamente ya y lo he entendido.Se puede hacer de otra forma más idiomática o fácil que resulte menos tedioso y sea más seguro o con el mismo nivel de seguridad? [@UsuarioService.java](file:///media/usumaniana/CORSAIR%201TB/Formación/Grado%20Superior%20Desarrollo%20de%20Aplicaciones%20Multiplataforma/2º%20Año/PDAU/UT3/API%20incidencias%20centro%20JWT/IncidenciasCentro/src/main/java/org/example/service/UsuarioService.java)
- **Por qué**:
  - Aplicar una regla coherente de propiedad en las operaciones del detalle de usuario, evitar duplicar la búsqueda del solicitante/destino y la comprobación de rol, y valorar una forma de implementación más clara sin reducir la seguridad.
- **Qué se ha hecho**:
  - Se extrajo a `obtenerUsuarioAutorizado` la carga del usuario autenticado, la búsqueda del usuario de la ruta y la regla `ADMIN o propietario`; se usa al crear, consultar y borrar el detalle. Para usuarios no administradores se compara primero el ID de la ruta con el propio, evitando revelar si existe un ID ajeno.
  - `findDetalleUsuario` obtiene el detalle desde la relación del usuario destino, evitando buscarlo por error usando el ID del usuario como si fuera el ID del detalle.
  - El borrado permite al propietario y a `ADMIN`, devuelve `404` si no existe el usuario o su detalle, y el controller devuelve `204` al completarse.
  - Se mantuvieron las operaciones generales de listado y modificación de roles limitadas a `ADMIN`.
- **Archivos creados/modificados**:
  - Modificados [`src/main/java/org/example/service/UsuarioService.java`](src/main/java/org/example/service/UsuarioService.java), [`src/main/java/org/example/controller/UsuarioController.java`](src/main/java/org/example/controller/UsuarioController.java) y [`CONTEXT.md`](CONTEXT.md)
  - Actualizado [`PROMPTS.md`](PROMPTS.md)

---



## Petición #7 — Revisar el cambio de rol y unificar las comprobaciones de seguridad

- **Fecha**: 2026-11-24
- **Petición (redacción corregida)**:
  > ¿Cómo valoras el método y el endpoint para cambiar el rol? ¿Cumplen los requisitos de seguridad y funcionamiento? Aplica en `UsuarioService` los principios de seguridad y validación de `IncidenciaService`, adaptados a las operaciones de usuario.
  >
  > Después, reduce la duplicación trasladando las comprobaciones de seguridad compartidas a `UsuarioAutenticadoService` o a una alternativa común que resulte profesional, ordenada y segura. Evita crear servicios innecesarios: conserva en cada servicio de dominio las validaciones específicas de sus datos. No añadas una entrada nueva a `PROMPTS.md`; integra el trabajo en esta petición.
- **Por qué**:
  - El cambio de rol y el listado de usuarios estaban protegidos en el controlador, pero el servicio no repetía esa autorización. Añadir defensa en profundidad evita que una llamada desde otra parte de la aplicación eluda la regla. Al aplicar las mismas comprobaciones a las incidencias apareció lógica de autenticación y roles duplicada en `UsuarioService` e `IncidenciaService`. Centralizar esa parte en el servicio existente de usuario autenticado mantiene una sola definición de las reglas comunes, mientras que las validaciones de campos e identificadores permanecen junto a la lógica de cada dominio.
- **Qué se ha hecho**:
  - Se mantuvo `@PreAuthorize("hasRole('ADMIN')")` y se añadió la comprobación administrativa correspondiente en el servicio para listar usuarios y cambiar roles, pasando `Authentication` desde el controlador.
  - El cambio de rol comprueba defensivamente que el request y el rol no sean nulos. El handler devuelve `400 Bad Request`; el enum `Rol` restringe los valores admitidos y `@Valid` aplica `@NotNull` a las peticiones HTTP.
  - Se añadieron en `IncidenciaService` comprobaciones defensivas de autenticación y roles, valores del request e identificadores. El cambio de estado requiere un técnico o administrador en el servicio además de la protección del controlador.
  - Se centralizaron en `UsuarioAutenticadoService` las comprobaciones reutilizables de usuario autenticado, administrador y técnico/administrador. Ambos servicios usan esta lógica común; las validaciones propias de cada request e ID siguen en sus respectivos servicios.
  - Se documentó que los JWT emitidos antes de un cambio de rol mantienen los permisos incluidos hasta que caduquen o se renueven; modificar el rol en la base de datos no actualiza automáticamente las autoridades de esos tokens.
- **Archivos creados/modificados**:
  - Modificados `src/main/java/org/example/service/UsuarioService.java`, `src/main/java/org/example/service/IncidenciaService.java`, `src/main/java/org/example/service/UsuarioAutenticadoService.java`, `src/main/java/org/example/controller/UsuarioController.java`, `src/main/java/org/example/controller/IncidenciaController.java`, `src/main/java/org/example/exception/GlobalExceptionHandler.java` y `CONTEXT.md`.

## Ruta de aprendizaje — Seguridad, registro y login

> Esta ruta es una fase distinta del trabajo anterior: el objetivo principal es aprender desde cero cómo funciona seguridad y poder explicar el código, no delegar una implementación que el alumno ya sabe hacer.

### Paso 1 — Preparar BCrypt

- **Fecha**: 2026-11-24
- **Prompt inicial que enmarca la ruta**:
  > Ya tengo estructurado todo sobre los endpoints y demás. Ahora pasamos al tema de seguridad y registro y login. En esta parte estoy totalmente perdido. Me tienes que guiar y explicar todo para que yo lo entienda.
- **Continuación literal**:
  > Vale. Entiendo. Continuemos. [@Usuario.java](file:///media/usumaniana/CORSAIR%201TB/Formación/Grado%20Superior%20Desarrollo%20de%20Aplicaciones%20Multiplataforma/2º%20Año/PDAU/UT3/API%20incidencias%20centro%20JWT/IncidenciasCentro/src/main/java/org/example/entity/Usuario.java)
- **Por qué**:
  - Aprender cómo se almacenan contraseñas de forma segura y cómo Spring proporciona BCrypt al servicio de registro, avanzando en pasos pequeños y explicados.
- **Qué se ha hecho**:
  - Se creó `PasswordEncoderConfig` con un bean `PasswordEncoder` basado en `BCryptPasswordEncoder`. Todavía no hay endpoint de registro; el bean queda preparado para inyectarlo en el siguiente paso.
- **Archivos creados/modificados**:
  - Creado `src/main/java/org/example/config/PasswordEncoderConfig.java`
  - Actualizados `CONTEXT.md` y `PROMPTS.md`

### Paso 2 — Usar BCrypt en el servicio de registro

- **Fecha**: 2026-11-24
- **Continuación literal**:
  > Vale. Continúamos. En la petición añade también parte del prompt inicial, para que se entienda que quería la explicación y una guía desde 0. Puedes hacerlo con un formato diferente las nuevas peticiones, indicanod de qué se tratan y diferenciándolas de las demás para que se entienda que es una parte diferente del proyecto y que esta vez se piden para aprender, no para ahorrar tiempo con código que yo mismo sé implementar.[@PasswordEncoderConfig.java](file:///media/usumaniana/CORSAIR%201TB/Formación/Grado%20Superior%20Desarrollo%20de%20Aplicaciones%20Multiplataforma/2º%20Año/PDAU/UT3/API%20incidencias%20centro%20JWT/IncidenciasCentro/src/main/java/org/example/config/PasswordEncoderConfig.java)
- **Por qué**:
  - Continuar la ruta didáctica llevando BCrypt al servicio y dejar claro en el historial que el código se incorpora para estudiar el flujo de registro.
- **Qué se ha hecho**:
  - Se creó `AuthService.registrar`: detecta email o DNI duplicados, codifica la contraseña con el bean BCrypt, asigna `ROLE_USER` en el servidor y devuelve `UsuarioResponse` sin incluir la contraseña.
  - Se añadió una excepción de conflicto y su respuesta HTTP `409`.
- **Archivos creados/modificados**:
  - Creados `src/main/java/org/example/service/AuthService.java` y `src/main/java/org/example/exception/DuplicateResourceException.java`
  - Modificado `src/main/java/org/example/exception/GlobalExceptionHandler.java`
  - Actualizados `CONTEXT.md` y `PROMPTS.md`

### Paso 3 — Endpoint de registro y validación de JWT en la API

- **Fecha**: 2026-11-24
- **Continuación literal**:
  > Vale. Pues seguimos con la seguridad. [@AuthService.java](file:///media/usumaniana/CORSAIR%201TB/Formación/Grado%20Superior%20Desarrollo%20de%20Aplicaciones%20Multiplataforma/2º%20Año/PDAU/UT3/API%20incidencias%20centro%20JWT/IncidenciasCentro/src/main/java/org/example/service/AuthService.java)
- **Propósito didáctico**:
  - Continuar la ruta iniciada con «Ya tengo estructurado todo sobre los endpoints y demás. Ahora pasamos al tema de seguridad y registro y login. En esta parte estoy totalmente perdido. Me tienes que guiar y explicar todo para que yo lo entienda», explicando cómo se expone el registro y cómo Spring protege el resto de rutas mediante JWT.
- **Qué se ha hecho**:
  - Se creó `AuthController` con `POST /auth/register`, validación `@Valid` y respuesta `201 Created`.
  - Se creó `SecurityConfig`: permite el registro y login sin token, desactiva sesiones y formularios, exige token en las demás rutas y configura la validación HS256, expiración/emisor y conversión del claim `roles`.
  - La generación del token y el endpoint de login quedan para el siguiente paso.
- **Archivos creados/modificados**:
  - Creados `src/main/java/org/example/controller/AuthController.java` y `src/main/java/org/example/config/SecurityConfig.java`
  - Actualizados `CONTEXT.md` y `PROMPTS.md`

### Paso 4 — Enseñar a Spring dónde cargar las cuentas

- **Fecha**: 2026-11-24
- **Continuación literal**:
  > Ya está. Continuamos con eso.[@AuthService.java](file:///media/usumaniana/CORSAIR%201TB/Formación/Grado%20Superior%20Desarrollo%20de%20Aplicaciones%20Multiplataforma/2º%20Año/PDAU/UT3/API%20incidencias%20centro%20JWT/IncidenciasCentro/src/main/java/org/example/service/AuthService.java)
- **Propósito didáctico**:
  - Aprender cómo Spring Security carga un usuario por email para autenticarlo, como parte de la ruta de seguridad, registro y login solicitada desde cero.
- **Qué se ha hecho**:
  - Se creó `CustomUserDetailsService`, que implementa `UserDetailsService`, busca el email con `UsuarioRepository` y devuelve `Usuario`, que ya implementa `UserDetails`.
  - El siguiente paso será conectar este servicio y el `PasswordEncoder` mediante `DaoAuthenticationProvider` y exponer el `AuthenticationManager` para que `AuthService.login` delegue allí la comprobación de credenciales.
- **Archivos creados/modificados**:
  - Creado `src/main/java/org/example/service/CustomUserDetailsService.java`
  - Actualizados `CONTEXT.md` y `PROMPTS.md`

### Paso 5 — Conectar el cargador de usuarios con BCrypt

- **Fecha**: 2026-11-24
- **Continuación literal**:
  > Es complicao esto eh, entonces, ahora qué sigue? [@CustomUserDetailsService.java](file:///media/usumaniana/CORSAIR%201TB/Formación/Grado%20Superior%20Desarrollo%20de%20Aplicaciones%20Multiplataforma/2º%20Año/PDAU/UT3/API%20incidencias%20centro%20JWT/IncidenciasCentro/src/main/java/org/example/service/CustomUserDetailsService.java)
- **Propósito didáctico**:
  - Reducir la complejidad del login a un paso: conectar el servicio que carga cuentas con BCrypt mediante los componentes estándar de Spring Security.
- **Qué se ha hecho**:
  - `SecurityConfig` ahora publica un `AuthenticationManager` que usa `DaoAuthenticationProvider`, `CustomUserDetailsService` y `PasswordEncoder`. `AuthService.login` aún no lo invoca; ese será el siguiente paso.
- **Archivos creados/modificados**:
  - Modificado `src/main/java/org/example/config/SecurityConfig.java`
  - Actualizados `CONTEXT.md` y `PROMPTS.md`

### Paso 6 — Validar credenciales y emitir el JWT

- **Fecha**: 2026-11-24
- **Continuación literal**:
  > Vale. Continuamos con eso mismo.[@SecurityConfig.java](file:///media/usumaniana/CORSAIR%201TB/Formación/Grado%20Superior%20Desarrollo%20de%20Aplicaciones%20Multiplataforma/2º%20Año/PDAU/UT3/API%20incidencias%20centro%20JWT/IncidenciasCentro/src/main/java/org/example/config/SecurityConfig.java)
- **Propósito didáctico**:
  - Completar el flujo de login de la ruta de aprendizaje: validar credenciales mediante Spring Security y solo después firmar el JWT de respuesta.
- **Qué se ha hecho**:
  - `AuthService.login` entrega email y contraseña al `AuthenticationManager`; si autentica, pide el token a `JwtService` y devuelve `LoginResponse`.
  - Se creó `JwtService`, que firma con JJWT HS256 e incluye identificador, roles, emisor, asunto, fechas y nombre. Se filtran las autoridades que no son roles.
  - `GlobalExceptionHandler` transforma errores de autenticación en `401` genérico.
  - `jwt.secret` ahora es una clave aleatoria Base64 de 256 bits compartida por el emisor y el decodificador. Se reemplazó el valor anterior de desarrollo; cualquier token firmado con la clave anterior deja de ser válido.
- **Archivos creados/modificados**:
  - Creado `src/main/java/org/example/service/JwtService.java`
  - Modificados `src/main/java/org/example/service/AuthService.java`, `src/main/java/org/example/config/SecurityConfig.java`, `src/main/java/org/example/exception/GlobalExceptionHandler.java` y `src/main/resources/application.properties`
  - Actualizados `CONTEXT.md` y `PROMPTS.md`

### Paso 7 — Añadir comentarios para estudiar el flujo de login y JWT

- **Fecha**: 2026-11-24
- **Continuación literal**:
  > Puedes poner comentarios en algunas partes de las nuevas clases para explicar brevemetne qué hacen algunas líneas y métodos y tal, como ya hay, pero donde creas que más falta hacen? [@JwtService.java](file:///media/usumaniana/CORSAIR%201TB/Formación/Grado%20Superior%20Desarrollo%20de%20Aplicaciones%20Multiplataforma/2º%20Año/PDAU/UT3/API%20incidencias%20centro%20JWT/IncidenciasCentro/src/main/java/org/example/service/JwtService.java)
- **Propósito didáctico**:
  - Aclarar las partes menos evidentes del código incorporado para poder explicar el flujo de autenticación y emisión/validación JWT.
- **Qué se ha hecho**:
  - Se añadieron comentarios breves sobre la clave Base64, el principal autenticado, los claims y la firma del token, la autenticación delegada y la extracción de roles.
- **Archivos creados/modificados**:
  - Comentarios añadidos a `src/main/java/org/example/service/JwtService.java`, `src/main/java/org/example/service/AuthService.java` y `src/main/java/org/example/config/SecurityConfig.java`
  - Actualizado `PROMPTS.md`

### Paso 8 — Configurar CORS para el frontend

- **Fecha**: 2026-11-24
- **Continuación literal**:
  > Solo me interesaría configurar el CORS. Lo demás da un poco igual para lo que es no? Al menos en el enunciado no lo pide como tal.[@README.md](file:///media/usumaniana/CORSAIR%201TB/Formación/Grado%20Superior%20Desarrollo%20de%20Aplicaciones%20Multiplataforma/2º%20Año/PDAU/UT3/API%20incidencias%20centro%20JWT/IncidenciasCentro/README.md)
- **Propósito didáctico**:
  - Completar CORS, incluido en el paso de seguridad del README y en las convenciones del proyecto, para permitir peticiones del frontend en navegador.
- **Qué se ha hecho**:
  - Se creó `CorsConfig` con `WebMvcConfigurer`, orígenes permitidos por el patrón de desarrollo del proyecto, métodos HTTP de la API, cabeceras `Authorization`, `Content-Type` y `Accept`, y caché de preflight.
  - Se habilitó `.cors(Customizer.withDefaults())` en `SecurityConfig` para que Spring Security aplique esa configuración antes de exigir autenticación.
- **Archivos creados/modificados**:
  - Creado `src/main/java/org/example/config/CorsConfig.java`
  - Modificados `src/main/java/org/example/config/SecurityConfig.java` y `CONTEXT.md`
  - Actualizado `PROMPTS.md`

### Paso 9 — Preparar documentación de entrega para GitHub

- **Fecha**: 2026-11-24
- **Prompt literal**:
  > Puedes crear el .gitignore y modificar el README y toda la documentación necesaria que se pide, bien estructurada para subirla a github? No hace falta hacer pruebas automatizadas. Lo de las credenciales tampoco es problema, porque solo sirve como tarea para el profesor, sabes? Qué recomiendas más hacer teniendo en cuenta el enunciado y demás?
- **Propósito**:
  - Dejar el repositorio documentado de acuerdo con el estado real y los apartados de entrega del enunciado.
- **Qué se ha hecho**:
  - Reescrito el README como guía de instalación, ejecución, rutas, preparación de roles, ejemplos de API, lista de verificaciones manuales y pendientes de entrega.
  - Añadido `.gitignore` para artefactos de Maven, IDE, variables locales y datos persistentes de MariaDB.
  - Añadido `.env.example` para facilitar el arranque local de Docker Compose sin versionar `.env`.
  - Actualizado el resumen del estado en `CONTEXT.md`.
- **Archivos creados/modificados**:
  - Creado `.gitignore` y `.env.example`.
  - Modificados `README.md`, `CONTEXT.md` y `PROMPTS.md`.

---

## Petición #8 — Auditoría final, pulido del backend y actualización de documentación

- **Fecha**: 2026-11-28
- **Prompts literales**:
  > Buenas. Mira si tengo el proyecto completamente terminado con todos los requisitos que se pedían terminados y completos y sin errores. Voy a intentar hacer el vídeo que se pide cuanto antes. Mira si falta algo por pulir y cómo tiene que ser el vídeo.
  >
  > Me parece bien que pulas esos detalles en el backend y actualizar la documentación al estado actual y real, junto con todo lo demás que comentas.
- **Por qué**:
  - Verificar que el proyecto cumple todos los requisitos de [`enunciado.md`](enunciado.md) sin errores de compilación ni cabos sueltos antes de grabar el vídeo de entrega, pulir el manejo de errores `400` en JSON/enums/parámetros y actualizar `README.md` y `CONTEXT.md` con el estado real (incluyendo el frontend ya implementado, los prompts reales, las decisiones técnicas y la reflexión «Para pensar»).
- **Qué se ha hecho**:
  - Se auditó el backend, el frontend en `src/main/resources/static/`, la compilación con `./mvnw test-compile` y los requisitos del vídeo de entrega.
  - Se añadieron manejadores para `HttpMessageNotReadableException` y `MethodArgumentTypeMismatchException` en [`GlobalExceptionHandler.java`](src/main/java/org/example/exception/GlobalExceptionHandler.java) devolviendo `400 Bad Request` en formato `ApiError`.
  - Se permitió `/error` en [`SecurityConfig.java`](src/main/java/org/example/config/SecurityConfig.java) para evitar que errores en rutas públicas se enmascaren como `401`, y se eliminaron imports sin usar en [`AuthController.java`](src/main/java/org/example/controller/AuthController.java) y [`Usuario.java`](src/main/java/org/example/entity/Usuario.java).
  - Se actualizó [`README.md`](README.md) al estado real (instrucciones de ejecución de backend y frontend, prompts reales, problemas encontrados y decisiones técnicas, y reflexión «Para pensar») y se sincronizó [`CONTEXT.md`](CONTEXT.md).
- **Archivos creados/modificados**:
  - Modificados [`src/main/java/org/example/exception/GlobalExceptionHandler.java`](src/main/java/org/example/exception/GlobalExceptionHandler.java), [`src/main/java/org/example/config/SecurityConfig.java`](src/main/java/org/example/config/SecurityConfig.java), [`src/main/java/org/example/controller/AuthController.java`](src/main/java/org/example/controller/AuthController.java) y [`src/main/java/org/example/entity/Usuario.java`](src/main/java/org/example/entity/Usuario.java).
  - Actualizados [`README.md`](README.md), [`CONTEXT.md`](CONTEXT.md) y [`PROMPTS.md`](PROMPTS.md).

<!-- Plantilla para próximas peticiones:

## Petición #N — Título breve

- **Fecha**: YYYY-MM-DD
- **Prompt literal**:
  > ...
- **Por qué**:
  - ...
- **Qué se ha hecho**:
  - ...
- **Archivos creados/modificados**:
  - ...

-->
