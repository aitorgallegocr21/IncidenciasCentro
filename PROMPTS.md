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
