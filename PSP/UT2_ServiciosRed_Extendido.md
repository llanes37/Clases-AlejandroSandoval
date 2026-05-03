# UT2 - Servicios de Red y Concurrencia Avanzada (PSP)

Este documento contiene la teoría completa sobre la programación de servicios de red y el uso de concurrencia avanzada en Java. Incluye explicaciones profundas de cada tema y fragmentos de código clave para repasar de forma completa de cara al examen.

---

## 🔹 1. Procesos vs Hilos

### 📌 Proceso

* Es una instancia independiente de un programa en ejecución.
* Tiene su propio espacio de memoria, pila y recursos del sistema.
* La comunicación entre procesos (IPC) es más costosa.

### 📌 Hilo

* Es una unidad de ejecución dentro de un proceso.
* Comparte memoria y recursos con otros hilos del mismo proceso.
* Es más ligero que un proceso completo.

### 🧠 Clave:

> Un proceso puede tener múltiples hilos. Los hilos comparten recursos, por eso se necesita control de concurrencia.

---

## 🔹 2. Sockets TCP en Java

### 📖 Teoría:

* Un **socket** permite la comunicación entre dos máquinas mediante la red.
* En TCP, se establece una conexión persistente cliente-servidor.
* Java ofrece clases: `ServerSocket`, `Socket`, `InputStream`, `OutputStream`.
* Se puede crear un **servidor multicliente** usando hilos: uno por conexión.

### 🔧 Código base de servidor TCP multicliente:

```java
ServerSocket server = new ServerSocket(5000);
while (true) {
    Socket cliente = server.accept();
    new Thread(() -> manejarCliente(cliente)).start();
}

private static void manejarCliente(Socket socket) {
    try (
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
    ) {
        String msg;
        while ((msg = in.readLine()) != null) {
            out.println("Echo: " + msg);
        }
    } catch (IOException e) {
        System.out.println("Error en cliente: " + e.getMessage());
    }
}
```

### 🧠 Clave:

> Cada cliente es atendido por un hilo independiente, permitiendo múltiples conexiones concurrentes.

---

## 🔹 3. Protocolos de Red Básicos

### 🌐 Telnet

* Cliente de texto simple para conexiones TCP.
* Se puede usar para probar servicios: `telnet localhost 5000`.

### 🌐 FTP (File Transfer Protocol)

* Protocolo para transferir archivos.
* Usa puertos 20 y 21 (modo activo/pasivo).

### 🌐 HTTP (HyperText Transfer Protocol)

* Protocolo base de la Web.
* Funciona con métodos: GET, POST, PUT, DELETE...

### 🧠 Clave:

> Comprender estos protocolos permite diseñar e implementar servicios compatibles y testear con herramientas estándar.

---

## 🔹 4. API REST (Java puro y Spring Boot)

### 📖 REST

* Estilo arquitectónico para crear servicios accesibles mediante HTTP.
* Usa URLs como recursos: `/usuarios`, `/productos/1`.
* Métodos comunes: GET (leer), POST (crear), PUT (modificar), DELETE (eliminar).

### ✅ Sin Spring Boot - usando `HttpServer`

```java
HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
server.createContext("/api/saludo", exchange -> {
    String respuesta = "Hola REST sin Spring";
    exchange.sendResponseHeaders(200, respuesta.length());
    try (OutputStream os = exchange.getResponseBody()) {
        os.write(respuesta.getBytes());
    }
});
server.start();
```

### ✅ Con Spring Boot

```java
@RestController
@RequestMapping("/api")
public class ApiController {
    @GetMapping("/saludo")
    public String saludo() {
        return "Hola Spring Boot REST";
    }
}
```

### 🧠 Clave:

> REST permite desacoplar la lógica del servidor y el cliente usando recursos estándar y fáciles de consumir.

---

## 🔹 5. Chat en Tiempo Real (multicliente)

### 📖 Teoría:

* Un **servidor de chat** permite que varios clientes se comuniquen simultáneamente.
* Cada cliente se atiende con un hilo independiente.
* Los mensajes se pueden reenviar a todos los conectados (broadcast).

### 🔧 Código base del servidor:

```java
ServerSocket server = new ServerSocket(9000);
List<PrintWriter> clientes = Collections.synchronizedList(new ArrayList<>());

while (true) {
    Socket cliente = server.accept();
    new Thread(() -> manejar(cliente)).start();
}

private void manejar(Socket socket) {
    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
    clientes.add(out);
    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    String msg;
    while ((msg = in.readLine()) != null) {
        synchronized (clientes) {
            for (PrintWriter c : clientes) {
                c.println(msg);
            }
        }
    }
}
```

### 🧠 Clave:

> Para evitar errores, se usa `Collections.synchronizedList()` y `synchronized` al enviar mensajes.

---

## 🔹 6. Objetos Compartidos y Concurrencia

### 📖 Teoría:

* Varios hilos accediendo a un mismo objeto puede producir **condiciones de carrera**.
* Para evitarlo se usan mecanismos como:

  * `synchronized`
  * `ReentrantLock`
  * Clases thread-safe (`ConcurrentHashMap`, `CopyOnWriteArrayList`)

### 🔧 Ejemplo básico:

```java
Map<String, List<String>> salas = new ConcurrentHashMap<>();

public void agregarMensaje(String sala, String mensaje) {
    salas.computeIfAbsent(sala, k -> new CopyOnWriteArrayList<>()).add(mensaje);
}
```

### 🧠 Clave:

> Usar colecciones concurrentes simplifica el manejo de múltiples hilos accediendo a datos comunes sin necesidad de sincronización manual compleja.

---

Este resumen teórico de UT2 proporciona todo lo necesario para dominar los fundamentos de programación de red en Java y su relación con la concurrencia. Está enfocado en comprender las bases técnicas, las estructuras comunes y los patrones de diseño más utilizados.
