# 📘 UT2 - SERVICIOS EN RED Y CONCURRENCIA (Resumen completo para el examen)

En esta unidad se estudian los fundamentos de las comunicaciones cliente-servidor usando sockets, 
la concurrencia en servidores multicliente, y el uso de clases de red y entrada/salida en Java.

---

## ✅ CONCEPTOS CLAVE

- **Socket**: punto de comunicación entre cliente y servidor.
- **ServerSocket**: clase que escucha conexiones entrantes por un puerto.
- **InputStream / OutputStream**: flujos binarios para leer/escribir datos.
- **BufferedReader / PrintWriter**: flujos de texto para simplificar lectura y escritura.
- **Multicliente (con hilos)**: cada cliente se atiende en un hilo nuevo.

### 🔄 TCP vs UDP

| Protocolo | Características |
|----------|------------------|
| TCP      | Fiable, conexión persistente, orden de paquetes garantizado |
| UDP      | Sin conexión, más rápido, sin control de orden |

---

## ✅ PREGUNTAS TÍPICAS DE EXAMEN (TEORÍA)

1. ¿Qué es un socket y cómo se usa en Java?
2. ¿Diferencias entre TCP y UDP?
3. ¿Para qué sirve `ServerSocket`?
4. ¿Qué clases se utilizan para leer y escribir datos en sockets?
5. ¿Cómo se atiende a múltiples clientes a la vez?
6. ¿Qué ventajas ofrece usar hilos con sockets?

---

## 🧪 ENUNCIADO DE DESARROLLO 1

> Crear un servidor TCP que acepte múltiples clientes y les responda con un mensaje tipo "Echo: <mensaje>".

```java
import java.io.*;
import java.net.*;

public class ServidorTCP extends Thread {
    private final int puerto;

    public ServidorTCP(int puerto) {
        this.puerto = puerto;
    }

    public void run() {
        try (ServerSocket server = new ServerSocket(puerto)) {
            System.out.println("[ServidorTCP] Escuchando en puerto " + puerto);
            while (true) {
                Socket cliente = server.accept();
                new Thread(() -> manejarCliente(cliente)).start();
            }
        } catch (IOException e) {
            System.err.println("[ServidorTCP] Error: " + e.getMessage());
        }
    }

    private static void manejarCliente(Socket socket) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String linea;
            while ((linea = in.readLine()) != null) {
                out.println("Echo: " + linea);
            }
        } catch (IOException e) {
            System.err.println("[ServidorTCP] Cliente desconectado");
        }
    }
}
```

---

## 🧠 EJERCICIOS PROPUESTOS PARA PRACTICAR

- Cambiar el mensaje de respuesta de "Echo: " a otro texto.
- Implementar límite máximo de conexiones simultáneas.
- Mostrar el número de cliente (cliente 1, cliente 2...).
- Registrar las conexiones en un archivo log.txt
- Crear una versión UDP usando `DatagramSocket` y `DatagramPacket`.

---

## 🧪 ¿CÓMO PROBARLO?

- Ejecutar el servidor TCP.
- Desde consola: `telnet localhost 5000` o usar Thunder Client TCP
- Escribir mensajes y comprobar respuesta del servidor

---

🎓 Este resumen incluye lo esencial para el examen práctico y teórico.
