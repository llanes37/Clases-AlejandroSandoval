# 🗄️ FASE 4: Persistencia de Mensajes (API REST)

> Objetivo: Extender la Fase 3 añadiendo guardado en disco del historial de mensajes, sin frameworks ni librerías.

---

## 🎯 ¿Qué vamos a construir?

Un servidor HTTP (basado en Fase 3) que:
- Guarda cada mensaje en disco (formato JSONL/NDJSON: un JSON por línea)
- Carga al inicio los últimos 1000 mensajes en memoria
- Expone un endpoint para leer directamente del archivo

---

## 🧱 Estructura de archivos

```
FASE4_Persistencia/
├── README_Fase4.md (este archivo)
├── ChatFase4_ConHistorial.java (API REST + persistencia)
└── ejercicios_fase4.md (ejercicios guiados)
```

---

## 🚀 Cómo ejecutar (Windows PowerShell)

Compilar y ejecutar en puerto 8081 (por defecto de esta fase):

```powershell
# Compilar
javac .\ChatFase4_ConHistorial.java

# Ejecutar (puerto por defecto 8081)
java ChatFase4_ConHistorial

# Ejecutar en puerto 9091
java ChatFase4_ConHistorial 9091
```

---

## 🔌 Endpoints disponibles

- GET `/status` → Estado general
- GET `/login?user=Ana` → Alta/login de usuario
- GET `/users` → Lista de usuarios conectados
- GET `/messages?limit=30&offset=0&user=Ana&sinceMs=...` → Mensajes en memoria (con filtros)
- POST `/send` → Enviar mensaje. Body: `user=Ana&msg=Hola`
- GET `/history?limit=50` → Lee directamente del archivo de historial

Todos responden JSON y aceptan UTF-8.

---

## 🧠 Diseño de la persistencia

- Formato del archivo: `historial.jsonl` (NDJSON: cada línea es un JSON independiente)
- Ejemplo de línea:

```json
{"ts":1730380000000,"time":"2025-10-31 12:00:00","user":"Ana","text":"Hola"}
```

- Ventajas: append rápido, no requiere reescribir un array grande.
- Al iniciar, el servidor carga los últimos 1000 mensajes para no saturar la memoria.

---

## 🐛 Problemas comunes

- Archivo no existe: se crea automáticamente al guardar el primer mensaje.
- Encoding: se usa UTF-8 de forma consistente.
- JSON manual: el parser de lectura es simple; evita caracteres raros o usa escapes safe.

---

## 🧪 Checklist

- [ ] `/status` y `/users` funcionan
- [ ] `/send` guarda mensajes y responde 201
- [ ] Al reiniciar el servidor, los mensajes anteriores se cargan
- [ ] `/history?limit=n` devuelve los últimos n directamente desde el archivo

---

## 🔗 Relación con fases anteriores

- Fase 3 → Añadimos persistencia real a disco
- Siguiente Fase 5 → Concurrencia avanzada y salas multiusuario (sobre TCP)

---

¡Sigue con los ejercicios en `ejercicios_fase4.md` para consolidar lo aprendido! ✍️
