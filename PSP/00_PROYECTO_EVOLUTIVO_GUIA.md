# 🎮 PROYECTO EVOLUTIVO PSP - SISTEMA DE CHAT COMPLETO

> **Del hilo básico al sistema de chat profesional multiusuario con persistencia**

---

## 🎯 Visión General del Proyecto

A lo largo de este curso, construirás **UN ÚNICO PROYECTO** que evolucionará en cada unidad temática. Empezarás con conceptos básicos y terminarás con un sistema de chat completo y funcional similar a aplicaciones reales.

### 📊 Evolución del Proyecto

```
UT1: Thread Básico → Mensajes en consola con hilos
                ↓
UT2: Sockets TCP → Comunicación cliente-servidor simple
                ↓
UT3: API REST   → Sistema de mensajes con API HTTP
                ↓
UT4: Persistencia → Guardar historial de chats en JSON
                ↓
UT5: Concurrencia → Chat multiusuario con salas y concurrencia avanzada
                ↓
FINAL: Sistema Completo → Chat profesional con todas las características
```

---

## 📁 Estructura de Archivos

```
PSP/
├── 00_PROYECTO_EVOLUTIVO_GUIA.md (este archivo)
├── FASE1_HilosBasicos/
│   ├── ChatFase1_ConsolaSimple.java
│   ├── README_Fase1.md
│   └── ejercicios_fase1.md
├── FASE2_Sockets/
│   ├── ChatFase2_ClienteServidor.java
│   ├── README_Fase2.md
│   └── ejercicios_fase2.md
├── FASE3_ApiRest/
│   ├── ChatFase3_ApiRest.java
│   ├── README_Fase3.md
│   └── ejercicios_fase3.md
├── FASE4_Persistencia/
│   ├── ChatFase4_ConHistorial.java
│   ├── README_Fase4.md
│   └── ejercicios_fase4.md
├── FASE5_ConcurrenciaAvanzada/
│   ├── ChatFase5_Multiusuario.java
│   ├── README_Fase5.md
│   └── ejercicios_fase5.md
└── PROYECTO_FINAL/
    ├── ChatCompleto.java
    ├── InstruccionesProyectoFinal.md
    └── RubricaEvaluacion.md
```

---

## 🎓 Fases del Proyecto

### **FASE 1: Fundamentos con Hilos** ⭐
**Objetivo:** Crear mensajes simulados en consola usando hilos

**Aprenderás:**
- ✅ Crear y lanzar hilos con `Thread` y `Runnable`
- ✅ Sincronización básica con `sleep()`
- ✅ Simulación de múltiples usuarios escribiendo

**Resultado:** Un programa que simula 3 usuarios enviando mensajes en la consola

**Tiempo estimado:** 2-3 horas

---

### **FASE 2: Comunicación con Sockets** ⭐⭐
**Objetivo:** Conectar cliente y servidor mediante TCP

**Aprenderás:**
- ✅ Crear servidor con `ServerSocket`
- ✅ Conectar cliente con `Socket`
- ✅ Enviar y recibir mensajes de texto
- ✅ Manejo de streams (`BufferedReader`, `PrintWriter`)

**Resultado:** Un chat donde un cliente puede enviar mensajes a un servidor

**Tiempo estimado:** 3-4 horas

---

### **FASE 3: API REST para Mensajes** ⭐⭐
**Objetivo:** Convertir el chat en una API REST accesible vía HTTP

**Aprenderás:**
- ✅ Crear servidor HTTP con `HttpServer`
- ✅ Implementar endpoints REST (GET, POST)
- ✅ Manejar JSON manualmente
- ✅ Probar con Thunder Client

**Resultado:** API REST para enviar y leer mensajes sin persistencia

**Tiempo estimado:** 4-5 horas

---

### **FASE 4: Persistencia de Mensajes** ⭐⭐⭐
**Objetivo:** Guardar historial de chat en archivo JSON

**Aprenderás:**
- ✅ Leer y escribir archivos con `Files`
- ✅ Serialización manual de objetos a JSON
- ✅ Carga inicial de datos
- ✅ Guardado automático tras cada mensaje

**Resultado:** Chat con historial persistente entre ejecuciones

**Tiempo estimado:** 3-4 horas

---

### **FASE 5: Concurrencia Avanzada** ⭐⭐⭐
**Objetivo:** Chat multiusuario con salas y gestión avanzada de hilos

**Aprenderás:**
- ✅ Usar `ExecutorService` y pools de hilos
- ✅ Implementar salas de chat
- ✅ Broadcast de mensajes a múltiples clientes
- ✅ Sincronización con `ConcurrentHashMap`
- ✅ Tareas programadas con `ScheduledExecutorService`

**Resultado:** Sistema de chat completo con múltiples salas y usuarios

**Tiempo estimado:** 5-6 horas

---

### **PROYECTO FINAL: Sistema Completo** 🏆
**Objetivo:** Integrar todas las fases en un sistema profesional

**Características finales:**
- ✅ Múltiples usuarios simultáneos
- ✅ Salas de chat con nombres
- ✅ Historial persistente por sala
- ✅ API REST completa
- ✅ Sistema de notificaciones
- ✅ Estadísticas de uso
- ✅ Comandos especiales (/help, /users, /exit)

**Resultado:** Un sistema de chat profesional y funcional

**Tiempo estimado:** 8-10 horas (incluyendo testing y documentación)

---

## 📈 Progresión de Dificultad

| Fase | Conceptos Nuevos | Líneas de Código | Dificultad |
|------|------------------|------------------|------------|
| Fase 1 | Thread, Runnable | ~80 | ⭐ Básico |
| Fase 2 | Socket, ServerSocket | ~150 | ⭐⭐ Intermedio |
| Fase 3 | HttpServer, JSON | ~250 | ⭐⭐ Intermedio |
| Fase 4 | Files, persistencia | ~320 | ⭐⭐⭐ Avanzado |
| Fase 5 | ExecutorService, pools | ~450 | ⭐⭐⭐ Avanzado |
| Final | Integración completa | ~600 | 🏆 Experto |

---

## 🎯 Metodología de Trabajo

### Para cada fase:

1. **Lee el README** de la fase
2. **Estudia el código comentado** línea por línea
3. **Ejecuta el ejemplo** y prueba su funcionamiento
4. **Modifica paso a paso** según los ejercicios guiados
5. **Completa los ejercicios** propuestos
6. **Pasa a la siguiente fase** cuando domines la actual

### Consejos:

- ⚠️ **No saltes fases**: cada una se construye sobre la anterior
- 📝 **Comenta tu código**: te ayudará a entenderlo después
- 🧪 **Prueba constantemente**: ejecuta después de cada cambio
- 🤝 **Pide ayuda**: si te atascas, revisa los comentarios del código
- 🎓 **Compara versiones**: observa cómo evoluciona el proyecto

---

## 🏅 Criterios de Éxito por Fase

### Fase 1 ✅
- [ ] El programa compila sin errores
- [ ] Se muestran mensajes de 3 usuarios simulados
- [ ] Los mensajes aparecen con 1-2 segundos de diferencia
- [ ] Puedes modificar los nombres de usuario fácilmente

### Fase 2 ✅
- [ ] El servidor arranca en el puerto 5000
- [ ] El cliente se conecta correctamente
- [ ] Los mensajes se envían y reciben
- [ ] El servidor responde a cada mensaje

### Fase 3 ✅
- [ ] El servidor HTTP arranca en puerto 8080
- [ ] Puedes hacer POST con Thunder Client
- [ ] Puedes hacer GET para listar mensajes
- [ ] El JSON se formatea correctamente

### Fase 4 ✅
- [ ] Los mensajes se guardan en `mensajes.json`
- [ ] Al reiniciar, los mensajes siguen ahí
- [ ] Se pueden agregar nuevos mensajes
- [ ] El archivo se actualiza automáticamente

### Fase 5 ✅
- [ ] Múltiples clientes se conectan simultáneamente
- [ ] Los mensajes llegan a todos los usuarios
- [ ] Las salas funcionan correctamente
- [ ] No hay errores de concurrencia

### Proyecto Final ✅
- [ ] Todas las características funcionan
- [ ] El código está limpio y comentado
- [ ] Incluye manejo de errores
- [ ] Tiene documentación de uso

---

## 📚 Recursos de Apoyo

### Documentación Java:
- [Thread (Oracle Docs)](https://docs.oracle.com/javase/8/docs/api/java/lang/Thread.html)
- [Socket (Oracle Docs)](https://docs.oracle.com/javase/8/docs/api/java/net/Socket.html)
- [HttpServer (Oracle Docs)](https://docs.oracle.com/javase/8/docs/jre/api/net/httpserver/spec/com/sun/net/httpserver/HttpServer.html)
- [ExecutorService (Oracle Docs)](https://docs.oracle.com/javase/8/docs/api/java/util/concurrent/ExecutorService.html)

### Herramientas:
- **Thunder Client**: Para probar la API REST (Fase 3+)
- **Telnet/Netcat**: Para probar sockets TCP (Fase 2)
- **VS Code**: Editor recomendado con extensiones Java

---

## 🎓 Evaluación Final

El proyecto final se evaluará según:

1. **Funcionalidad (40%)**: ¿Funciona todo correctamente?
2. **Código limpio (20%)**: ¿Está bien estructurado y comentado?
3. **Manejo de errores (15%)**: ¿Controla excepciones?
4. **Concurrencia (15%)**: ¿Gestiona bien los hilos?
5. **Documentación (10%)**: ¿Incluye instrucciones de uso?

---

## 🚀 ¡Comienza tu Viaje!

Empieza por la **Fase 1** en la carpeta `FASE1_HilosBasicos/` y sigue las instrucciones del `README_Fase1.md`.

**¡Buena suerte y a programar!** 💪

---

*Creado por: Joaquín*
*Fecha: Octubre 2025*
*Versión: 1.0*
