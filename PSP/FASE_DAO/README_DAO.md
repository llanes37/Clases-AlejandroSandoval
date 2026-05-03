# DAO — Data Access Object (Resumen)

Este módulo complementa el proyecto PSP para 2º DAM. El objetivo es introducir el patrón DAO y aplicarlo a la persistencia del chat:

- Diseño de interfaces DAO (p. ej., `MensajeDAO`).
- Implementaciones múltiples: memoria, fichero NDJSON y opcional JDBC/H2.
- Inyección en servicios para desacoplar la lógica de negocio.
- Pruebas unitarias con MemoryDAO y de integración con File/JDBC.

Ver la guía completa en `00_GUIA_CURSO_DAO.md` y los ejercicios en `ejercicios_dao.md`.
