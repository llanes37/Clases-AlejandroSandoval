# 🧪 Ejercicios Fase 4: Persistencia (API REST)

> Mejora el sistema añadiendo robustez, limpieza y utilidades sobre el historial.

---

## Índice

| # | Ejercicio | Dificultad | Concepto | Tiempo |
|---|-----------|------------|----------|--------|
| 1 | Tamaño máximo por mensaje | ⭐ | Validación | 10 min |
| 2 | Rate limiting por usuario | ⭐⭐ | Robustez | 15 min |
| 3 | Limpiar historial (endpoint admin) | ⭐⭐ | Files | 15 min |
| 4 | Exportar historial a JSON array | ⭐⭐⭐ | Serialización | 20 min |
| 5 | Búsqueda por texto | ⭐⭐⭐ | Filtros | 25 min |
| B | BONUS: Rotación de archivos | ⭐⭐⭐⭐ | Operaciones en disco | 40 min |

---

## 1) Tamaño máximo por mensaje ⭐

- Rechaza `msg` con más de 300 caracteres en `/send` → 413 Payload Too Large.
- Devuelve JSON con `ok:false` y `error`.

---

## 2) Rate limiting por usuario ⭐⭐

- Un mismo `user` no puede enviar más de 5 mensajes en 3 segundos.
- Devuelve `429 Too Many Requests` si se excede.
- Pista: añade en `Usuario` una lista circular de timestamps recientes.

---

## 3) Limpiar historial (admin) ⭐⭐  

- Crea `POST /admin/clear` que vacíe `historial.jsonl` y limpie `mensajes` en memoria.
- Protege con una clave simple via query `?key=XYZ`.

---

## 4) Exportar historial a JSON array ⭐⭐⭐

- Endpoint `GET /export?limit=100` que devuelva los últimos N mensajes como un array JSON (no NDJSON).
- Reutiliza la lectura desde archivo.

---

## 5) Búsqueda por texto ⭐⭐⭐

- Añade a `/messages` un parámetro `q` para filtrar mensajes que contengan el texto (case-insensitive).
- Combina con `user`, `sinceMs`, `limit`, `offset`.

---

## BONUS) Rotación de archivos ⭐⭐⭐⭐

- Cuando `historial.jsonl` supere 5MB, renómbralo a `historial_YYYYMMDD_HHMM.jsonl` y empieza uno nuevo.
- Pistas: `Files.size(path)`, `Files.move(old, new)`.

---

## Validación rápida (manual)

```powershell
# Enviar y persistir
javac .\ChatFase4_ConHistorial.java; java ChatFase4_ConHistorial
$body = "user=Ana&msg=Persistencia"; curl -Method POST -Body $body -Uri "http://localhost:8081/send" -ContentType "application/x-www-form-urlencoded"

# Ver historial
curl "http://localhost:8081/history?limit=5"
```

---

¡Con esto, la base de datos de tu chat ya sobrevive a reinicios! 🚀
