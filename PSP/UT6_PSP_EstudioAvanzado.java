/**
 * 🧪 UT6 – Plantilla de Estudio Avanzada – PSP (2º DAW)
 * =====================================================
 * Esta versión está pensada para repasar los temas más importantes
 * del módulo de PSP, con teoría explicada y ejemplos comentados como guía.
 * 
 * 📘 ¿Cómo usarla?
 * - Lee la teoría antes de cada ejercicio.
 * - Estudia el ejemplo comentado.
 * - Completa el código donde pone // TU CÓDIGO AQUÍ
 * 
 * Autor: Joaquín Rodríguez
 */

import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.*;

public class UT6_PSP_EstudioAvanzado {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int opcion;
        do {
            System.out.println("\n===== MENÚ DE ESTUDIO PSP =====");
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
            opcion = Integer.parseInt(sc.nextLine());

            switch (opcion) {
                case 1 -> hiloThread();
                case 2 -> hiloRunnable();
                case 3 -> poolHilos();
                case 4 -> lanzarProceso();
                case 5 -> clienteSocket();
                case 6 -> servidorSocket();
                case 7 -> clienteMulti();
                case 8 -> callableConResultado();
                case 9 -> sincronizacionNotify();
                case 10 -> serializarObjeto();
            }
        } while (opcion != 0);
    }

    // ! 1. Hilo con Thread
    // 🔎 Teoría: Podemos crear un hilo heredando de Thread y sobrescribiendo el método run().
    //            Luego se inicia el hilo usando el método start().
    //
    // 💡 Ejemplo (comentado):
    // class MiHilo extends Thread {
    //     public void run() {
    //         System.out.println("Ejecutando hilo...");
    //     }
    // }
    // new MiHilo().start();
    public static void hiloThread() {
        // TODO: Crea una clase anónima que extienda Thread y sobrescribe run()
    }

    // ! 2. Runnable básico
    // 🔎 Teoría: Otra forma de usar hilos es implementando Runnable y pasándolo a un objeto Thread.
    // 💡 Ejemplo (comentado):
    // Runnable tarea = () -> System.out.println("Desde un Runnable");
    // new Thread(tarea).start();
    public static void hiloRunnable() {
        // TODO: Usa una lambda Runnable y lánzala con Thread
    }

    // ! 3. Pool de hilos
    // 🔎 Teoría: ExecutorService permite lanzar múltiples tareas con un "pool" de hilos reutilizables.
    // 💡 Ejemplo (comentado):
    // ExecutorService pool = Executors.newFixedThreadPool(3);
    // pool.submit(() -> System.out.println("Tarea ejecutada"));
    // pool.shutdown();
    public static void poolHilos() {
        // TODO: Lanza 3 tareas usando un pool y apágalo correctamente
    }

    // ! 4. Proceso externo
    // 🔎 Teoría: Podemos ejecutar programas del sistema con ProcessBuilder.
    // 💡 Ejemplo (comentado):
    // ProcessBuilder pb = new ProcessBuilder("notepad");
    // pb.start();
    public static void lanzarProceso() {
        // TODO: Lanza un proceso externo como calculadora o bloc de notas
    }

    // ! 5. Cliente socket
    // 🔎 Teoría: Un cliente socket se conecta a un servidor mediante IP y puerto, y puede enviar mensajes.
    // 💡 Ejemplo (comentado):
    // Socket socket = new Socket("localhost", 1234);
    // PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
    // out.println("Hola servidor");
    public static void clienteSocket() {
        // TODO: Crea un cliente que envíe un mensaje a un servidor local
    }

    // ! 6. Servidor socket
    // 🔎 Teoría: Un servidor socket escucha en un puerto y espera conexiones de clientes.
    // 💡 Ejemplo (comentado):
    // ServerSocket server = new ServerSocket(1234);
    // Socket cliente = server.accept();
    // BufferedReader in = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
    // System.out.println("Recibido: " + in.readLine());
    public static void servidorSocket() {
        // TODO: Crea un servidor que reciba un mensaje y lo imprima
    }

    // ! 7. Cliente multimensaje
    // 🔎 Teoría: Puedes reutilizar el mismo socket para enviar múltiples mensajes seguidos.
    // 💡 Ejemplo (comentado):
    // PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
    // out.println("Mensaje 1");
    // out.println("Mensaje 2");
    public static void clienteMulti() {
        // TODO: Envía 3 mensajes consecutivos al servidor usando el mismo socket
    }

    // ! 8. Callable con resultado
    // 🔎 Teoría: Callable es como Runnable, pero puede devolver un valor usando Future.
    // 💡 Ejemplo (comentado):
    // ExecutorService ex = Executors.newSingleThreadExecutor();
    // Future<Integer> res = ex.submit(() -> 2 + 2);
    // System.out.println(res.get());
    public static void callableConResultado() {
        // TODO: Usa Callable y Future para devolver un número después de una pausa
    }

    // ! 9. Espera y notificación
    // 🔎 Teoría: Con synchronized + wait() y notify() podemos coordinar dos hilos.
    // 💡 Ejemplo (comentado):
    // synchronized (monitor) {
    //     monitor.wait();
    //     monitor.notify();
    // }
    public static void sincronizacionNotify() {
        // TODO: Usa dos hilos que se comuniquen con wait() y notify()
    }

    // ! 10. Serialización de objetos
    // 🔎 Teoría: Podemos guardar un objeto en un archivo usando ObjectOutputStream
    //            y luego leerlo con ObjectInputStream.
    // 💡 Ejemplo (comentado):
    // Alumno a = new Alumno("Lucía", 20);
    // ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("alumno.dat"));
    // out.writeObject(a);
    static class Alumno implements Serializable {
        String nombre;
        int edad;

        Alumno(String nombre, int edad) {
            this.nombre = nombre;
            this.edad = edad;
        }
    }

    public static void serializarObjeto() {
        // TODO: Serializa un objeto Alumno y luego recupéralo desde archivo
    }
}
