/**
 * 🧪 UT6 – Plantilla de Examen de Desarrollo PSP (2º DAW)
 * =======================================================
 * Esta plantilla sirve para preparar el examen de PSP.
 * Contiene los métodos más importantes explicados con Better Comments,
 * pero SIN el código dentro. El alumno debe completarlos.
 * 
 * ✅ Temas incluidos:
 * - Hilos (Thread, Runnable)
 * - Pool de hilos
 * - Procesos externos
 * - Cliente/Servidor (Sockets TCP)
 * - Comunicación multicliente
 * - Serialización
 * - Future y Callable
 * - Espera activa y notificación
 * - Gestión de errores y flujos
 * - Manipulación de procesos del sistema
 * 
 * 🎯 Objetivo: Completar el cuerpo de cada método, con ayuda de la teoría.
 * Autor: Joaquín Rodríguez
 */

import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.*;

public class UT6_PSP_ExamenSkeleton {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int opcion;
        do {
            System.out.println("\n===== MENÚ EXAMEN PSP =====");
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

    // ! 1. Crear un hilo extendiendo Thread. start() inicia ejecución.
    // TODO: Sobrescribe run() y escribe una tarea sencilla dentro.
    public static void hiloThread() {
        // TU CÓDIGO AQUÍ
    }

    // ! 2. Runnable es una forma flexible de usar hilos. Se pasa a Thread.
    // TODO: Implementa una tarea con Runnable y arráncala.
    public static void hiloRunnable() {
        // TU CÓDIGO AQUÍ
    }

    // ! 3. Pool de hilos con ExecutorService. Muy útil en tareas múltiples.
    // TODO: Lanza varias tareas concurrentes y apaga el pool.
    public static void poolHilos() {
        // TU CÓDIGO AQUÍ
    }

    // ! 4. Proceso externo: abrir notepad, calc o ping por consola
    // TODO: Usa ProcessBuilder para lanzar un programa del sistema
    public static void lanzarProceso() {
        // TU CÓDIGO AQUÍ
    }

    // ! 5. Cliente socket: conecta a un servidor y envía mensaje
    // TODO: Usa Socket y PrintWriter para mandar un mensaje
    public static void clienteSocket() {
        // TU CÓDIGO AQUÍ
    }

    // ! 6. Servidor socket: escucha en un puerto y recibe mensaje
    // TODO: Usa ServerSocket y BufferedReader
    public static void servidorSocket() {
        // TU CÓDIGO AQUÍ
    }

    // ! 7. Cliente multimensaje: varios mensajes seguidos en un mismo socket
    // TODO: Envía 3 mensajes al mismo servidor
    public static void clienteMulti() {
        // TU CÓDIGO AQUÍ
    }

    // ! 8. Callable devuelve un valor desde un hilo (a diferencia de Runnable)
    // TODO: Usa Future para recuperar el resultado
    public static void callableConResultado() {
        // TU CÓDIGO AQUÍ
    }

    // ! 9. Comunicación entre hilos con wait() y notify()
    // TODO: Crea dos hilos que se comuniquen con monitor
    public static void sincronizacionNotify() {
        // TU CÓDIGO AQUÍ
    }

    // ! 10. Serialización: guardar y leer un objeto con ObjectOutputStream
    // TODO: Serializa y deserializa un objeto simple (ej. Alumno)
    public static void serializarObjeto() {
        // TU CÓDIGO AQUÍ
    }
}
