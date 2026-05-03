# 📘 GUÍA DEL CURSO — DAO (Data Access Object) para 2º DAM

> Complemento ideal de PSP y AD: separa la lógica de negocio del acceso a datos, mejora testabilidad y mantenibilidad del código.

---

## 🎯 Objetivos del módulo

- Comprender el patrón DAO, su motivación y beneficios.
- Diseñar interfaces DAO orientadas a casos de uso.
- Implementar DAO sobre diferentes backends: memoria, fichero (NDJSON) y JDBC/H2.
- Inyectar DAO en servicios (principio de inversión de dependencias).
- Escribir pruebas unitarias con dobles de test (MemoryDAO).
- Gestionar errores, transacciones y rendimiento básico.

Resultados de aprendizaje (RA):
- RA1: Aplica patrones de diseño para separar responsabilidades.
- RA2: Implementa persistencia simple (ficheros y JDBC) con seguridad y eficacia.
- RA3: Prueba e integra componentes de acceso a datos.

---

## 🧭 Público y prerrequisitos

- Dirigido a 2º DAM (módulos PSP/AD).
- Conocimientos previos: Java SE, colecciones, excepciones, I/O básico, nociones de TCP/REST (del proyecto PSP), SQL básico.

---

## 🗺️ Contenidos (temario)

1) Introducción
- Problema a resolver: acoplamiento entre lógica y persistencia.
- Patrón DAO vs Repository: similitudes y diferencias.
- Interfaces, implementaciones y dependencias.

2) Modelado y contratos
- Entidades y DTOs.
- Diseño de interfaces DAO: operaciones, parámetros y valores de retorno.
- Errores y excepciones checked/unchecked en DAO.

3) Implementaciones
- MemoryDAO (in‑memory): rápido para tests y prototipos.
- FileDAO (NDJSON): formato y estrategia de append, lectura incremental.
- JDBC/H2: driver, conexión, consultas parametrizadas, transacciones.

4) Inyección y servicios
- Inversión de dependencias: la lógica de negocio recibe interfaces.
- Wiring manual vs frameworks (mención a Spring DI, no requerido).

5) Pruebas
- Doble de test: MemoryDAO.
- JUnit básico y aserciones.
- Tests de integración para FileDAO/JDBCDAO.

6) Calidad y rendimiento
- Pool de conexiones (visión general), batch operations.
- Bloqueos, concurrencia y locks sencillos en FileDAO.
- Logging y trazabilidad.

7) Seguridad
- Validación de entrada y sanitización.
- Inyección SQL (prepared statements) en JDBC.

---

## 🗓️ Planificación sugerida (8-10 h)

- Sesión 1 (2 h): Motivación, diseño de interface DAO y MemoryDAO. Ejercicios intro.
- Sesión 2 (2 h): FileDAO NDJSON + locks + tests de integración.
- Sesión 3 (2 h): JDBC/H2 (opcional según tiempo) + prepared statements + mini‑transacción.
- Sesión 4 (2-4 h): Integración en proyecto PSP (Fase 4 y Final), evaluación práctica.

---

## 🧪 Prácticas clave (resumen)

- P1: Diseña `MensajeDAO` y crea `MemoryMensajeDAO`.
- P2: Implementa `FileMensajeDAO` (NDJSON) con append thread‑safe y método `ultimos(sala, n)`.
- P3 (opcional): `JdbcMensajeDAO` con H2, tabla `mensajes(id, ts, user, text, sala)` y CRUD mínimo.
- P4: Refactoriza Fase 4 y Proyecto Final para inyectar `MensajeDAO`.
- P5: Tests unitarios con MemoryDAO + tests de integración para File/JDBC.

---

## 🧰 Herramientas y materiales

- Java 8+ (o 17 LTS), VS Code.
- JUnit 5 (para tests, opcional si no usas Maven/Gradle; se puede compilar con classpath manual).
- H2 Database (opcional) para JDBC en memoria.

---

## 📏 Evaluación y rúbrica

- 40% Funcionalidad: interfaces coherentes y DAO operativos.
- 20% Código limpio: separación clara, nombres y comentarios.
- 20% Pruebas: unitarias (Memory) e integración (File/JDBC si aplica).
- 10% Manejo de errores/seguridad: validaciones, SQL parametrizado.
- 10% Documentación: README y guía de uso.

Bonus: migrar de FileDAO a JDBCDAO sin tocar servicios (5p).

---

## 🔗 Integración con el proyecto PSP

- Fase 4 (persistencia): sustituir lógica de archivo en `ChatFase4_ConHistorial` por `MensajeDAO`.
- Proyecto Final: usar `MensajeDAO` en `ChatCompleto` para guardar/consultar por sala.
- Demostración de inversión de dependencias: un switch para cambiar backend.

---

## ✅ Entregables

- Interfaces y modelos (`Mensaje`, `MensajeDAO`).
- Implementaciones (`MemoryMensajeDAO`, `FileMensajeDAO`, opcional `JdbcMensajeDAO`).
- README y ejercicios resueltos.
- Refactor del proyecto PSP utilizando la interfaz.

---

## 🚀 Siguiente paso

1) Crear la estructura del proyecto DAO.
2) Añadir README (resumen) y ejercicios detallados.
3) Implementar `MensajeDAO` (Memory → File → JDBC, según tiempo).
4) Integrar en Fase 4/Proyecto Final.
