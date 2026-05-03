/*
 * 🎮 PROYECTO EVOLUTIVO PSP - FASE 1: Chat con Hilos Básicos
 * ============================================================
 * 
 * 📚 OBJETIVO DE ESTA FASE:
 * Crear un simulador de chat en consola donde múltiples usuarios
 * (representados por hilos) envían mensajes simultáneamente.
 * 
 * 🎯 CONCEPTOS CLAVE:
 * - Thread: representa un hilo de ejecución independiente
 * - Runnable: interfaz que define qué hace el hilo
 * - start(): lanza el hilo en paralelo
 * - run(): método que contiene la lógica del hilo
 * - sleep(): pausa el hilo por X milisegundos
 * - join(): espera a que un hilo termine
 * 
 * 🧠 ¿POR QUÉ ES IMPORTANTE?
 * Esta es la base de la concurrencia en Java. Sin hilos, nuestro
 * chat no podría tener múltiples usuarios activos simultáneamente.
 * 
 * ⚡ CÓMO EJECUTAR:
 * javac ChatFase1_ConsolaSimple.java
 * java ChatFase1_ConsolaSimple
 * 
 * 📖 LECTURA RECOMENDADA:
 * Lee el archivo README_Fase1.md antes de empezar
 */

public class ChatFase1_ConsolaSimple {

    /**
     * 👤 CLASE USUARIO - Representa un participante del chat
     * =====================================================
     * 
     * Esta clase extiende Thread, por lo que cada usuario
     * será un hilo independiente capaz de enviar mensajes
     * de forma concurrente (aparentemente simultánea).
     * 
     * 🔍 ¿Por qué extends Thread?
     * - Necesitamos que cada usuario funcione en paralelo
     * - Thread proporciona métodos como start(), run(), sleep()
     * - Es la forma más simple de crear hilos en Java
     */
    static class Usuario extends Thread {
        
        // 📝 Atributos del usuario
        private String nombre;           // Nombre del usuario (ej: "Ana")
        private String[] mensajes;       // Lista de mensajes que enviará
        
        /**
         * 🏗️ CONSTRUCTOR
         * 
         * @param nombre   - Nombre del usuario
         * @param mensajes - Array con los mensajes que enviará
         */
        public Usuario(String nombre, String[] mensajes) {
            this.nombre = nombre;
            this.mensajes = mensajes;
        }
        
        /**
         * ▶️ MÉTODO RUN - Lógica principal del hilo
         * ========================================
         * 
         * Este método se ejecuta cuando llamamos a start().
         * NO llamar directamente run(), siempre usar start().
         * 
         * 🔄 Flujo de ejecución:
         * 1. Recorre todos los mensajes del array
         * 2. Muestra cada mensaje con formato [Nombre] Mensaje
         * 3. Espera 1-2 segundos antes del siguiente mensaje
         * 4. Continúa hasta enviar todos los mensajes
         */
        @Override
        public void run() {
            try {
                // 🔄 Recorrer todos los mensajes
                for (String mensaje : mensajes) {
                    
                    // 📤 Mostrar mensaje en consola con formato
                    System.out.println("[" + nombre + "] " + mensaje);
                    
                    // ⏸️ Pausa de 1-2 segundos (simula escritura)
                    // Math.random() genera número entre 0.0 y 1.0
                    // Lo multiplicamos por 1000 y sumamos 1000
                    // Resultado: pausa entre 1000ms y 2000ms
                    int pausa = 1000 + (int)(Math.random() * 1000);
                    Thread.sleep(pausa);
                    
                    // ℹ️ NOTA: Thread.sleep() puede lanzar InterruptedException
                    // si otro hilo interrumpe a este. Por eso usamos try-catch.
                }
                
                // ✅ Usuario terminó de enviar todos sus mensajes
                System.out.println("[" + nombre + "] ha terminado de escribir");
                
            } catch (InterruptedException e) {
                // ⚠️ Si alguien interrumpe este hilo, mostramos error
                System.err.println("[" + nombre + "] fue interrumpido: " + e.getMessage());
            }
        }
    }

    /**
     * 🚀 MÉTODO MAIN - Punto de entrada del programa
     * ==============================================
     * 
     * Aquí creamos los usuarios (hilos) y los lanzamos.
     * También esperamos a que terminen antes de cerrar.
     */
    public static void main(String[] args) {
        
        System.out.println("╔═══════════════════════════════════════╗");
        System.out.println("║  🎮 CHAT SIMULADO - FASE 1: HILOS   ║");
        System.out.println("║  Observa cómo los mensajes aparecen  ║");
        System.out.println("║  en orden NO secuencial (concurrente)║");
        System.out.println("╚═══════════════════════════════════════╝");
        System.out.println();
        
        // 📝 PASO 1: Definir mensajes de cada usuario
        // ------------------------------------------
        
        // Mensajes de Ana
        String[] mensajesAna = {
            "Hola, ¿cómo están todos?",
            "Qué día tan bonito hoy",
            "¿Alguien quiere café?",
            "Voy a hacer la compra",
            "Hasta luego!"
        };
        
        // Mensajes de Luis
        String[] mensajesLuis = {
            "¡Hola Ana! Muy bien, ¿y tú?",
            "Yo sí quiero café, gracias",
            "¿Viste el partido ayer?",
            "Fue increíble el último gol",
            "¡Nos vemos!"
        };
        
        // Mensajes de María
        String[] mensajesMaria = {
            "Buenos días a todos",
            "Yo también estoy bien, gracias",
            "Yo prefiero té verde",
            "No vi el partido, ¿quién ganó?",
            "Adiós, buen día"
        };
        
        // 🏗️ PASO 2: Crear objetos Usuario (hilos)
        // ----------------------------------------
        Usuario ana = new Usuario("Ana", mensajesAna);
        Usuario luis = new Usuario("Luis", mensajesLuis);
        Usuario maria = new Usuario("María", mensajesMaria);
        
        // ▶️ PASO 3: Lanzar los hilos con start()
        // --------------------------------------
        // ⚠️ IMPORTANTE: Usar start(), NO run()
        // start() → ejecuta en paralelo ✅
        // run()   → ejecuta secuencialmente ❌
        
        System.out.println("🚀 Iniciando conversación...\n");
        
        ana.start();    // Lanza hilo de Ana
        luis.start();   // Lanza hilo de Luis
        maria.start();  // Lanza hilo de María
        
        // 🔍 OBSERVA: Los mensajes aparecerán mezclados
        // porque los 3 hilos se ejecutan concurrentemente
        
        // ⏳ PASO 4: Esperar a que todos terminen
        // --------------------------------------
        // join() bloquea el hilo principal hasta que
        // el hilo llamado termine su ejecución
        
        try {
            ana.join();    // Espera a Ana
            luis.join();   // Espera a Luis
            maria.join();  // Espera a María
            
            // ✅ Cuando llegamos aquí, todos terminaron
            System.out.println("\n╔═══════════════════════════════════════╗");
            System.out.println("║  ✅ Conversación finalizada          ║");
            System.out.println("║  Todos los usuarios terminaron       ║");
            System.out.println("╚═══════════════════════════════════════╝");
            
        } catch (InterruptedException e) {
            System.err.println("❌ Error esperando a los usuarios: " + e.getMessage());
        }
    }
}

/*
 * 📊 ANÁLISIS DE EJECUCIÓN
 * ========================
 * 
 * Cuando ejecutes este programa, observarás:
 * 
 * 1️⃣ Los mensajes NO aparecen en orden secuencial
 *    - No será Ana, luego Luis, luego María
 *    - Será mezclado: Ana, María, Luis, Ana, Luis...
 * 
 * 2️⃣ Hay pausas entre mensajes (1-2 segundos)
 *    - Simula el tiempo que tarda alguien en escribir
 * 
 * 3️⃣ Los 3 usuarios "escriben" simultáneamente
 *    - Esto se llama concurrencia
 * 
 * 4️⃣ El programa NO termina hasta que todos acaben
 *    - Gracias a join()
 * 
 * 
 * 🎯 EJERCICIOS PARA PRACTICAR
 * ============================
 * 
 * ✏️ Ejercicio 1: Añadir un cuarto usuario
 * - Crea mensajes para "Pedro"
 * - Instancia new Usuario("Pedro", mensajesPedro)
 * - Lanza con start() y espera con join()
 * 
 * ✏️ Ejercicio 2: Hacer pausa aleatoria más corta
 * - Cambia la fórmula de Thread.sleep()
 * - Prueba con pausas de 500ms a 1000ms
 * 
 * ✏️ Ejercicio 3: Añadir timestamp a cada mensaje
 * - Usa LocalTime.now() para obtener hora actual
 * - Formato: [14:32:15] [Ana] Mensaje
 * 
 * ✏️ Ejercicio 4: Contador de mensajes
 * - Modifica run() para mostrar número de mensaje
 * - Formato: [Ana #1] Mensaje, [Ana #2] Mensaje...
 * 
 * ✏️ Ejercicio 5: Modo debugging
 * - Añade prints para mostrar cuándo inicia y termina cada hilo
 * - Útil para entender el flujo de ejecución
 * 
 * 
 * 🔗 CONEXIÓN CON LA SIGUIENTE FASE
 * ==================================
 * 
 * En la Fase 2, tomaremos este concepto y lo convertiremos
 * en un chat REAL donde un cliente envía mensajes a un servidor
 * mediante sockets TCP. Los hilos seguirán siendo fundamentales
 * para permitir múltiples conexiones simultáneas.
 * 
 * 
 * 💡 CONCEPTOS PARA MEMORIZAR
 * ===========================
 * 
 * Thread.start()  → Lanza el hilo en paralelo
 * Thread.run()    → Contiene la lógica a ejecutar
 * Thread.sleep()  → Pausa el hilo X milisegundos
 * Thread.join()   → Espera a que termine el hilo
 * Concurrencia    → Múltiples tareas ejecutándose "simultáneamente"
 * 
 * 
 * ❓ PREGUNTAS FRECUENTES
 * =======================
 * 
 * P: ¿Por qué usar Thread.sleep()?
 * R: Para simular tiempo de espera realista (como escribir un mensaje)
 * 
 * P: ¿Qué pasa si no uso join()?
 * R: El main termina antes que los hilos, y puede que no veas todos los mensajes
 * 
 * P: ¿Puedo tener 100 usuarios?
 * R: Sí, pero sería poco eficiente. En Fase 5 veremos ExecutorService
 * 
 * P: ¿Qué es InterruptedException?
 * R: Se lanza si otro hilo interrumpe a este mientras duerme
 * 
 * 
 * 🎓 ¡FELICIDADES!
 * ================
 * Si llegaste hasta aquí y entendiste el código, ¡ya dominas
 * los fundamentos de hilos en Java! Ahora estás listo para
 * la Fase 2 donde usaremos sockets para comunicación real.
 * 
 * 📂 Siguiente: ../FASE2_Sockets/README_Fase2.md
 */
