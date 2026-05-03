# 🎮 MAPA VISUAL DEL PROYECTO EVOLUTIVO PSP

> **De cero a héroe en programación concurrente y servicios de red**

---

## 📊 Visión General

```
     FASE 1          FASE 2          FASE 3          FASE 4          FASE 5
   ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐
   │  HILOS  │───▶│ SOCKETS │───▶│API REST │───▶│ARCHIVOS │───▶│EXECUTOR │
   │ BÁSICOS │    │   TCP   │    │  HTTP   │    │  JSON   │    │ SERVICE │
   └─────────┘    └─────────┘    └─────────┘    └─────────┘    └─────────┘
       ⭐             ⭐⭐            ⭐⭐            ⭐⭐⭐           ⭐⭐⭐
   2-3 horas      3-4 horas      4-5 horas      3-4 horas      5-6 horas
```

---

## 🎯 FASE 1: Chat en Consola con Hilos

### Concepto
Múltiples usuarios simulados escribiendo mensajes en la misma consola

### Lo que aprendes
- ✅ Crear hilos con `Thread` y `Runnable`
- ✅ Usar `start()`, `run()`, `sleep()`, `join()`
- ✅ Concurrencia básica

### Código clave
```java
class Usuario extends Thread {
    public void run() {
        for (String msg : mensajes) {
            System.out.println("[" + nombre + "] " + msg);
            Thread.sleep(1000);
        }
    }
}

Usuario ana = new Usuario("Ana", mensajes);
ana.start();  // ← Lanza en paralelo
ana.join();   // ← Espera a que termine
```

### Salida esperada
```
[Ana] Hola todos
[Luis] Hola Ana
[María] Buenos días
[Ana] ¿Cómo están?
```

---

## 🎯 FASE 2: Cliente-Servidor con Sockets

### Concepto
Comunicación real entre dos programas mediante red TCP

### Lo que aprendes
- ✅ Crear servidor con `ServerSocket`
- ✅ Conectar cliente con `Socket`
- ✅ Enviar/recibir con `BufferedReader` y `PrintWriter`
- ✅ Atender múltiples clientes con hilos

### Código clave
```java
// SERVIDOR
ServerSocket server = new ServerSocket(5000);
Socket cliente = server.accept(); // Espera conexión
BufferedReader in = new BufferedReader(
    new InputStreamReader(cliente.getInputStream())
);
String msg = in.readLine();

// CLIENTE
Socket socket = new Socket("localhost", 5000);
PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
out.println("Hola servidor");
```

### Arquitectura
```
┌──────────┐         ┌──────────┐
│ Cliente  │ ──────▶ │ Servidor │
│ Puerto X │ ◀────── │ Puerto   │
└──────────┘         │  5000    │
                     └──────────┘
```

---

## 🎯 FASE 3: API REST sin Spring

### Concepto
Convertir el servidor en una API HTTP accesible con GET/POST

### Lo que aprendes
- ✅ Crear servidor HTTP con `HttpServer`
- ✅ Implementar endpoints REST
- ✅ Manejar JSON manualmente
- ✅ Probar con Thunder Client

### Código clave
```java
HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
server.createContext("/mensajes", exchange -> {
    String method = exchange.getRequestMethod();
    if (method.equals("GET")) {
        // Listar mensajes
    } else if (method.equals("POST")) {
        // Crear mensaje
    }
});
server.start();
```

### Endpoints
```
GET  /mensajes          → Lista todos los mensajes
POST /mensajes          → Crea un nuevo mensaje
GET  /mensajes/{id}     → Obtiene mensaje por ID
DELETE /mensajes/{id}   → Elimina mensaje
```

### Prueba con Thunder Client
```json
POST http://localhost:8080/mensajes
Body: {
  "usuario": "Ana",
  "texto": "Hola desde API"
}
```

---

## 🎯 FASE 4: Persistencia en JSON

### Concepto
Guardar mensajes en archivo para que no se pierdan al cerrar

### Lo que aprendes
- ✅ Leer/escribir archivos con `Files`
- ✅ Serializar objetos a JSON
- ✅ Carga inicial de datos
- ✅ Guardado automático

### Código clave
```java
// GUARDAR
String json = generarJSON(mensajes);
Files.writeString(Path.of("mensajes.json"), json, UTF_8);

// CARGAR
String contenido = Files.readString(Path.of("mensajes.json"));
List<Mensaje> mensajes = parsearJSON(contenido);
```

### Archivo mensajes.json
```json
[
  {
    "id": 1,
    "usuario": "Ana",
    "texto": "Hola",
    "timestamp": "2025-10-23T14:30:00"
  },
  {
    "id": 2,
    "usuario": "Luis",
    "texto": "Hola Ana",
    "timestamp": "2025-10-23T14:30:15"
  }
]
```

---

## 🎯 FASE 5: Concurrencia Avanzada

### Concepto
Chat multiusuario con salas, pools de hilos y sincronización avanzada

### Lo que aprendes
- ✅ Usar `ExecutorService` y pools
- ✅ Gestionar tareas con `Callable` y `Future`
- ✅ Programar tareas con `ScheduledExecutorService`
- ✅ Colecciones concurrentes (`ConcurrentHashMap`)
- ✅ Broadcast a múltiples clientes

### Código clave
```java
// Pool de hilos
ExecutorService pool = Executors.newFixedThreadPool(10);

// Por cada cliente
pool.submit(() -> atenderCliente(socket));

// Tarea programada (limpiar cada hora)
ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
scheduler.scheduleAtFixedRate(() -> {
    limpiarMensajesViejos();
}, 0, 1, TimeUnit.HOURS);

// Salas de chat
ConcurrentHashMap<String, List<Socket>> salas = new ConcurrentHashMap<>();
```

### Arquitectura Final
```
                    ┌─────────────────┐
                    │    SERVIDOR     │
                    │  ExecutorService│
                    │   Pool: 10      │
                    └────────┬────────┘
                             │
        ┌────────────────────┼────────────────────┐
        │                    │                    │
   ┌────▼────┐         ┌────▼────┐         ┌────▼────┐
   │Cliente 1│         │Cliente 2│         │Cliente 3│
   │Sala: A  │         │Sala: A  │         │Sala: B  │
   └─────────┘         └─────────┘         └─────────┘
   
   Broadcast en Sala A → Cliente 1 y 2 reciben
```

---

## 🏆 PROYECTO FINAL: Sistema Completo

### Características
- ✅ Múltiples usuarios simultáneos
- ✅ Salas de chat con nombres
- ✅ Historial persistente por sala
- ✅ API REST completa (GET/POST/DELETE)
- ✅ Sistema de notificaciones
- ✅ Comandos especiales:
  - `/help` - Muestra ayuda
  - `/users` - Lista usuarios conectados
  - `/join <sala>` - Cambiar de sala
  - `/rooms` - Listar salas
  - `/exit` - Desconectar

### Arquitectura Completa
```
┌─────────────────────────────────────────────────────┐
│                   SISTEMA CHAT                      │
├─────────────────────────────────────────────────────┤
│                                                     │
│  ┌──────────────┐         ┌──────────────┐        │
│  │ API REST     │         │ TCP Server   │        │
│  │ Puerto 8080  │         │ Puerto 5000  │        │
│  └──────┬───────┘         └──────┬───────┘        │
│         │                        │                 │
│  ┌──────▼────────────────────────▼───────┐        │
│  │      ExecutorService (Pool)           │        │
│  └──────────────┬────────────────────────┘        │
│                 │                                  │
│  ┌──────────────▼────────────────────────┐        │
│  │  Gestor de Salas (ConcurrentHashMap)  │        │
│  └──────────────┬────────────────────────┘        │
│                 │                                  │
│  ┌──────────────▼────────────────────────┐        │
│  │  Persistencia (mensajes.json)         │        │
│  └───────────────────────────────────────┘        │
│                                                     │
└─────────────────────────────────────────────────────┘
         ▲              ▲              ▲
         │              │              │
    Cliente 1      Cliente 2      Cliente 3
   (Thunder)      (Terminal)      (Java)
```

---

## 📈 Progresión de Complejidad

| Fase | Líneas | Conceptos | Archivos | Dificultad |
|------|--------|-----------|----------|------------|
| 1 | ~100 | Thread, Runnable | 1 | ⭐ |
| 2 | ~200 | Socket, ServerSocket | 2-3 | ⭐⭐ |
| 3 | ~300 | HttpServer, JSON | 1 | ⭐⭐ |
| 4 | ~400 | Files, persistencia | 1-2 | ⭐⭐⭐ |
| 5 | ~600 | Executor, pools | 2-3 | ⭐⭐⭐ |
| Final | ~800 | Todo integrado | 4-5 | 🏆 |

---

## 🎓 Habilidades Adquiridas

Al completar todas las fases dominarás:

### Nivel Básico ⭐
- [x] Crear y gestionar hilos
- [x] Usar Thread, Runnable, start(), join()
- [x] Sincronización básica con sleep()

### Nivel Intermedio ⭐⭐
- [x] Comunicación TCP con sockets
- [x] Crear servidores multicliente
- [x] Leer/escribir streams
- [x] Crear API REST sin frameworks
- [x] Manejar JSON manualmente

### Nivel Avanzado ⭐⭐⭐
- [x] Persistencia en archivos
- [x] ExecutorService y pools de hilos
- [x] Callable y Future
- [x] Tareas programadas
- [x] Colecciones concurrentes
- [x] Sincronización avanzada

### Nivel Experto 🏆
- [x] Arquitectura completa de sistemas
- [x] Integración de múltiples tecnologías
- [x] Manejo robusto de errores
- [x] Escalabilidad y rendimiento
- [x] Testing y depuración

---

## 🗓️ Planificación Sugerida

### Semana 1: Fundamentos
- Día 1-2: Fase 1 completa + ejercicios
- Día 3-4: Fase 2 completa + ejercicios
- Día 5: Repaso y práctica

### Semana 2: APIs y Persistencia
- Día 1-2: Fase 3 completa + ejercicios
- Día 3-4: Fase 4 completa + ejercicios
- Día 5: Repaso y práctica

### Semana 3: Concurrencia Avanzada
- Día 1-3: Fase 5 completa + ejercicios
- Día 4-5: Repaso general

### Semana 4: Proyecto Final
- Día 1-3: Implementación proyecto final
- Día 4: Testing y documentación
- Día 5: Presentación y evaluación

---

## 📚 Recursos de Apoyo

### Documentación oficial
- [Thread - Oracle](https://docs.oracle.com/javase/8/docs/api/java/lang/Thread.html)
- [Socket - Oracle](https://docs.oracle.com/javase/8/docs/api/java/net/Socket.html)
- [HttpServer - Oracle](https://docs.oracle.com/javase/8/docs/jre/api/net/httpserver/spec/com/sun/net/httpserver/HttpServer.html)
- [ExecutorService - Oracle](https://docs.oracle.com/javase/8/docs/api/java/util/concurrent/ExecutorService.html)

### Herramientas
- **VS Code**: Editor recomendado
- **Thunder Client**: Para probar APIs REST
- **Git**: Control de versiones
- **Telnet/Netcat**: Para probar sockets

---

## 🎯 Cómo Usar Este Material

1. **Empieza por la guía principal:** `00_PROYECTO_EVOLUTIVO_GUIA.md`
2. **Sigue el orden de fases:** No saltes ninguna
3. **Lee el README de cada fase:** Antes de ver el código
4. **Ejecuta el código base:** Entiende cómo funciona
5. **Completa los ejercicios:** Práctica es esencial
6. **Verifica tu progreso:** Usa los checklists
7. **Pasa a la siguiente fase:** Solo cuando domines la actual

---

## ✅ Checklist General de Proyecto

### Fase 1 ✓
- [ ] Chat en consola funcional
- [ ] 3+ usuarios simulados
- [ ] Ejercicios básicos completados

### Fase 2 ✓
- [ ] Servidor TCP funcional
- [ ] Cliente se conecta correctamente
- [ ] Multicliente implementado

### Fase 3 ✓
- [ ] API REST funcional
- [ ] GET y POST funcionan
- [ ] Thunder Client probado

### Fase 4 ✓
- [ ] Persistencia en JSON
- [ ] Datos se cargan al iniciar
- [ ] Datos se guardan automáticamente

### Fase 5 ✓
- [ ] ExecutorService implementado
- [ ] Salas de chat funcionando
- [ ] Broadcast operativo

### Proyecto Final ✓
- [ ] Todas las características integradas
- [ ] Código limpio y documentado
- [ ] Testing completado
- [ ] Documentación de usuario

---

## 🏅 Certificación de Logro

Al completar todo el proyecto evolutivo habrás demostrado:

✅ Dominio de programación concurrente  
✅ Conocimiento de redes y protocolos  
✅ Capacidad de crear APIs REST  
✅ Manejo de persistencia de datos  
✅ Arquitectura de sistemas distribuidos  

**¡Estás listo para proyectos profesionales!** 🎓

---

*Creado por: Joaquín | Versión: 1.0 | Fecha: Octubre 2025*
