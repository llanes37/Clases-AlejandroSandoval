# 🧪 Ejercicios — DAO (2º DAM)

> Practica el patrón DAO y su integración con el proyecto PSP.

---

## 1) Diseña la interfaz MensajeDAO ⭐

- Crea `MensajeDAO` con métodos:
  - `void guardar(String sala, Mensaje m)`
  - `List<Mensaje> ultimos(String sala, int limit)`
- Define `Mensaje` con `ts`, `time`, `user`, `text` y `toJson()`/`fromJson()` simples.

Validación: compila, firma clara, sin implementación.

---

## 2) MemoryMensajeDAO ⭐⭐

- Implementa `MemoryMensajeDAO` con `ConcurrentMap<String, Deque<Mensaje>>`.
- Mantén un límite por sala (ej. 1000), expulsando los más antiguos.

Validación: pruebas unitarias que guardan 5 y piden `ultimos(3)`.

---

## 3) FileMensajeDAO (NDJSON) ⭐⭐⭐

- Implementa `FileMensajeDAO` que hace `append` de `toJson()` por línea en `baseDir/<sala>.jsonl`.
- Lectura de los últimos N mensajes leyendo el archivo completo (suficiente para 2º DAM).
- Usa un `ReentrantLock` por sala para evitar corrupción concurrente.

Validación: integración: guarda 10, reinicia proceso, `ultimos(5)` devuelve los correctos.

---

## 4) Integración en PSP (Fase 4) ⭐⭐⭐

- Modifica `ChatFase4_ConHistorial` para usar `MensajeDAO`.
- Cambia entre `MemoryMensajeDAO` y `FileMensajeDAO` con una variable/flag.

Validación: endpoints funcionan igual, pero ahora mediante el DAO.

---

## 5) JDBC/H2 (opcional) ⭐⭐⭐⭐

- Crea `JdbcMensajeDAO` con H2 (tabla `mensajes(id AUTO, ts BIGINT, time VARCHAR, user VARCHAR, text VARCHAR, sala VARCHAR)`).
- Usa `PreparedStatement` (sin concatenaciones), `commit/rollback` para batch simple.

Validación: prueba de inserción/consulta y conmutación desde FileDAO sin tocar la lógica.

---

## 6) Pruebas unitarias JUnit ⭐⭐

- Escribe tests con MemoryDAO que validen los casos básicos y límites.
- Si puedes, añade tests de integración para FileDAO con un directorio temporal.

---

## 7) Mejora de diseño (bonus) ⭐⭐⭐

- Añade `SalaDAO` para metadata (creación/listado) y relaciona con `MensajeDAO`.
- Añade búsqueda por texto y por rango temporal.

---

## Consejos

- Mantén JSON simple y controlado (escapes de `"` y `\`).
- En FileDAO, usa UTF‑8 y `StandardOpenOption.CREATE, APPEND`.
- Controla errores con mensajes claros; no tragues excepciones.
- Comenta decisiones de diseño: trade‑offs entre sencillez y eficiencia.
