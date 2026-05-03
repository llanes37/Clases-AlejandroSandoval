# 🎮 FASE 2: Chat con Sockets TCP

> **Objetivo:** Convertir el chat de consola en un sistema cliente-servidor real usando sockets

---

## 🎯 ¿Qué vamos a construir?

Un chat real donde:
- Un **SERVIDOR** escucha en un puerto (ej: 5000)
- Un **CLIENTE** se conecta al servidor
- El cliente puede enviar mensajes
- El servidor responde a cada mensaje (echo)
- Múltiples clientes pueden conectarse (multicliente)

### Ejemplo de uso:

**Terminal 1 - Servidor:**
```
🔌 Servidor iniciado en puerto 5000
✅ Cliente conectado desde /127.0.0.1:54321
📩 Recibido: Hola servidor
```

**Terminal 2 - Cliente:**
```
🔗 Conectado al servidor localhost:5000
Escribe un mensaje: Hola servidor
📨 Respuesta del servidor: Echo: Hola servidor
```

---

## 📚 Conceptos nuevos

### 1. **Socket**
- Punto de comunicación entre dos programas
- Como un "teléfono" entre cliente y servidor
- Usa protocolo TCP (conexión fiable)

### 2. **ServerSocket**
- Espera conexiones entrantes
- Se "queda escuchando" en un puerto
- Acepta clientes con `accept()`

### 3. **Streams de I/O**
- `BufferedReader`: para leer texto del socket
- `PrintWriter`: para escribir texto al socket
- `InputStreamReader`: convierte bytes a caracteres

### 4. **Puerto**
- Número que identifica el servicio (1-65535)
- Puertos bajos (< 1024) requieren permisos
- Ejemplo: 5000, 8080, 9000

---

## 🔧 Arquitectura del Sistema

```
┌─────────────┐                    ┌─────────────┐
│   CLIENTE   │                    │  SERVIDOR   │
│             │                    │             │
│  Socket     │───── Internet ────▶│ ServerSocket│
│  5000       │                    │ Puerto 5000 │
│             │◀──── Respuesta ────│             │
└─────────────┘                    └─────────────┘
```

---

## 📝 Estructura de archivos

```
FASE2_Sockets/
├── README_Fase2.md (este archivo)
├── ChatFase2_Servidor.java (servidor TCP)
├── ChatFase2_Cliente.java (cliente TCP)
├── ChatFase2_ClienteServidor.java (versión integrada)
└── ejercicios_fase2.md (ejercicios prácticos)
```

---

## 🚀 Cómo ejecutar

### Opción 1: Dos archivos separados

**Terminal 1 - Servidor:**
```bash
javac ChatFase2_Servidor.java
java ChatFase2_Servidor
```

**Terminal 2 - Cliente:**
```bash
javac ChatFase2_Cliente.java
java ChatFase2_Cliente
```

### Opción 2: Archivo integrado

```bash
javac ChatFase2_ClienteServidor.java
java ChatFase2_ClienteServidor
# Selecciona: 1=Servidor, 2=Cliente
```

---

## 📈 Evolución respecto a Fase 1

| Aspecto | Fase 1 | Fase 2 |
|---------|--------|--------|
| Comunicación | Misma consola | Red (TCP) |
| Usuarios | Simulados (hilos) | Reales (procesos) |
| Mensajes | Solo salida | Entrada y salida |
| Distancia | Local | Puede ser remoto |

---

## 🎯 Objetivos de aprendizaje

Al completar esta fase sabrás:
- ✅ Crear un servidor TCP básico
- ✅ Conectar un cliente a un servidor
- ✅ Enviar y recibir mensajes de texto
- ✅ Manejar streams de entrada/salida
- ✅ Gestionar múltiples conexiones con hilos

---

## 🧪 Ejercicios prácticos

📂 **Ver ejercicios completos en:** `ejercicios_fase2.md`

| Ejercicio | Dificultad | Tiempo |
|-----------|------------|--------|
| 1. Mensajes en Mayúsculas | ⭐ | 10 min |
| 2. Timestamp en Mensajes | ⭐⭐ | 15 min |
| 3. Contador de Mensajes | ⭐⭐ | 20 min |
| 4. Broadcast con Confirmación | ⭐⭐⭐ | 25 min |
| 5. Sistema de Salas | ⭐⭐⭐⭐ | 35 min |
| 6. Mensajes Privados | ⭐⭐⭐⭐ | 30 min |
| **BONUS:** Chat Persistente | ⭐⭐⭐⭐⭐ | 40 min |

**Total:** 7 ejercicios progresivos que añaden funcionalidades al chat.

---

## 🎮 Comandos Disponibles en el Chat

Una vez conectado, puedes usar:

| Comando | Descripción | Ejemplo |
|---------|-------------|---------|
| `/ayuda` | Lista de comandos | `/ayuda` |
| `/usuarios` | Muestra usuarios conectados | `/usuarios` |
| `/nombre X` | Cambia tu nombre a X | `/nombre Ana` |
| `/salir` | Desconectar del servidor | `/salir` |

---

## 🐛 Solución de Problemas Comunes

### ❌ Error: "Address already in use"
**Causa:** El puerto 5000 ya está siendo usado

**Solución:** Cambia el puerto en servidor y cliente:
```java
private static final int PUERTO = 5001;
```

### ❌ Error: "Connection refused"
**Causa:** El servidor no está ejecutándose

**Solución:** Inicia PRIMERO el servidor, LUEGO el cliente

### ❌ El cliente no recibe mensajes de otros
**Causa:** Falta iniciar los hilos de lectura y escritura

**Solución:** Verifica que ambos hilos se crean y hacen `start()`

---

## 📊 Checklist antes de continuar

- [ ] El servidor arranca sin errores
- [ ] El cliente se conecta correctamente
- [ ] Los mensajes se envían y reciben
- [ ] Puedes conectar 3+ clientes simultáneamente
- [ ] Los comandos `/ayuda`, `/usuarios`, `/nombre` funcionan
- [ ] El comando `/salir` desconecta limpiamente
- [ ] Entiendes qué es un Socket y ServerSocket
- [ ] Entiendes BufferedReader y PrintWriter
- [ ] Has probado desconexiones abruptas (cerrar terminal)
- [ ] Has completado al menos los ejercicios 1-3

---

## 🔬 Experimentos Sugeridos

### 🧪 Experimento 1: Chat Multiusuario
1. Abre 4 terminales
2. Terminal 1: Servidor
3. Terminales 2-4: Clientes
4. Cambia nombres con `/nombre`
5. Envía mensajes desde cualquier cliente
6. **Observa:** Broadcast a todos los demás

### 🧪 Experimento 2: Red Local
1. En el servidor, averigua tu IP:
   ```powershell
   ipconfig
   # Busca: IPv4 Address (ej: 192.168.1.100)
   ```
2. En el cliente, cambia:
   ```java
   private static final String HOST = "192.168.1.100";
   ```
3. Conecta desde otra computadora en la misma red
4. **Observa:** Chat funcionando en red local

---

## 🔗 Siguiente paso

Una vez domines esta fase, pasaremos a la **Fase 3: API REST**  
donde convertiremos nuestro chat en un servicio HTTP accesible desde navegador.

📁 **Siguiente:** `../FASE3_ApiRest/README_Fase3.md`

---

## 💡 Conceptos clave para memorizar

```java
// Servidor
ServerSocket server = new ServerSocket(5000);
Socket cliente = server.accept(); // Espera conexión

// Cliente
Socket socket = new Socket("localhost", 5000);

// Leer del socket
BufferedReader in = new BufferedReader(
    new InputStreamReader(socket.getInputStream())
);
String mensaje = in.readLine();

// Escribir al socket
PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
out.println("Hola servidor");
```

---

## 🧠 Preguntas de comprensión

1. **¿Qué hace `ServerSocket.accept()`?**
   - Espera hasta que un cliente se conecte

2. **¿Por qué necesitamos `PrintWriter` con `true`?**
   - El `true` activa auto-flush (envía inmediatamente)

3. **¿Qué pasa si el servidor no está ejecutándose?**
   - El cliente lanza `ConnectException`

4. **¿Puedo conectar desde otra computadora?**
   - Sí, usando la IP del servidor en vez de "localhost"

---

*¿Listo para crear tu primer servidor? ¡Vamos!* 🚀
