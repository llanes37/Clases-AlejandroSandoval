/**
 * 🎓 PSP – Práctica Completa con Menú (2º DAW)
 * ===============================================
 * Este archivo en Java repasa todos los temas esenciales del módulo de PSP:
 * 
 * ✅ Hilos con Thread y Runnable
 * ✅ Pool de hilos (ExecutorService)
 * ✅ Procesos externos con ProcessBuilder
 * ✅ Comunicación Cliente-Servidor con Sockets
 * 
 * Cada opción está explicada, con ejemplos funcionales y tareas para practicar.
 * Comentarios con Better Comments:
 *  - ! Importante
 *  - ? Duda posible
 *  - TODO: Tarea para el alumno
 *  - // Comentario normal
 * 
 * Autor: Joaquín Rodríguez
 * Alumno: José Antonio
 */

import java.io.*;
import java.net.*;
import java.util.Scanner;
import java.util.concurrent.*;

public class PSP_PracticaCompleta{
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int opcion;
        do {
            System.out.println("\n===== MENÚ PSP COMPLETO =====");
            System.out.println("1. Ejecutar hilo con clase Thread");
            System.out.println("2. Ejecutar tarea con Runnable y Thread");
            System.out.println("3. Pool de hilos (ExecutorService)");
            System.out.println("4. Lanzar proceso externo (calculadora)");
            System.out.println("5. Servidor socket simple (esperando cliente)");
            System.out.println("6. Cliente socket (envía mensaje al servidor)");
            System.out.println("0. Salir");
            System.out.print("Opcion: ");
            opcion = Integer.parseInt(sc.nextLine());

            switch (opcion) {
                case 1 -> hiloConThread();
                case 2 -> hiloConRunnable();
                case 3 -> poolDeHilos();
                case 4 -> lanzarProceso();
                case 5 -> servidorSocket();
                case 6 -> clienteSocket();
                case 0 -> System.out.println("👋 Fin del programa.");
                default -> System.out.println("❌ Opcion no valida");
            }
        } while (opcion != 0);
    }

    /**
     * 1️⃣ Hilo simple usando clase Thread
     * -----------------------------------
     * ! Este ejemplo muestra cómo crear un hilo extendiendo de la clase Thread.
     * Se sobreescribe el método run() para definir la tarea a ejecutar.
     * Al llamar a start(), el hilo comienza en paralelo al principal.
     */
    public static void hiloConThread() {
        System.out.println("🧵 Lanzando hilo extendiendo Thread");

        // Creamos un hilo personalizado extendiendo Thread
        Thread miHilo = new Thread() {
            public void run() {
                System.out.println("🔄 Hilo ejecutándose...");
                try {
                    Thread.sleep(1000); // Espera simulando trabajo
                } catch (InterruptedException e) {
                    System.out.println("⚠️ Hilo interrumpido");
                }
                System.out.println("✅ Hilo terminado");
            }
        };

        miHilo.start(); // Iniciamos el hilo (no usar run directamente)
       
    }

    // TODO: Crear otro hilo extendiendo Thread que imprima "Hola desde otro hilo" tras 2 segundos
    // ! Recuerda usar sleep(2000) y sobreescribir el método run()
    // ? Puedes cambiar el mensaje o agregar un contador


    /**
     * 2️⃣ Hilo usando Runnable
     * ------------------------
     * ! En este caso se implementa la interfaz Runnable, más flexible.
     * Se pasa al constructor de Thread y se lanza con start().
     */
    public static void hiloConRunnable() {
        Runnable tarea = () -> {
            System.out.println("🧩 Runnable iniciada");
            try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
            System.out.println("✅ Runnable finalizada");
        };
        new Thread(tarea).start();
    }

    // TODO: Crear un Runnable que imprima tu nombre letra por letra con pausa de 300ms
    // ! Usa un bucle for y sleep(300)


    /**
     * 3️⃣ Pool de hilos
     * -----------------
     * ! ExecutorService gestiona varios hilos sin tener que crearlos a mano.
     * Se puede configurar con número fijo de hilos.
     */
    public static void poolDeHilos() {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        for (int i = 1; i <= 3; i++) {
            int tarea = i;
            pool.submit(() -> {
                System.out.println("🔨 Ejecutando tarea " + tarea);
                try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
                System.out.println("✅ Tarea " + tarea + " finalizada");
            });
        }
        pool.shutdown();
    }

    // TODO: Cambia el pool a 3 hilos y lanza 5 tareas que impriman su número


    /**
     * 4️⃣ Proceso externo
     * -------------------
     * ! Lanzamos una aplicación del sistema operativo con ProcessBuilder.
     * En Windows puedes abrir notepad.exe o calc.exe
     */
    public static void lanzarProceso() {
        try {
            System.out.println("🧮 Abriendo la calculadora...");
            new ProcessBuilder("calc").start();
        } catch (IOException e) {
            System.out.println("❌ Error al lanzar proceso: " + e.getMessage());
        }
    }

    // TODO: Cambia "calc" por otro programa como "notepad" o uno que tengas en tu sistema


    /**
     * 5️⃣ Servidor socket simple
     * --------------------------
     * ! Escucha en un puerto y espera una conexión entrante.
     * Lee un mensaje del cliente y responde.
     */
    public static void servidorSocket() {
        try (ServerSocket server = new ServerSocket(5000)) {
            System.out.println("📡 Esperando cliente en puerto 5000...");
            Socket cliente = server.accept();
            BufferedReader in = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
            String msg = in.readLine();
            System.out.println("📥 Mensaje recibido: " + msg);
        } catch (IOException e) {
            System.out.println("❌ Error servidor: " + e.getMessage());
        }
    }

    /**
     * 6️⃣ Cliente socket
     * ------------------
     * ! Se conecta al servidor local y envía un mensaje.
     */
    public static void clienteSocket() {
        try (Socket socket = new Socket("localhost", 5000)) {
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            out.println("Hola desde el cliente!");
            System.out.println("📤 Mensaje enviado");
        } catch (IOException e) {
            System.out.println("❌ Error cliente: " + e.getMessage());
        }
    }

    // TODO: Cambia el mensaje del cliente por uno personalizado
    // ! Intenta enviar el contenido de una variable o lo que escriba el usuario por consola
        /**
     * 7️⃣ Servidor HTTP básico
     * -------------------------
     * ! Este servidor escucha en el puerto 8080 y responde con HTML simple.
     * Puedes acceder desde el navegador: http://localhost:8080
     */
    public static void servidorHttpBasico() {
        try (ServerSocket server = new ServerSocket(8080)) {
            System.out.println("🌐 Servidor HTTP escuchando en puerto 8080...");

            Socket cliente = server.accept();
            BufferedReader entrada = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
            PrintWriter salida = new PrintWriter(cliente.getOutputStream());

            // Leemos la primera línea de la petición (GET / HTTP/1.1)
            String linea = entrada.readLine();
            System.out.println("📩 Petición recibida: " + linea);

            // Enviamos respuesta HTTP simple
            salida.println("HTTP/1.1 200 OK");
            salida.println("Content-Type: text/html; charset=UTF-8");
            salida.println(); // línea en blanco para separar cabeceras del contenido
            salida.println("<html><body><h1>Servidor HTTP en Java</h1><p>¡Hola desde PSP!</p></body></html>");
            salida.flush();

            // Cerramos cliente
            cliente.close();
            System.out.println("✅ Respuesta enviada y conexión cerrada.");

        } catch (IOException e) {
            System.out.println("❌ Error en servidor HTTP: " + e.getMessage());
        }
    }

}
