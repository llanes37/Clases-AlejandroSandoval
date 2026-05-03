/**
 * 🧪 UT6 – Plantilla de Estudio Avanzado 2 – PSP (2º DAW)
 * =======================================================
 * Segunda versión con más ejercicios similares pero diferentes.
 * El objetivo es seguir practicando los temas clave con enunciados nuevos.
 * Cada método tiene su teoría, ejemplo comentado y un TODO para que el alumno lo complete.
 * 
 * Autor: Joaquín Rodríguez
 */

import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.*;

public class UT6_PSP_EstudioAvanzado1 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int opcion;
        do {
            System.out.println("\n===== NUEVO MENÚ DE ESTUDIO PSP =====");
            System.out.println("1. Hilo que imprime una cuenta regresiva");
            System.out.println("2. Runnable que escribe en archivo");
            System.out.println("3. Pool de hilos con cálculo de factorial");
            System.out.println("4. Proceso externo: abrir navegador web");
            System.out.println("5. Cliente que recibe respuesta");
            System.out.println("6. Servidor que envía eco al cliente");
            System.out.println("7. Cliente con múltiples respuestas");
            System.out.println("8. Callable que simula retardo");
            System.out.println("9. Espera con bandera booleana");
            System.out.println("10. Serializar lista de objetos");
            System.out.println("0. Salir");
            System.out.print("Opción: ");
            opcion = Integer.parseInt(sc.nextLine());

            switch (opcion) {
                case 1 -> cuentaRegresivaHilo();
                case 2 -> escribirArchivoRunnable();
                case 3 -> poolFactorial();
                case 4 -> abrirNavegador();
                case 5 -> clienteConRespuesta();
                case 6 -> servidorEco();
                case 7 -> clienteRespuestas();
                case 8 -> callableRetardo();
                case 9 -> esperaConBandera();
                case 10 -> serializarLista();
            }
        } while (opcion != 0);
    }

    // ! 1. Hilo que imprime cuenta regresiva
    // 🔎 Crea un hilo que imprima del 5 al 1, con 1 segundo entre cada número
    // 💡 Ejemplo:
    // for (int i = 5; i > 0; i--) {
    //     System.out.println(i);
    //     Thread.sleep(1000);
    // }
    public static void cuentaRegresivaHilo() {
        // TODO: Crea un hilo con Thread o clase anónima
    }

    // ! 2. Runnable que escribe texto en archivo
    // 🔎 Usa Runnable para escribir varias líneas en un archivo
    // 💡 Ejemplo:
    // Runnable tarea = () -> {
    //     try {
    //         Files.write(Paths.get("salida.txt"),
    //             Arrays.asList("Línea 1", "Línea 2", "Línea 3"),
    //             StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    //     } catch (IOException e) {
    //         e.printStackTrace();
    //     }
    // };
    // new Thread(tarea).start();
    public static void escribirArchivoRunnable() {
        // TODO: Runnable que escribe en "salida.txt"
    }

    // ! 3. Pool de hilos que calcula factoriales
    // 🔎 Usa ExecutorService para lanzar tareas que calculen factorial de 3 números
    // 💡 Ejemplo:
    // ExecutorService pool = Executors.newFixedThreadPool(3);
    // Callable<Long> tarea3 = () -> factorial(3);
    // Callable<Long> tarea5 = () -> factorial(5);
    // Callable<Long> tarea7 = () -> factorial(7);
    // Future<Long> f3 = pool.submit(tarea3);
    // Future<Long> f5 = pool.submit(tarea5);
    // Future<Long> f7 = pool.submit(tarea7);
    // System.out.println("3! = " + f3.get());
    // System.out.println("5! = " + f5.get());
    // System.out.println("7! = " + f7.get());
    // pool.shutdown();
    public static void poolFactorial() {
        // TODO: Crear tareas y usar un pool de 3 hilos
    }

    // Método auxiliar (puede eliminarse si no se usa)
    public static long factorial(int n) {
        if (n <= 1) return 1;
        return n * factorial(n - 1);
    }

    // ! 4. Abrir navegador web
    // 🔎 Usa ProcessBuilder para abrir el navegador por defecto con una URL
    // 💡 Ejemplo:
    // new ProcessBuilder("cmd", "/c", "start https://www.google.com").start();
    public static void abrirNavegador() {
        // TODO: Abre una web educativa, como https://aprendejava.com
    }

    // ! 5. Cliente con respuesta del servidor
    // 🔎 Envía un mensaje y recibe respuesta
    // 💡 Ejemplo:
    // try (Socket s = new Socket("localhost", 1234);
    //      PrintWriter out = new PrintWriter(s.getOutputStream(), true);
    //      BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()))) {
    //     out.println("Hola servidor");
    //     String resp = in.readLine();
    //     System.out.println("Respuesta: " + resp);
    // } catch (IOException e) { e.printStackTrace(); }
    public static void clienteConRespuesta() {
        // TODO: Enviar "Hola" y leer respuesta del servidor
    }

    // ! 6. Servidor eco
    // 🔎 Recibe texto del cliente y lo reenvía
    // 💡 Ejemplo:
    // try (ServerSocket server = new ServerSocket(1234);
    //      Socket cliente = server.accept();
    //      BufferedReader in = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
    //      PrintWriter out = new PrintWriter(cliente.getOutputStream(), true)) {
    //     String mensaje;
    //     while ((mensaje = in.readLine()) != null) {
    //         out.println("Eco: " + mensaje);
    //     }
    // } catch (IOException e) { e.printStackTrace(); }
    public static void servidorEco() {
        // TODO: Escuchar en un puerto, recibir texto y devolverlo
    }

    // ! 7. Cliente que espera varias respuestas
    // 🔎 Usa un bucle para leer 3 respuestas seguidas
    // 💡 Ejemplo:
    // try (Socket s = new Socket("localhost", 1234);
    //      PrintWriter out = new PrintWriter(s.getOutputStream(), true);
    //      BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()))) {
    //     out.println("¿Mensaje 1?");
    //     System.out.println(in.readLine());
    //     out.println("¿Mensaje 2?");
    //     System.out.println(in.readLine());
    //     out.println("¿Mensaje 3?");
    //     System.out.println(in.readLine());
    // } catch (IOException e) { e.printStackTrace(); }
    public static void clienteRespuestas() {
        // TODO: Conecta al servidor y recibe 3 líneas
    }

    // ! 8. Callable con retardo
    // 🔎 Simula tarea que tarda 2 segundos y devuelve mensaje
    // 💡 Ejemplo:
    // ExecutorService ex = Executors.newSingleThreadExecutor();
    // Callable<String> tarea = () -> {
    //     Thread.sleep(2000);
    //     return "Tarea completada";
    // };
    // Future<String> f = ex.submit(tarea);
    // System.out.println(f.get());
    // ex.shutdown();
    public static void callableRetardo() {
        // TODO: Usa Callable y muestra el resultado
    }

    // ! 9. Espera con bandera booleana
    // 🔎 Usa variable compartida para controlar ejecución entre hilos
    // 💡 Ejemplo:
    // class Bandera { volatile boolean listo = false; }
    // Bandera b = new Bandera();
    // Thread t1 = new Thread(() -> {
    //     while (!b.listo) { /* espera activa o Thread.yield() */}
    //     System.out.println("Bandera activada");
    // });
    // Thread t2 = new Thread(() -> {
    //     Thread.sleep(1000);
    //     b.listo = true;
    // });
    // t1.start(); t2.start();
    public static void esperaConBandera() {
        // TODO: Un hilo espera hasta que otro cambia la bandera
    }

    // ! 10. Serializar lista de objetos
    // 🔎 Crea lista de objetos y guárdala en un archivo
    // 💡 Ejemplo:
    // List<Curso> lista = Arrays.asList(new Curso("Java", 40), new Curso("PSP", 50));
    // try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("cursos.dat"));
    //      ObjectInputStream in = new ObjectInputStream(new FileInputStream("cursos.dat"))) {
    //     out.writeObject(lista);
    //     List<Curso> leida = (List<Curso>) in.readObject();
    //     leida.forEach(c -> System.out.println(c.nombre + ": " + c.horas + "h"));
    // } catch (Exception e) { e.printStackTrace(); }
    static class Curso implements Serializable {
        String nombre;
        int horas;

        Curso(String nombre, int horas) {
            this.nombre = nombre;
            this.horas = horas;
        }
    }

    public static void serializarLista() {
        // TODO: Crear ArrayList<Curso> y guardarlo como "cursos.dat"
    }
}
