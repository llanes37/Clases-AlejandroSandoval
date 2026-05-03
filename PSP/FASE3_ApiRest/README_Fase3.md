# 🌐 FASE 3: API REST del Chat (sin frameworks)

> Objetivo: Exponer un chat sencillo vía HTTP usando solo el JDK (HttpServer), manteniendo el nivel 2º DAM/DAW y el estilo de las fases anteriores.

---

## 🎯 ¿Qué vamos a construir?

Un servidor HTTP que expone un pequeño API REST para:
- Registrar usuarios (`/login`)
- Enviar mensajes (`/send`)
- Listar usuarios (`/users`)
- Consultar mensajes (`/messages`)
- Ver estado del servidor (`/status`)

Todo en memoria, sin bases de datos ni librerías externas.

---

## 🧩 Endpoints disponibles

- GET `/status` → Estado general
- GET `/login?user=Ana` → Alta/login de usuario
- GET `/users` → Lista de usuarios conectados
- GET `/messages?limit=20&sinceMs=...` → Últimos mensajes
- POST `/send` → Enviar mensaje (body: `user=Ana&msg=Hola`)

Respuestas en JSON (sin dependencias externas).

---

## 🧱 Estructura de archivos

```
FASE3_ApiRest/
├── README_Fase3.md (este archivo)
├── ChatFase3_ApiRest.java (servidor HTTP con endpoints REST)
└── ejercicios_fase3.md (ejercicios guiados)
```

---

## 🚀 Cómo ejecutar (Windows PowerShell)

Compilar y ejecutar el servidor en el puerto 8080 (por defecto):

```powershell
# Compilar
javac .\ChatFase3_ApiRest.java

# Ejecutar (puerto por defecto 8080)
java ChatFase3_ApiRest

# Ejecutar en puerto 9090
java ChatFase3_ApiRest 9090
```

Probar rápidamente desde PowerShell (o CMD):

```powershell
# Estado
curl http://localhost:8080/status

# Login de usuario
curl "http://localhost:8080/login?user=Ana"

# Enviar mensaje (POST x-www-form-urlencoded)
$body = "user=Ana&msg=Hola%20desde%20REST"; curl -Method POST -Body $body -Uri "http://localhost:8080/send" -ContentType "application/x-www-form-urlencoded"

# Ver usuarios
curl http://localhost:8080/users

# Ver últimos 20 mensajes
curl "http://localhost:8080/messages?limit=20"
```

---

## 🧠 Conceptos que aprenderás

- Crear un servidor HTTP con `com.sun.net.httpserver.HttpServer`
- Diseñar endpoints REST sencillos
- Procesar query params y formularios `x-www-form-urlencoded`
- Enviar respuestas JSON sin librerías externas
- Sincronización y estructuras thread-safe: `ConcurrentHashMap`, `CopyOnWriteArrayList`

---

## 📋 Formatos de respuesta (JSON)

Ejemplo `/status`:
```json
{
  "ok": true,
  "uptimeMs": 12345,
  "users": 2,
  "messages": 5
}
```

Ejemplo `/messages`:
```json
{
  "ok": true,
  "messages": [
    { "ts": 1730380000000, "time": "2025-10-31 12:00:00", "user": "Ana", "text": "Hola" },
    { "ts": 1730380005000, "time": "2025-10-31 12:00:05", "user": "Luis", "text": "¡Buenas!" }
  ]
}
```

---

## 🔍 Arquitectura simple

```
Navegador / curl / scripts
          │
          ▼
   HttpServer (JDK)
  ├─ /status
  ├─ /login
  ├─ /users
  ├─ /messages
  └─ /send
          │
          ▼
       Memoria (listas y mapas thread-safe)
```

---

## 🧪 Checklist antes de pasar de fase

- [ ] Compilas y ejecutas el servidor sin errores
- [ ] `/status` devuelve ok
- [ ] Puedes hacer `/login` de 2 usuarios
- [ ] Puedes enviar y consultar mensajes
- [ ] Controlas `limit` y `sinceMs` en `/messages`
- [ ] Entiendes el código y los handlers

---

## 🐛 Problemas comunes

- "Address already in use": cambia el puerto al ejecutar (`java ChatFase3_ApiRest 9090`).
- Mensajes no aparecen: recuerda enviar con `POST /send` y lee con `/messages`.
- Caracteres raros: el servidor usa UTF-8; escapa parámetros o usa `%20` para espacios.

---

## 🔗 Relación con Fases anteriores

- Fase 1: Hilos simulados → Concurrencia de peticiones HTTP
- Fase 2: Sockets TCP → Nivel superior (HTTP) con endpoints
- Fase 3: REST → Base para futuros clientes web/móviles

---

## 🚦 Siguientes pasos (propuestas de Fase 4)

- Añadir JSON real con parsing básico o librería ligera (Gson) si se permite
- Autenticación simple con tokens en memoria
- CORS más estricto y rate limiting sencillo
- Tests automáticos con JUnit y un test runner mínimo

---

¿Listo para practicar? Revisa `ejercicios_fase3.md` ✍️
