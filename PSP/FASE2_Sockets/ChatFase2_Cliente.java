/**
 * 🎮 PROYECTO EVOLUTIVO PSP - FASE 2: Cliente TCP
 * ================================================
 * 
 * 📚 OBJETIVO:
 * Crear un cliente TCP que se conecte al servidor
 * y permita enviar/recibir mensajes en tiempo real.
 * 
 * 🎯 CONCEPTOS CLAVE:
 * - Socket: conecta a servidor remoto (IP:puerto)
 * - Scanner: lee entrada del usuario desde consola
 * - Threads: uno para leer del servidor, otro para escribir
 * - Bidireccionalidad: enviar Y recibir simultaneamente
 * 
 * ⚡ COMO EJECUTAR:
 * 1. Primero inicia el servidor: java ChatFase2_Servidor
 * 2. Luego este cliente: java ChatFase2_Cliente
 * 3. Escribe mensajes y presiona Enter para enviar
 * 
 * 💡 PUEDES EJECUTAR MULTIPLES CLIENTES EN PARALELO
 *    para simular un chat real con varios usuarios.
 */

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatFase2_Cliente {
    
    private static final String HOST = "localhost"; // IP del servidor
    private static final int PUERTO = 5000;         // Puerto del servidor
    
    private Socket socket;
    private PrintWriter salida;
    private BufferedReader entrada;
    private Scanner scanner;
    private volatile boolean conectado = false;
    
    /**
     * 🚀 CONSTRUCTOR
     * ==============
     */
    public ChatFase2_Cliente() {
        scanner = new Scanner(System.in);
    }
    
    /**
     * 🔗 CONECTAR - Establece conexion con el servidor
     * ================================================
     */
    public void conectar() {
        try {
            System.out.println("🔄 Conectando a " + HOST + ":" + PUERTO + "...");
            
            // 🔌 Crear socket y conectar
            socket = new Socket(HOST, PUERTO);
            conectado = true;
            
            System.out.println("✅ Conectado al servidor!\n");
            
            // 📥 Configurar streams
            entrada = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );
            salida = new PrintWriter(socket.getOutputStream(), true);
            
            // 🧵 INICIAR HILOS
            // Hilo 1: Leer mensajes del servidor
            Thread hiloLectura = new Thread(new ReceptorMensajes());
            hiloLectura.start();
            
            // Hilo 2: Enviar mensajes al servidor
            Thread hiloEscritura = new Thread(new EmisorMensajes());
            hiloEscritura.start();
            
        } catch (UnknownHostException e) {
            System.err.println("❌ No se pudo encontrar el servidor: " + HOST);
            System.err.println("   Verifica que el nombre sea correcto.");
        } catch (IOException e) {
            System.err.println("❌ Error de conexion: " + e.getMessage());
            System.err.println("   ¿Esta el servidor ejecutandose?");
        }
    }
    
    /**
     * 🔌 DESCONECTAR - Cierra la conexion
     * ===================================
     */
    public void desconectar() {
        conectado = false;
        
        try {
            if (entrada != null) entrada.close();
            if (salida != null) salida.close();
            if (socket != null) socket.close();
            if (scanner != null) scanner.close();
            
            System.out.println("\n👋 Desconectado del servidor. Hasta luego!");
            
        } catch (IOException e) {
            System.err.println("Error cerrando conexion: " + e.getMessage());
        }
        
        System.exit(0);
    }
    
    
    /**
     * 🧵 CLASE RECEPTORA - Hilo que lee mensajes del servidor
     * =======================================================
     * 
     * Este hilo se ejecuta continuamente leyendo mensajes
     * que llegan del servidor y los muestra en consola.
     */
    class ReceptorMensajes implements Runnable {
        @Override
        public void run() {
            try {
                String mensajeServidor;
                
                // 🔄 Bucle infinito: leer mensajes del servidor
                while (conectado && (mensajeServidor = entrada.readLine()) != null) {
                    System.out.println(mensajeServidor);
                }
                
            } catch (IOException e) {
                if (conectado) {
                    System.err.println("\n⚠️ Conexion con el servidor perdida");
                }
            } finally {
                desconectar();
            }
        }
    }
    
    
    /**
     * 🧵 CLASE EMISORA - Hilo que envia mensajes al servidor
     * ======================================================
     * 
     * Este hilo lee lo que el usuario escribe en consola
     * y lo envia al servidor via socket.
     */
    class EmisorMensajes implements Runnable {
        @Override
        public void run() {
            try {
                System.out.println("╔═══════════════════════════════════════╗");
                System.out.println("║  💬 Escribe mensajes para enviar     ║");
                System.out.println("║  📝 Escribe /ayuda para ver comandos ║");
                System.out.println("║  👋 Escribe /salir para desconectar  ║");
                System.out.println("╚═══════════════════════════════════════╝");
                System.out.println();
                
                // 🔄 Bucle infinito: leer entrada del usuario
                while (conectado) {
                    String mensaje = scanner.nextLine();
                    
                    // ✅ Validar que no este vacio
                    if (mensaje.trim().isEmpty()) {
                        continue;
                    }
                    
                    // 📤 Enviar al servidor
                    salida.println(mensaje);
                    
                    // 👋 Si es comando de salida, desconectar
                    if (mensaje.equalsIgnoreCase("/salir") || 
                        mensaje.equalsIgnoreCase("/exit") ||
                        mensaje.equalsIgnoreCase("/quit")) {
                        break;
                    }
                }
                
            } catch (Exception e) {
                if (conectado) {
                    System.err.println("\n❌ Error enviando mensaje: " + e.getMessage());
                }
            } finally {
                desconectar();
            }
        }
    }
    
    
    /**
     * 🚀 METODO MAIN - Punto de entrada
     * ==================================
     */
    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════╗");
        System.out.println("║  🎮 CLIENTE CHAT - FASE 2: TCP       ║");
        System.out.println("║  Conectando al servidor...           ║");
        System.out.println("╚═══════════════════════════════════════╝");
        System.out.println();
        
        ChatFase2_Cliente cliente = new ChatFase2_Cliente();
        cliente.conectar();
    }
}

/*
 * 📊 ANALISIS DE FUNCIONAMIENTO
 * ==============================
 * 
 * 1️⃣ CONEXION INICIAL:
 *    - new Socket(HOST, PUERTO) → Conecta al servidor
 *    - Si falla, muestra error y termina
 *    - Si tiene exito, configura streams
 * 
 * 2️⃣ DOS HILOS SIMULTANEOS:
 *    
 *    🧵 HILO RECEPTOR (ReceptorMensajes):
 *    - Lee continuamente del BufferedReader
 *    - Muestra mensajes del servidor en consola
 *    - Se detiene si se pierde conexion
 *    
 *    🧵 HILO EMISOR (EmisorMensajes):
 *    - Lee entrada del usuario con Scanner
 *    - Envia cada linea al servidor con PrintWriter
 *    - Se detiene si usuario escribe /salir
 * 
 * 3️⃣ FLUJO DE MENSAJES:
 *    Usuario escribe → EmisorMensajes → Socket → Servidor
 *    Servidor responde → Socket → ReceptorMensajes → Consola
 * 
 * 4️⃣ DESCONEXION:
 *    - Usuario escribe /salir
 *    - O servidor cierra conexion
 *    - Ambos hilos detectan y llaman desconectar()
 * 
 * 
 * 🎯 ¿POR QUE DOS HILOS?
 * ======================
 * 
 * Sin hilos separados:
 * - Si esperamos entrada del usuario, no podemos recibir mensajes
 * - Si esperamos mensajes del servidor, no podemos escribir
 * - Resultado: bloqueante y no funcional
 * 
 * Con dos hilos:
 * - Podemos ESCRIBIR y RECIBIR simultaneamente
 * - Es como tener dos personas: una escucha, otra habla
 * - Resultado: chat en tiempo real fluido
 * 
 * 
 * 🔬 EXPERIMENTO SUGERIDO
 * =======================
 * 
 * 1. Inicia el servidor: java ChatFase2_Servidor
 * 2. Abre 3 terminales y ejecuta este cliente en cada una
 * 3. Escribe mensajes desde cualquiera
 * 4. Observa como TODOS los clientes los reciben
 * 5. Prueba comandos: /usuarios, /nombre, /ayuda
 * 
 * 
 * 💡 CONCEPTOS PARA MEMORIZAR
 * ===========================
 * 
 * Socket(host, puerto)     → Conecta a servidor remoto
 * socket.getInputStream()  → Stream para recibir datos
 * socket.getOutputStream() → Stream para enviar datos
 * volatile boolean         → Variable compartida entre hilos
 * Thread.start()           → Inicia hilo en paralelo
 * 
 * 
 * ⚠️ POSIBLES ERRORES
 * ===================
 * 
 * 1. "Connection refused"
 *    → El servidor no esta ejecutandose
 *    → Inicia primero ChatFase2_Servidor.java
 * 
 * 2. "UnknownHostException"
 *    → El HOST es incorrecto
 *    → Verifica que sea "localhost" o IP valida
 * 
 * 3. "Socket closed"
 *    → La conexion se cerro inesperadamente
 *    → Verifica que el servidor siga activo
 * 
 * 
 * 🎯 EJERCICIOS PROPUESTOS
 * =========================
 * 
 * ✏️ Ejercicio 1: Reconexion automatica
 * - Si se pierde conexion, intentar reconectar cada 5s
 * - Mostrar "Reintentando..." en consola
 * 
 * ✏️ Ejercicio 2: Colores en consola
 * - Usar codigos ANSI para colorear mensajes
 * - Tus mensajes en azul, otros en verde
 * 
 * ✏️ Ejercicio 3: Validacion de mensajes
 * - No permitir mensajes vacios o solo espacios
 * - Limitar longitud maxima a 200 caracteres
 * 
 * ✏️ Ejercicio 4: Historial local
 * - Guardar ultimos 20 mensajes en lista
 * - Comando /historial para mostrarlos
 * 
 * ✏️ Ejercicio 5: Indicador de escritura
 * - Detectar cuando otro usuario esta escribiendo
 * - Mostrar "Usuario X esta escribiendo..."
 * 
 * 
 * 🔗 CONEXION CON FASE 3
 * ======================
 * 
 * En Fase 3 reemplazaremos este cliente TCP por peticiones
 * HTTP REST, permitiendo usar herramientas como Thunder Client,
 * Postman o curl para interactuar con el chat.
 * 
 * 
 * 🎓 FELICIDADES!
 * ===============
 * 
 * Ahora tienes un sistema cliente-servidor funcional.
 * Has aprendido:
 * - Sockets TCP bidireccionales
 * - Programacion multihilo
 * - Comunicacion en tiempo real
 * 
 * 📂 Siguiente: ChatFase2_ClienteServidor.java (version integrada)
 */
