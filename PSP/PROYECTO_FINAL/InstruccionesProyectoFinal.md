# 🏁 PROYECTO FINAL: Sistema de Chat Completo

> Integración de todo lo aprendido: TCP multiusuario con salas + API REST + persistencia por sala.

---

## 🎯 Objetivos

- Múltiples usuarios simultáneos por TCP con nombres únicos
- Salas de chat con entrada/salida y mensajes privados
- Persistencia por sala a archivos NDJSON
- API REST de consulta (estado, salas, últimos mensajes por sala)

---

## 📂 Archivos

```
PROYECTO_FINAL/
├── ChatCompleto.java (servidor TCP + API REST)
├── InstruccionesProyectoFinal.md (este archivo)
└── RubricaEvaluacion.md (criterios de evaluación)
```

---

## 🚀 Ejecutar (Windows PowerShell)

```powershell
# Compilar
javac .\ChatCompleto.java

# Ejecutar: TCP 5001 + HTTP 8082 (por defecto)
java ChatCompleto

# Ejecutar en otros puertos
java ChatCompleto 6001 9092
```

Conectar clientes (telnet/netcat) al puerto TCP. Consultar la API en http://localhost:8082.

---

## 🌐 Endpoints REST

- GET `/status` → { ok, tcpClients, rooms }
- GET `/rooms` → lista de salas con n clientes
- GET `/room/messages?room=General&limit=50` → últimos N mensajes de una sala

---

## 🕹️ Comandos TCP

- `/ayuda` → ayuda
- `/nombre <n>` → fija tu nombre
- `/salas` → lista salas
- `/sala <n>` → entra/crea sala
- `/usuarios` → lista usuarios de tu sala
- `/privado <u> <m>` → privado a usuario
- `/historial <n>` → últimos n mensajes de la sala
- `/salir` → desconectar

Mensajes sin `/` van a la sala actual.

---

## 💾 Persistencia por sala

- Carpeta `salas/` con un archivo `NOMBRE.jsonl` por sala
- Una línea JSON por mensaje: `{ "ts": 123, "time": "yyyy-MM-dd HH:mm:ss", "user": "Ana", "text": "Hola" }`

---

## 🧪 Pruebas sugeridas

1. Conecta 3 clientes y cambia sus nombres
2. Crea 2 salas y reparte usuarios
3. Envía mensajes entre salas y privados
4. Consulta `/rooms` y `/room/messages` en la API
5. Reinicia el servidor y revisa que los archivos persisten en `salas/`

---

## 🧩 Extensiones opcionales

- Autenticación básica por token en la API
- Rate limiting en TCP y REST
- Historial inicial al entrar a una sala
- Moderación por sala (roles)

---

¡Éxitos! Este es el punto de llegada del proyecto evolutivo. 🚀
