# 🧵 FASE 5: Concurrencia Avanzada (TCP Multiusuario con Salas)

> Objetivo: Construir un servidor TCP con múltiples clientes, salas, comandos y gestión de concurrencia profesional.

---

## 🎯 ¿Qué vamos a construir?

Un servidor de chat TCP que permite:
- Conectar múltiples clientes simultáneamente (pool de hilos)
- Asignar nombres de usuario
- Crear y unirse a salas
- Enviar mensajes a la sala actual y privados
- Heartbeats para detectar desconexiones

---

## 🧱 Archivos

```
FASE5_ConcurrenciaAvanzada/
├── README_Fase5.md (este archivo)
├── ChatFase5_Multiusuario.java (servidor TCP con salas)
└── ejercicios_fase5.md (retos avanzados)
```

---

## 🚀 Cómo ejecutar (Windows PowerShell)

```powershell
# Compilar
javac .\ChatFase5_Multiusuario.java

# Ejecutar (puerto 5000 por defecto)
java ChatFase5_Multiusuario

# Ejecutar en puerto 6000
java ChatFase5_Multiusuario 6000

# Conectar (desde otra terminal)
# Telnet (si está disponible) o Netcat (si lo tienes)
# telnet localhost 5000
# o con PowerShell: 
#   Puedes usar 'nc' si lo tienes instalado; si no, usa un cliente TCP ligero.
```

---

## 🕹️ Comandos soportados

- `/ayuda` → lista de comandos
- `/nombre <n>` → establece tu nombre (3-20 chars, único)
- `/salas` → lista salas disponibles
- `/sala <n>` → entra o crea sala `<n>`
- `/usuarios` → usuarios en tu sala
- `/privado <usuario> <mensaje>` → mensaje directo
- `/salir` → desconexión limpia

Mensajes sin `/` se envían a la sala actual.

---

## 🧠 Conceptos clave de concurrencia

- `ExecutorService` con `newCachedThreadPool()` para atender clientes.
- `ScheduledExecutorService` para heartbeats periódicos.
- Estructuras thread-safe: `ConcurrentHashMap`, `CopyOnWriteArraySet`.
- Separación de responsabilidades: parsing de comandos vs difusión de mensajes.

---

## 🧪 Checklist

- [ ] Acepta y atiende 5+ clientes a la vez
- [ ] Names únicos por usuario
- [ ] Broadcast solo a tu sala
- [ ] Mensajes privados funcionan
- [ ] Heartbeat aparece cada 15s
- [ ] Desconexiones limpias (mensaje de salida a la sala)

---

## 🔗 Relación con fases anteriores

- Fase 2: Sockets básicos → aquí escalamos a multicliente real con salas.
- Fase 4: Persistencia → puedes integrar persistencia por sala como extra.

---

¿Listo para retos? Abre `ejercicios_fase5.md` y dale caña. 💪
