/**
 * 🧪 UT6 – Segunda Plantilla de Examen de Desarrollo PSP (2º DAW)
 * ===============================================================
 * Esta plantilla es una continuación del examen anterior.
 * Se incluyen temas diferentes pero igualmente importantes.
 * 
 * ✅ Temas incluidos:
 * - join() y sincronización de fin de hilos
 * - Interrupciones y gestión de errores
 * - Timer y tareas programadas
 * - Sockets concurrentes (multicliente)
 * - Stream paralelos y programación funcional
 * - Semáforos (Semaphore)
 * - CountDownLatch
 * - AtomicInteger
 * - Archivos y flujos paralelos
 * - Integración de procesos externos con salida/entrada
 * 
 * 🎯 Objetivo: Completar el cuerpo de cada método, con ayuda de la teoría.
 * Autor: Joaquín Rodríguez
 */

import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.*;

public class UT6_PSP_ExamenAvanzado {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int opcion;
        do {
            System.out.println("\n===== MENÚ EXAMEN PSP AVANZADO =====");
            System.out.println("1. Uso de join()");
            System.out.println("2. Interrumpir hilos correctamente");
            System.out.println("3. Tareas periódicas con Timer");
            System.out.println("4. Servidor multicliente");
            System.out.println("5. Uso de stream paralelo");
            System.out.println("6. Semaphore (control de acceso)");
            System.out.println("7. CountDownLatch");
            System.out.println("8. AtomicInteger");
            System.out.println("9. Escribir archivos desde hilos");
            System.out.println("10. Leer salida de un proceso externo");
            System.out.println("0. Salir");
            System.out.print("Opción: ");
            opcion = Integer.parseInt(sc.nextLine());

            switch (opcion) {
                case 1 -> hiloJoin();
                case 2 -> interrumpirHilos();
                case 3 -> tareasConTimer();
                case 4 -> servidorMulticliente();
                case 5 -> streamParalelo();
                case 6 -> usoSemaforo();
                case 7 -> usoCountDownLatch();
                case 8 -> usoAtomicInteger();
                case 9 -> escribirDesdeHilos();
                case 10 -> leerSalidaProceso();
            }
        } while (opcion != 0);
    }

    // ! 1. join() permite esperar a que un hilo termine antes de seguir
    // TODO: Crea 2 hilos, espera su finalización con join()
    public static void hiloJoin() {
        // TU CÓDIGO AQUÍ
    }

    // ! 2. interrupt() detiene un hilo de forma controlada
    // TODO: Interrumpe un hilo tras cierto tiempo
    public static void interrumpirHilos() {
        // TU CÓDIGO AQUÍ
    }

    // ! 3. Timer permite ejecutar tareas con retardo o periódicamente
    // TODO: Ejecuta una tarea repetitiva cada 2 segundos
    public static void tareasConTimer() {
        // TU CÓDIGO AQUÍ
    }

    // ! 4. Servidor multicliente: acepta conexiones simultáneas
    // TODO: Usa ServerSocket con hilos para cada cliente
    public static void servidorMulticliente() {
        // TU CÓDIGO AQUÍ
    }

    // ! 5. stream().parallel() permite procesar colecciones en paralelo
    // TODO: Procesa una lista de números con map y reduce
    public static void streamParalelo() {
        // TU CÓDIGO AQUÍ
    }

    // ! 6. Semaphore: controlar acceso concurrente a recursos limitados
    // TODO: Limita a 2 hilos concurrentes en una tarea crítica
    public static void usoSemaforo() {
        // TU CÓDIGO AQUÍ
    }

    // ! 7. CountDownLatch: espera a que varios hilos terminen
    // TODO: Simula carga de tareas que desbloquean una acción final
    public static void usoCountDownLatch() {
        // TU CÓDIGO AQUÍ
    }

    // ! 8. AtomicInteger: variable compartida sin necesidad de synchronized
    // TODO: Incrementa un contador atómico desde varios hilos
    public static void usoAtomicInteger() {
        // TU CÓDIGO AQUÍ
    }

    // ! 9. Escribir archivos concurrentemente
    // TODO: Cada hilo escribe su nombre en un archivo
    public static void escribirDesdeHilos() {
        // TU CÓDIGO AQUÍ
    }

    // ! 10. Procesos externos con lectura de salida (ej: ping, ipconfig)
    // TODO: Ejecuta un comando y muestra su salida línea por línea
    public static void leerSalidaProceso() {
        // TU CÓDIGO AQUÍ
    }
}
