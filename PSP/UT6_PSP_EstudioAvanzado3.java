/**
 * 🧪 UT6 – Estudio Avanzado 3 – Desarrollo PSP (2º DAW)
 * =====================================================
 * Tercera plantilla con ejercicios nuevos y distintos para seguir practicando PSP.
 * Cada método incluye teoría, ejemplo comentado y un TODO para completar.
 *
 * ✅ Temas incluidos:
 * - Phaser para sincronizar múltiples fases entre hilos
 * - SynchronousQueue (hand‐off directo entre productor y consumidor)
 * - CompletableFuture para tareas asíncronas encadenadas
 * - DatagramSocket (UDP) para envío de datagramas
 * - RandomAccessFile para acceso aleatorio a ficheros
 * - Executors.invokeAll para ejecutar varias tareas en paralelo y esperar todas
 * - ThreadLocal para datos específicos de cada hilo
 * - ReentrantLock y Condition para control fino de concurrencia
 * - ConcurrentHashMap para acceso concurrente a mapas
 * - CountDownLatch con tiempo de espera (await con timeout)
 *
 * 🎯 Objetivo: Leer teoría, revisar el ejemplo comentado y completar el código donde indica “TODO”.
 * Autor: Joaquín Rodríguez
 */

import java.io.*;
import java.net.*;
import java.nio.*;
import java.nio.channels.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;

public class UT6_PSP_EstudioAvanzado3 {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int opcion;
        do {
            System.out.println("\n===== MENÚ ESTUDIO AVANZADO 3 PSP =====");
            System.out.println("1. Sincronización por fases con Phaser");
            System.out.println("2. Comunicación con SynchronousQueue");
            System.out.println("3. Tareas encadenadas con CompletableFuture");
            System.out.println("4. Envío de datagramas (UDP)");
            System.out.println("5. Acceso aleatorio a ficheros con RandomAccessFile");
            System.out.println("6. Ejecutar múltiples tareas con invokeAll");
            System.out.println("7. Uso de ThreadLocal");
            System.out.println("8. ReentrantLock y Condition");
            System.out.println("9. ConcurrentHashMap operaciones concurrentes");
            System.out.println("10. CountDownLatch con timeout");
            System.out.println("0. Salir");
            System.out.print("Opción: ");
            opcion = Integer.parseInt(sc.nextLine());

            switch (opcion) {
                case 1 -> fasesConPhaser();
                case 2 -> synchronousQueueDemo();
                case 3 -> tareasConCompletableFuture();
                case 4 -> envioUDP();
                case 5 -> accesoAleatorioFichero();
                case 6 -> ejecutarInvokeAll();
                case 7 -> usoThreadLocal();
                case 8 -> lockYCcondition();
                case 9 -> concurrentHashMapDemo();
                case 10 -> latchConTimeout();
            }
        } while (opcion != 0);
    }

    // ! 1. Sincronización por fases con Phaser
    // 🔎 Teoría: Phaser permite que un grupo de hilos espere en varias “fases” antes
    //            de avanzar. Cada hilo llama arriveAndAwaitAdvance(), y Phaser avanza
    //            solo cuando llegan todos.
    // 💡 Ejemplo:
    // Phaser phaser = new Phaser(3);
    // for (int i = 0; i < 3; i++) {
    //     final int id = i;
    //     new Thread(() -> {
    //         System.out.println("Hilo " + id + " fase 1");
    //         phaser.arriveAndAwaitAdvance(); // todos esperan aquí
    //         System.out.println("Hilo " + id + " fase 2");
    //         phaser.arriveAndAwaitAdvance();
    //         System.out.println("Hilo " + id + " fase 3");
    //     }).start();
    // }
    public static void fasesConPhaser() {
        // TODO: Crea un Phaser para 3 hilos, haz 3 fases de trabajo y muestra mensajes.
    }

    // ! 2. Comunicación con SynchronousQueue
    // 🔎 Teoría: SynchronousQueue es un bloqueio que no tiene capacidad interna:
    //            productor y consumidor deben intercambiar directamente el elemento.
    // 💡 Ejemplo:
    // SynchronousQueue<String> queue = new SynchronousQueue<>();
    // new Thread(() -> {
    //     try {
    //         queue.put("Mensaje"); // espera consumidor
    //     } catch (InterruptedException e) {}
    // }).start();
    // new Thread(() -> {
    //     try {
    //         String m = queue.take(); // recibe cuando productor pone
    //         System.out.println("Recibido: " + m);
    //     } catch (InterruptedException e) {}
    // }).start();
    public static void synchronousQueueDemo() {
        // TODO: Usa SynchronousQueue para pasar un mensaje de un hilo a otro.
    }

    // ! 3. Tareas encadenadas con CompletableFuture
    // 🔎 Teoría: CompletableFuture permite ejecutar tareas asíncronas y encadenar
    //            acciones con thenApply, thenAccept, etc.
    // 💡 Ejemplo:
    // CompletableFuture.supplyAsync(() -> 2 + 3)
    //                  .thenApply(n -> n * 2)
    //                  .thenAccept(n -> System.out.println("Resultado: " + n));
    public static void tareasConCompletableFuture() {
        // TODO: Crea un CompletableFuture que calcule 10 * 5, luego convierta a String y lo muestre.
    }

    // ! 4. Envío de datagramas (UDP)
    // 🔎 Teoría: DatagramSocket y DatagramPacket permiten enviar/recibir paquetes sin conexión.
    // 💡 Ejemplo (cliente):
    // try (DatagramSocket socket = new DatagramSocket()) {
    //     byte[] datos = "Hola UDP".getBytes();
    //     DatagramPacket packet = new DatagramPacket(datos, datos.length, InetAddress.getByName("localhost"), 9876);
    //     socket.send(packet);
    // } catch (IOException e) {}
    public static void envioUDP() {
        // TODO: Envía un datagrama UDP con texto "Ping UDP" al puerto 9876 en localhost.
    }

    // ! 5. Acceso aleatorio a ficheros con RandomAccessFile
    // 🔎 Teoría: RandomAccessFile permite leer y escribir en posiciones arbitrarias de un fichero.
    // 💡 Ejemplo:
    // try (RandomAccessFile raf = new RandomAccessFile("datos.bin", "rw")) {
    //     raf.writeInt(100);
    //     raf.seek(0);
    //     int v = raf.readInt();
    //     System.out.println("Leído: " + v);
    // } catch (IOException e) {}
    public static void accesoAleatorioFichero() {
        // TODO: Crea "aleatorio.dat", escribe el int 12345 en posición 0, lee y muestra.
    }

    // ! 6. Ejecutar múltiples tareas con invokeAll
    // 🔎 Teoría: invokeAll ejecuta varias tareas Callable en paralelo y devuelve lista de Futures.
    // 💡 Ejemplo:
    // ExecutorService ex = Executors.newFixedThreadPool(3);
    // List<Callable<String>> tareas = Arrays.asList(
    //     () -> "Tarea A",
    //     () -> "Tarea B",
    //     () -> "Tarea C"
    // );
    // List<Future<String>> resultados = ex.invokeAll(tareas);
    // for (Future<String> f : resultados) System.out.println(f.get());
    // ex.shutdown();
    public static void ejecutarInvokeAll() {
        // TODO: Usa invokeAll para ejecutar 3 tareas que devuelvan "OK1", "OK2", "OK3" y muestra resultados.
    }

    // ! 7. Uso de ThreadLocal
    // 🔎 Teoría: ThreadLocal permite que cada hilo tenga su propia copia de una variable.
    // 💡 Ejemplo:
    // ThreadLocal<Integer> tl = ThreadLocal.withInitial(() -> 0);
    // new Thread(() -> {
    //     tl.set(5);
    //     System.out.println("Hilo1 valor: " + tl.get());
    // }).start();
    // new Thread(() -> {
    //     System.out.println("Hilo2 valor inicial: " + tl.get());
    // }).start();
    public static void usoThreadLocal() {
        // TODO: Crea ThreadLocal<String>, asigna en un hilo "A" y en otro "B", muestra ambos.
    }

    // ! 8. ReentrantLock y Condition
    // 🔎 Teoría: ReentrantLock ofrece bloqueo manual y Condition permite esperas específicas.
    // 💡 Ejemplo:
    // ReentrantLock lock = new ReentrantLock();
    // Condition cond = lock.newCondition();
    // new Thread(() -> {
    //     lock.lock();
    //     try {
    //         System.out.println("Esperando señal...");
    //         cond.await();
    //         System.out.println("Señal recibida");
    //     } catch (InterruptedException e) {} finally { lock.unlock(); }
    // }).start();
    // Thread.sleep(1000);
    // lock.lock();
    // try {
    //     cond.signal();
    // } finally { lock.unlock(); }
    public static void lockYCcondition() {
        // TODO: Usa ReentrantLock y Condition para que un hilo espere y otro envíe señal.
    }

    // ! 9. ConcurrentHashMap para acceso concurrente a mapas
    // 🔎 Teoría: ConcurrentHashMap permite accesos simultáneos sin bloqueos completos.
    // 💡 Ejemplo:
    // ConcurrentHashMap<String, Integer> map = new ConcurrentHashMap<>();
    // map.put("A", 1); map.merge("A", 1, Integer::sum);
    // System.out.println(map.get("A")); // 2
    public static void concurrentHashMapDemo() {
        // TODO: Crea ConcurrentHashMap<String, Integer>, incrementa contador "X" desde 2 hilos simultáneos.
    }

    // ! 10. CountDownLatch con timeout
    // 🔎 Teoría: await(timeout, unit) permite esperar limitado en tiempo, luego continúa.
    // 💡 Ejemplo:
    // CountDownLatch latch = new CountDownLatch(2);
    // new Thread(() -> { Thread.sleep(2000); latch.countDown(); }).start();
    // new Thread(() -> { Thread.sleep(4000); latch.countDown(); }).start();
    // if (latch.await(3, TimeUnit.SECONDS)) {
    //     System.out.println("Todas tareas completadas");
    // } else {
    //     System.out.println("Timeout esperando tareas");
    // }
    public static void latchConTimeout() {
        // TODO: Implementa CountDownLatch con 2 tareas, usa await(3, TimeUnit.SECONDS) y muestra si terminó o timeout.
    }
}
