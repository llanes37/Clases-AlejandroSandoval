# 🧪 Ejercicios Fase 3: API REST (HttpServer)

> Objetivo: Consolidar fundamentos de HTTP/REST construyendo sobre el servidor del archivo `ChatFase3_ApiRest.java`.

---

## 📋 Índice

| # | Ejercicio | Dificultad | Concepto | Tiempo |
|---|-----------|------------|----------|--------|
| 1 | Cambiar puerto por parámetro | ⭐ | Args main | 5 min |
| 2 | Validación de entrada | ⭐⭐ | Robustez | 10 min |
| 3 | Límite y paginación en mensajes | ⭐⭐ | Paginación | 15 min |
| 4 | Filtro por usuario | ⭐⭐⭐ | Query params | 15 min |
| 5 | CORS mejorado | ⭐⭐⭐ | Seguridad básica | 15 min |
| 6 | Protocolo simple (comandos) | ⭐⭐⭐⭐ | Diseño API | 25 min |
| B | BONUS: Persistencia a fichero | ⭐⭐⭐⭐⭐ | IO/NIO | 35 min |

---

## 1) Cambiar puerto por parámetro ⭐

- Permite ejecutar `java ChatFase3_ApiRest 9090` y escucha en 9090.
- Si no se pasa nada, quedará 8080 (ya implementado). Comprueba que funciona.

✅ Validación: `curl http://localhost:9090/status` → `ok: true`.

---

## 2) Validación de entrada ⭐⭐

Mejora `/send` para devolver mensajes de error detallados:
- `400` si falta `user` o `msg`
- `413` si `msg` supera 300 caracteres
- `429` si un mismo usuario envía más de 5 mensajes en 3 segundos (rate limit simple)

Pista: añade en `Usuario` una lista/cola circular de timestamps recientes.

✅ Validación: testing con 10 POST en bucle; los últimos deben fallar con `429`.

---

## 3) Límite y paginación en mensajes ⭐⭐  

Añade soporte a `/messages` para:
- `limit` (ya existe)
- `offset` para saltar los `n` primeros (paginación)

Ejemplo: `/messages?limit=10&offset=10`.

✅ Validación: crea 25 mensajes y recupera 3 páginas de 10/10/5.

---

## 4) Filtro por usuario ⭐⭐⭐

Permite `/messages?user=Ana` para devolver solo mensajes de ese usuario (combinable con `sinceMs`, `limit`, `offset`).

✅ Validación: envía mensajes de Ana y Luis; filtra solo Ana.

---

## 5) CORS mejorado ⭐⭐⭐

Actualmente se permite `*`. Mejora para aceptar solo orígenes permitidos:
- Añade una lista `ALLOWED_ORIGINS = ["http://localhost:3000", "http://127.0.0.1:5500"]`
- Si `Origin` no está en la lista, responde `403` en `POST /send` y `200` en `GET` pero sin credenciales

✅ Validación: simula `curl -H "Origin: http://malicioso.com"` y comprueba respuesta.

---

## 6) Protocolo simple (comandos) ⭐⭐⭐⭐

Extiende `/send` para aceptar comandos en `msg`:
- `/me acción` → "* Ana acción" (mensaje formateado especial)
- `/clear` → borra mensajes del usuario (solo propios)
- `/whoami` → el servidor responde con tus datos

Diseña las respuestas y códigos HTTP adecuados.

✅ Validación: prueba los 3 comandos y comprueba efectos.

---

## BONUS) Persistencia a fichero ⭐⭐⭐⭐⭐

Guarda mensajes en `historial_rest.txt` y cárgalos al iniciar:
- Al arrancar, lee los últimos 1000 mensajes si existe el archivo
- Al enviar, añade línea con formato: `[yyyy-MM-dd HH:mm:ss] user: text\n`
- Endpoint nuevo `/history?limit=50`

Pistas: `Files.write(..., StandardOpenOption.CREATE, StandardOpenOption.APPEND)`.

✅ Validación: reinicia el servidor y comprueba que persiste el historial.

---

## 🧠 Sugerencias de evaluación

- Código limpio, comentarios claros
- Respuestas HTTP correctas (200, 201, 400, 403, 405, 413, 429)
- Manejo de errores consistente
- No bloquear el hilo principal con operaciones lentas

---

## 🧪 Batería de pruebas rápida (manual)

```powershell
# 1) Alta de 2 usuarios
curl "http://localhost:8080/login?user=Ana"
curl "http://localhost:8080/login?user=Luis"

# 2) Envío de mensajes
$body = "user=Ana&msg=Hola"; curl -Method POST -Body $body -Uri "http://localhost:8080/send" -ContentType "application/x-www-form-urlencoded"
$body = "user=Luis&msg=Buenas"; curl -Method POST -Body $body -Uri "http://localhost:8080/send" -ContentType "application/x-www-form-urlencoded"

# 3) Consulta
curl "http://localhost:8080/messages?limit=10"
```

---

¡Cuando superes esta fase, ya tendrás base sólida para crear un cliente web (JS) o integrar un front con fetch! 🚀
