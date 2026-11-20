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
