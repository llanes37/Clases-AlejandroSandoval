/**
 * 🧪 UT6 – Solución completa comentada para el profesor (PSP 2º DAW)
 * ===================================================================
 * Este archivo contiene la resolución completa de los ejercicios más importantes
 * del módulo PSP con explicación línea por línea para su uso docente.
 * Cada bloque está explicado usando Better Comments.
 * 
 * Autor: Joaquín Rodríguez
 */

import java.io.*; // Para entrada/salida, serialización
import java.net.*; // Para sockets y comunicación en red
import java.util.concurrent.*; // Para hilos, pool, Callable y Future
import java.util.*; // Scanner y colecciones

public class UT6_PSP_SolucionProfesor {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in); // 📥 Scanner para leer opción del usuario
        int opcion;
        do {
            // 📋 Menú interactivo para elegir ejercicio
            System.out.println("\n===== MENÚ PSP CON SOLUCIONES =====");
            System.out.println("1. Hilo con Thread");
            System.out.println("2. Runnable básico");
            System.out.println("3. Pool de hilos");
            System.out.println("4. Lanzar proceso externo");
            System.out.println("5. Cliente socket");
            System.out.println("6. Servidor socket simple");
            System.out.println("7. Cliente multimensaje");
            System.out.println("8. Callable con resultado");
            System.out.println("9. Espera y notificación");
            System.out.println("10. Serialización de objetos");
            System.out.println("0. Salir");
            System.out.print("Opción: ");
            opcion = Integer.parseInt(sc.nextLine()); // 📌 Convertimos la opción a int

            // 🔀 Ejecutamos la función según opción
            switch (opcion) {
                case 1 -> hiloThread(); // Hilo simple
                case 2 -> hiloRunnable(); // Runnable
                case 3 -> poolHilos(); // ExecutorService
                case 4 -> lanzarProceso(); // Proceso externo
                case 5 -> clienteSocket(); // Cliente TCP
                case 6 -> servidorSocket(); // Servidor TCP
                case 7 -> clienteMulti(); // Cliente multimensaje
                case 8 -> callableConResultado(); // Callable
                case 9 -> sincronizacionNotify(); // wait/notify
                case 10 -> serializarObjeto(); // Serialización
            }
        } while (opcion != 0); // 🔁 Repetimos mientras no sea salir
    }

    // ! 1. Crear un hilo extendiendo Thread
    public static void hiloThread() {
        Thread hilo = new Thread() { // 🔧 Creamos un nuevo hilo anónimo
            public void run() { // 🧠 Sobrescribimos run()
                System.out.println("🧵 Hilo en ejecución");
                try {
                    Thread.sleep(1000); // ⏱ Simulamos tarea (1 seg)
                } catch (InterruptedException e) {
                    e.printStackTrace(); // ❌ Error si es interrumpido
                }
                System.out.println("✅ Hilo terminado");
            }
        };
        hilo.start(); // ▶️ Iniciamos el hilo (NO usar .run())
    }

    // ! 2. Crear un hilo con Runnable
    public static void hiloRunnable() {
        Runnable tarea = () -> { // 🧩 Definimos tarea con lambda
            System.out.println("▶️ Iniciando tarea Runnable");
            try { Thread.sleep(500); } catch (InterruptedException e) {}
            System.out.println("✅ Tarea Runnable finalizada");
        };
        new Thread(tarea).start(); // 🔁 Ejecutamos en nuevo hilo
    }

    // ! 3. Pool de hilos con ExecutorService
    public static void poolHilos() {
        ExecutorService pool = Executors.newFixedThreadPool(2); // ⚙️ Pool con 2 hilos
        for (int i = 1; i <= 3; i++) { // 🔁 Lanzamos 3 tareas
            final int id = i;
            pool.submit(() -> {
                System.out.println("🔧 Tarea " + id + " en proceso");
                try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
                System.out.println("✅ Tarea " + id + " terminada");
            });
        }
        pool.shutdown(); // 🚪 Cerramos el pool al acabar
    }

    // ! 4. Lanzar proceso externo
    public static void lanzarProceso() {
        try {
            new ProcessBuilder("calc").start(); // 🖥 Abre la calculadora (Windows)
        } catch (IOException e) {
            System.out.println("❌ Error al lanzar proceso: " + e.getMessage());
        }
    }

    // ! 5. Cliente TCP que envía un mensaje
    public static void clienteSocket() {
        try (Socket socket = new Socket("localhost", 5000)) { // 🌐 Nos conectamos a localhost:5000
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true); // ✏️ Preparamos flujo de salida
            out.println("Hola desde el cliente!"); // 📤 Enviamos el mensaje
            System.out.println("📤 Mensaje enviado");
        } catch (IOException e) {
            System.out.println("❌ Error cliente: " + e.getMessage());
        }
    }

    // ! 6. Servidor TCP que espera mensajes
    public static void servidorSocket() {
        try (ServerSocket server = new ServerSocket(5000)) { // 🖥 Escuchamos en puerto 5000
            System.out.println("📡 Esperando conexión...");
            Socket cliente = server.accept(); // 🤝 Aceptamos conexión
            BufferedReader in = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
            String mensaje = in.readLine(); // 📥 Leemos el mensaje
            System.out.println("📥 Mensaje recibido: " + mensaje);
        } catch (IOException e) {
            System.out.println("❌ Error servidor: " + e.getMessage());
        }
    }

    // ! 7. Cliente que envía varios mensajes
    public static void clienteMulti() {
        try (Socket socket = new Socket("localhost", 5000)) {
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            out.println("Mensaje 1");
            out.println("Mensaje 2");
            out.println("Mensaje 3");
            System.out.println("📤 Mensajes enviados");
        } catch (IOException e) {
            System.out.println("❌ Error multimensaje: " + e.getMessage());
        }
    }

    // ! 8. Callable + Future (resultado desde un hilo)
    public static void callableConResultado() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Callable<String> tarea = () -> {
            Thread.sleep(1000); // ⏱ Simula trabajo
            return "✔️ Resultado del hilo";
        };
        Future<String> futuro = executor.submit(tarea); // 📦 Enviamos tarea al pool
        try {
            System.out.println("⏳ Esperando resultado...");
            String resultado = futuro.get(); // ✅ Obtenemos resultado bloqueante
            System.out.println("✅ Resultado recibido: " + resultado);
        } catch (Exception e) {
            System.out.println("❌ Error en Future: " + e.getMessage());
        }
        executor.shutdown(); // 🧹 Cerramos el executor
    }

    // ! 9. Comunicación entre hilos: wait() y notify()
    public static void sincronizacionNotify() {
        Object monitor = new Object();
        Thread productor = new Thread(() -> {
            synchronized (monitor) {
                System.out.println("🥚 Productor produce");
                monitor.notify(); // 🔔 Notificamos al consumidor
            }
        });
        Thread consumidor = new Thread(() -> {
            synchronized (monitor) {
                try {
                    System.out.println("🛑 Consumidor espera...");
                    monitor.wait(); // 💤 Espera señal
                    System.out.println("🍳 Consumidor consume");
                } catch (InterruptedException e) {}
            }
        });
        consumidor.start(); // 🔄 Iniciamos consumidor
        try { Thread.sleep(100); } catch (InterruptedException e) {}
        productor.start(); // 🚀 Iniciamos productor
    }

    // ! 10. Serialización de objetos a archivo
    public static void serializarObjeto() {
        Alumno a = new Alumno("Lucía", 21); // 🎓 Creamos objeto
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("alumno.dat"))) {
            oos.writeObject(a); // 💾 Guardamos objeto
            System.out.println("✅ Alumno serializado");
        } catch (IOException e) {
            System.out.println("❌ Error al serializar: " + e.getMessage());
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("alumno.dat"))) {
            Alumno leido = (Alumno) ois.readObject(); // 📤 Leemos objeto
            System.out.println("📦 Alumno leído: " + leido.nombre + ", edad " + leido.edad);
        } catch (Exception e) {
            System.out.println("❌ Error al leer: " + e.getMessage());
        }
    }

    // Clase interna serializable
    static class Alumno implements Serializable {
        String nombre;
        int edad;
        public Alumno(String nombre, int edad) {
            this.nombre = nombre; this.edad = edad;
        }
    }
}
