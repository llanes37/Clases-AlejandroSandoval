/**
 * 🎮 PROYECTO EVOLUTIVO PSP - FASE 2: Cliente-Servidor Integrado
 * ===============================================================
 * 
 * 📚 OBJETIVO:
 * Archivo combinado que permite ejecutar servidor O cliente
 * desde un solo programa con menu de seleccion.
 * 
 * 💡 VENTAJAS DE ESTA VERSION:
 * - Solo necesitas compilar UN archivo
 * - Facil para probar ambos componentes
 * - Ideal para demos y presentaciones
 * - Perfecto para aprender sin complicaciones
 * 
 * ⚡ COMO EJECUTAR:
 * javac ChatFase2_ClienteServidor.java
 * java ChatFase2_ClienteServidor
 * 
 * Luego elige:
 * 1 → Ejecutar como SERVIDOR
 * 2 → Ejecutar como CLIENTE
 * 
 * 🎯 PARA PROBAR EL CHAT:
 * 1. Abre una terminal y ejecuta el programa como servidor (opcion 1)
 * 2. Abre 2-3 terminales mas y ejecuta como cliente (opcion 2)
 * 3. Escribe mensajes desde cualquier cliente
 * 4. Observa como todos los clientes los reciben
 */

import java.io.*;
import java.net.*;
import java.util.*;

public class ChatFase2_ClienteServidor {
    
    /**
     * 🚀 METODO MAIN - Menu principal
     * ================================
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("╔═══════════════════════════════════════╗");
        System.out.println("║  🎮 CHAT FASE 2: CLIENTE-SERVIDOR   ║");
        System.out.println("╚═══════════════════════════════════════╝");
        System.out.println();
        System.out.println("¿Que deseas ejecutar?");
        System.out.println("  1️⃣  Servidor (espera conexiones)");
        System.out.println("  2️⃣  Cliente (conecta a servidor)");
        System.out.println();
        System.out.print("Selecciona opcion (1 o 2): ");
        
        String opcion = scanner.nextLine();
        
        switch (opcion) {
            case "1":
                System.out.println("\n🚀 Iniciando SERVIDOR...\n");
                ServidorChat.iniciar();
                break;
                
            case "2":
                System.out.println("\n🚀 Iniciando CLIENTE...\n");
                ClienteChat.iniciar();
                break;
                
            default:
                System.out.println("\n❌ Opcion invalida. Ejecuta el programa de nuevo.");
        }
    }
    
    
    // ═══════════════════════════════════════════════════════════════
    // 🖥️ CLASE SERVIDOR CHAT
    // ═══════════════════════════════════════════════════════════════
    
    static class ServidorChat {
        
        private static final int PUERTO = 5000;
        private static List<ManejadorCliente> clientesConectados = 
            Collections.synchronizedList(new ArrayList<>());
        private static int contadorClientes = 0;
        
        /**
         * 🚀 INICIAR - Arranca el servidor
         */
        public static void iniciar() {
            System.out.println("╔═══════════════════════════════════════╗");
            System.out.println("║  🖥️  MODO SERVIDOR ACTIVADO         ║");
            System.out.println("║  Esperando conexiones...             ║");
            System.out.println("╚═══════════════════════════════════════╝");
            System.out.println();
            
            try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
                System.out.println("✅ Servidor escuchando en puerto " + PUERTO);
                System.out.println("📡 Los clientes pueden conectarse ahora\n");
                
                while (true) {
                    Socket clienteSocket = serverSocket.accept();
                    contadorClientes++;
                    
                    System.out.println("🔗 Cliente #" + contadorClientes + 
                                     " conectado desde " + clienteSocket.getInetAddress());
                    
                    ManejadorCliente manejador = new ManejadorCliente(
                        clienteSocket, 
                        contadorClientes,
                        clientesConectados
                    );
                    clientesConectados.add(manejador);
                    manejador.start();
                }
                
            } catch (IOException e) {
                System.err.println("❌ Error en el servidor: " + e.getMessage());
            }
        }
        
        /**
         * 📢 BROADCAST - Envia mensaje a todos
         */
        public static void broadcast(String mensaje, ManejadorCliente remitente,
                                    List<ManejadorCliente> clientes) {
            synchronized (clientes) {
                for (ManejadorCliente cliente : new ArrayList<>(clientes)) {
                    if (cliente != remitente && cliente.isConectado()) {
                        cliente.enviarMensaje(mensaje);
                    }
                }
            }
        }
        
        /**
         * 🧵 CLASE MANEJADOR - Hilo para cada cliente
         */
        static class ManejadorCliente extends Thread {
            
            private Socket socket;
            private int id;
            private String nombreUsuario;
            private PrintWriter salida;
            private BufferedReader entrada;
            private boolean conectado = true;
            private List<ManejadorCliente> listaClientes;
            
            public ManejadorCliente(Socket socket, int id, 
                                   List<ManejadorCliente> listaClientes) {
                this.socket = socket;
                this.id = id;
                this.nombreUsuario = "Usuario" + id;
                this.listaClientes = listaClientes;
            }
            
            @Override
            public void run() {
                try {
                    entrada = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                    );
                    salida = new PrintWriter(socket.getOutputStream(), true);
                    
                    salida.println("╔═══════════════════════════════════════╗");
                    salida.println("║  🎮 BIENVENIDO AL CHAT               ║");
                    salida.println("║  Eres: " + nombreUsuario + "                    ║");
                    salida.println("╚═══════════════════════════════════════╝");
                    salida.println("Comandos: /ayuda /usuarios /nombre /salir\n");
                    
                    broadcast("📢 " + nombreUsuario + " se ha unido", this, listaClientes);
                    
                    String mensajeCliente;
                    while ((mensajeCliente = entrada.readLine()) != null) {
                        System.out.println("📩 [" + nombreUsuario + "]: " + mensajeCliente);
                        
                        if (mensajeCliente.startsWith("/")) {
                            procesarComando(mensajeCliente);
                        } else {
                            String mensajeFormateado = "[" + nombreUsuario + "]: " + mensajeCliente;
                            broadcast(mensajeFormateado, this, listaClientes);
                            salida.println("✅ Enviado");
                        }
                    }
                    
                } catch (IOException e) {
                    System.out.println("⚠️ Cliente #" + id + " desconectado");
                } finally {
                    desconectar();
                }
            }
            
            private void procesarComando(String comando) {
                String[] partes = comando.split(" ", 2);
                String cmd = partes[0].toLowerCase();
                
                switch (cmd) {
                    case "/ayuda":
                        salida.println("📖 Comandos: /ayuda /usuarios /nombre X /salir");
                        break;
                        
                    case "/usuarios":
                        salida.println("👥 Conectados (" + listaClientes.size() + "):");
                        synchronized (listaClientes) {
                            for (ManejadorCliente c : listaClientes) {
                                String yo = (c == this) ? " (tu)" : "";
                                salida.println("  - " + c.nombreUsuario + yo);
                            }
                        }
                        break;
                        
                    case "/nombre":
                        if (partes.length > 1) {
                            String nuevoNombre = partes[1].trim();
                            if (!nuevoNombre.isEmpty() && nuevoNombre.length() <= 20) {
                                String nombreAntiguo = nombreUsuario;
                                nombreUsuario = nuevoNombre;
                                salida.println("✅ Nombre cambiado a: " + nombreUsuario);
                                broadcast("📝 " + nombreAntiguo + " → " + nombreUsuario, 
                                        this, listaClientes);
                            } else {
                                salida.println("❌ Nombre invalido (max 20 caracteres)");
                            }
                        } else {
                            salida.println("❌ Uso: /nombre TuNuevoNombre");
                        }
                        break;
                        
                    case "/salir":
                        salida.println("👋 Adios!");
                        desconectar();
                        break;
                        
                    default:
                        salida.println("❌ Comando desconocido. /ayuda");
                }
            }
            
            public void enviarMensaje(String mensaje) {
                if (salida != null && conectado) {
                    salida.println(mensaje);
                }
            }
            
            public boolean isConectado() {
                return conectado;
            }
            
            private void desconectar() {
                if (!conectado) return;
                conectado = false;
                
                try {
                    if (entrada != null) entrada.close();
                    if (salida != null) salida.close();
                    if (socket != null) socket.close();
                } catch (IOException e) {
                    System.err.println("Error cerrando: " + e.getMessage());
                }
                
                broadcast("📢 " + nombreUsuario + " se ha ido", this, listaClientes);
                listaClientes.remove(this);
                
                System.out.println("❌ Cliente #" + id + " (" + nombreUsuario + ") desconectado");
            }
        }
    }
    
    
    // ═══════════════════════════════════════════════════════════════
    // 💻 CLASE CLIENTE CHAT
    // ═══════════════════════════════════════════════════════════════
    
    static class ClienteChat {
        
        private static final String HOST = "localhost";
        private static final int PUERTO = 5000;
        
        private Socket socket;
        private PrintWriter salida;
        private BufferedReader entrada;
        private Scanner scanner;
        private volatile boolean conectado = false;
        
        /**
         * 🚀 INICIAR - Conecta al servidor
         */
        public static void iniciar() {
            ClienteChat cliente = new ClienteChat();
            cliente.conectar();
        }
        
        private void conectar() {
            try {
                scanner = new Scanner(System.in);
                
                System.out.println("╔═══════════════════════════════════════╗");
                System.out.println("║  💻 MODO CLIENTE ACTIVADO            ║");
                System.out.println("║  Conectando a servidor...            ║");
                System.out.println("╚═══════════════════════════════════════╝");
                System.out.println();
                System.out.println("🔄 Conectando a " + HOST + ":" + PUERTO + "...");
                
                socket = new Socket(HOST, PUERTO);
                conectado = true;
                
                System.out.println("✅ Conectado al servidor!\n");
                
                entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
                );
                salida = new PrintWriter(socket.getOutputStream(), true);
                
                // Iniciar hilos de lectura y escritura
                Thread hiloLectura = new Thread(new ReceptorMensajes());
                hiloLectura.start();
                
                Thread hiloEscritura = new Thread(new EmisorMensajes());
                hiloEscritura.start();
                
            } catch (UnknownHostException e) {
                System.err.println("❌ Servidor no encontrado: " + HOST);
            } catch (IOException e) {
                System.err.println("❌ Error de conexion: " + e.getMessage());
                System.err.println("   ¿Esta el servidor ejecutandose?");
            }
        }
        
        private void desconectar() {
            conectado = false;
            
            try {
                if (entrada != null) entrada.close();
                if (salida != null) salida.close();
                if (socket != null) socket.close();
                if (scanner != null) scanner.close();
                
                System.out.println("\n👋 Desconectado. Hasta luego!");
                
            } catch (IOException e) {
                System.err.println("Error cerrando: " + e.getMessage());
            }
            
            System.exit(0);
        }
        
        /**
         * 🧵 RECEPTOR - Lee mensajes del servidor
         */
        class ReceptorMensajes implements Runnable {
            @Override
            public void run() {
                try {
                    String mensaje;
                    while (conectado && (mensaje = entrada.readLine()) != null) {
                        System.out.println(mensaje);
                    }
                } catch (IOException e) {
                    if (conectado) {
                        System.err.println("\n⚠️ Conexion perdida");
                    }
                } finally {
                    desconectar();
                }
            }
        }
        
        /**
         * 🧵 EMISOR - Envia mensajes al servidor
         */
        class EmisorMensajes implements Runnable {
            @Override
            public void run() {
                try {
                    System.out.println("╔═══════════════════════════════════════╗");
                    System.out.println("║  💬 Escribe para chatear            ║");
                    System.out.println("║  📝 /ayuda para ver comandos         ║");
                    System.out.println("╚═══════════════════════════════════════╝");
                    System.out.println();
                    
                    while (conectado) {
                        String mensaje = scanner.nextLine();
                        
                        if (mensaje.trim().isEmpty()) {
                            continue;
                        }
                        
                        salida.println(mensaje);
                        
                        if (mensaje.equalsIgnoreCase("/salir") || 
                            mensaje.equalsIgnoreCase("/exit")) {
                            break;
                        }
                    }
                    
                } catch (Exception e) {
                    if (conectado) {
                        System.err.println("\n❌ Error enviando: " + e.getMessage());
                    }
                } finally {
                    desconectar();
                }
            }
        }
    }
}

/*
 * 📊 ESTRUCTURA DEL ARCHIVO
 * =========================
 * 
 * 1️⃣ MAIN:
 *    - Menu de seleccion (servidor o cliente)
 *    - Delega a ServidorChat o ClienteChat
 * 
 * 2️⃣ CLASE ServidorChat:
 *    - Logica completa del servidor
 *    - ManejadorCliente (hilo por cliente)
 *    - Broadcast de mensajes
 * 
 * 3️⃣ CLASE ClienteChat:
 *    - Logica completa del cliente
 *    - ReceptorMensajes (hilo lectura)
 *    - EmisorMensajes (hilo escritura)
 * 
 * 
 * 🎯 VENTAJAS DE ESTA ARQUITECTURA
 * =================================
 * 
 * ✅ UN solo archivo para mantener
 * ✅ Facil de compartir con estudiantes
 * ✅ No hay confusion sobre que ejecutar primero
 * ✅ Menu claro e intuitivo
 * ✅ Codigo organizado en clases estaticas
 * 
 * 
 * 🔬 COMO PROBAR EL SISTEMA COMPLETO
 * ==================================
 * 
 * TERMINAL 1 (Servidor):
 * ```
 * javac ChatFase2_ClienteServidor.java
 * java ChatFase2_ClienteServidor
 * > Selecciona opcion: 1
 * ```
 * 
 * TERMINAL 2 (Cliente Ana):
 * ```
 * java ChatFase2_ClienteServidor
 * > Selecciona opcion: 2
 * > /nombre Ana
 * > Hola a todos!
 * ```
 * 
 * TERMINAL 3 (Cliente Luis):
 * ```
 * java ChatFase2_ClienteServidor
 * > Selecciona opcion: 2
 * > /nombre Luis
 * > Que tal Ana?
 * ```
 * 
 * TERMINAL 4 (Cliente Maria):
 * ```
 * java ChatFase2_ClienteServidor
 * > Selecciona opcion: 2
 * > /nombre Maria
 * > Hola chicos!
 * > /usuarios
 * ```
 * 
 * 
 * 💡 CONCEPTOS APRENDIDOS
 * =======================
 * 
 * ✅ Arquitectura Cliente-Servidor
 * ✅ Sockets TCP bidireccionales
 * ✅ Programacion multihilo
 * ✅ Broadcast de mensajes
 * ✅ Comandos especiales en chat
 * ✅ Manejo de conexiones/desconexiones
 * ✅ Thread-safety con synchronized
 * 
 * 
 * 🎓 FELICIDADES!
 * ===============
 * 
 * Has completado la FASE 2 del proyecto evolutivo.
 * 
 * Ahora sabes crear sistemas cliente-servidor en Java.
 * 
 * 📂 Siguiente: FASE 3 - API REST con HttpServer
 *    Convertiremos este chat en una API REST accesible
 *    via HTTP GET/POST desde cualquier cliente.
 * 
 * 
 * 🚀 RETO FINAL DE FASE 2
 * =======================
 * 
 * Modifica este programa para:
 * 1. Agregar salas de chat (/sala NombreSala)
 * 2. Mensajes privados (/privado Usuario Mensaje)
 * 3. Historial de ultimos 10 mensajes
 * 4. Timestamp en cada mensaje
 * 5. Lista de usuarios por sala
 * 
 * ¡A programar!
 */
