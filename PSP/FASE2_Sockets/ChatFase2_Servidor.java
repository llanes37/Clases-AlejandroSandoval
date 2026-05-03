/**
 * 🎮 PROYECTO EVOLUTIVO PSP - FASE 2: Servidor TCP
 * ==================================================
 * 
 * 📚 OBJETIVO DE ESTA FASE:
 * Crear un servidor TCP que acepte conexiones de clientes
 * y responda a sus mensajes (modo echo mejorado).
 * 
 * 🎯 CONCEPTOS CLAVE:
 * - ServerSocket: escucha conexiones entrantes en un puerto
 * - Socket: representa una conexion cliente-servidor
 * - BufferedReader: lee texto del socket
 * - PrintWriter: escribe texto al socket
 * - Hilos: uno por cada cliente conectado
 * 
 * 🧠 EVOLUCION DESDE FASE 1:
 * En Fase 1 simulabamos usuarios en la misma consola.
 * Ahora los usuarios son REALES y se conectan por red TCP.
 * 
 * ⚡ COMO EJECUTAR:
 * javac ChatFase2_Servidor.java
 * java ChatFase2_Servidor
 * 
 * 📖 LECTURA RECOMENDADA:
 * Lee el archivo README_Fase2.md antes de empezar
 */

import java.io.*;
import java.net.*;
import java.util.*;

public class ChatFase2_Servidor {
    
    // 📊 VARIABLES ESTATICAS COMPARTIDAS
    // Lista de clientes conectados (sincronizada para concurrencia)
    private static List<ManejadorCliente> clientesConectados = 
        Collections.synchronizedList(new ArrayList<>());
    
    // Contador de clientes para asignar IDs
    private static int contadorClientes = 0;
    
    /**
     * 🚀 METODO MAIN - Inicia el servidor
     * ===================================
     */
    public static void main(String[] args) {
        final int PUERTO = 5000;
        
        System.out.println("╔═══════════════════════════════════════╗");
        System.out.println("║  🎮 SERVIDOR CHAT - FASE 2: TCP     ║");
        System.out.println("║  Esperando conexiones de clientes... ║");
        System.out.println("╚═══════════════════════════════════════╝");
        System.out.println();
        
        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
            System.out.println("✅ Servidor iniciado en puerto " + PUERTO);
            System.out.println("📡 Escuchando conexiones...\n");
            
            // 🔄 BUCLE INFINITO: acepta clientes indefinidamente
            while (true) {
                // ⏳ accept() BLOQUEA hasta que un cliente se conecte
                Socket clienteSocket = serverSocket.accept();
                
                // 🎉 Cliente conectado! Crear hilo para atenderlo
                contadorClientes++;
                System.out.println("🔗 Cliente #" + contadorClientes + 
                                 " conectado desde " + clienteSocket.getInetAddress());
                
                // 🧵 Crear y lanzar hilo manejador
                ManejadorCliente manejador = new ManejadorCliente(
                    clienteSocket, 
                    contadorClientes
                );
                clientesConectados.add(manejador);
                manejador.start();
            }
            
        } catch (IOException e) {
            System.err.println("❌ Error en el servidor: " + e.getMessage());
        }
    }
    
    /**
     * 📢 BROADCAST - Envia mensaje a todos los clientes
     * ==================================================
     * 
     * @param mensaje     - Texto a enviar
     * @param remitente   - Cliente que envio el mensaje (puede ser null)
     */
    public static void broadcast(String mensaje, ManejadorCliente remitente) {
        synchronized (clientesConectados) {
            // Iterar sobre copia para evitar ConcurrentModificationException
            for (ManejadorCliente cliente : new ArrayList<>(clientesConectados)) {
                // No enviar el mensaje al que lo envio
                if (cliente != remitente && cliente.isConectado()) {
                    cliente.enviarMensaje(mensaje);
                }
            }
        }
    }
    
    /**
     * 🗑️ REMOVER CLIENTE - Elimina cliente desconectado
     * =================================================
     */
    public static void removerCliente(ManejadorCliente cliente) {
        clientesConectados.remove(cliente);
        System.out.println("📉 Clientes conectados: " + clientesConectados.size());
    }
    
    
    /**
     * 🧵 CLASE MANEJADOR CLIENTE - Hilo que atiende a un cliente
     * ===========================================================
     * 
     * Cada cliente conectado tiene su propio hilo manejador.
     * Este hilo lee mensajes del cliente y responde.
     */
    static class ManejadorCliente extends Thread {
        
        private Socket socket;
        private int id;
        private String nombreUsuario;
        private PrintWriter salida;
        private BufferedReader entrada;
        private boolean conectado = true;
        
        /**
         * 🏗️ CONSTRUCTOR
         */
        public ManejadorCliente(Socket socket, int id) {
            this.socket = socket;
            this.id = id;
            this.nombreUsuario = "Usuario" + id;
        }
        
        /**
         * ▶️ METODO RUN - Logica principal del hilo
         * =========================================
         */
        @Override
        public void run() {
            try {
                // 📥 Configurar streams de entrada y salida
                entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
                );
                salida = new PrintWriter(socket.getOutputStream(), true);
                
                // 👋 Mensaje de bienvenida
                salida.println("╔═══════════════════════════════════════╗");
                salida.println("║  🎮 BIENVENIDO AL CHAT - FASE 2      ║");
                salida.println("║  Eres el cliente #" + id + "                  ║");
                salida.println("╚═══════════════════════════════════════╝");
                salida.println("Escribe /ayuda para ver comandos");
                salida.println("");
                
                // 📢 Notificar a otros clientes
                broadcast("📢 " + nombreUsuario + " se ha unido al chat", this);
                
                // 🔄 BUCLE: leer mensajes del cliente
                String mensajeCliente;
                while ((mensajeCliente = entrada.readLine()) != null) {
                    
                    System.out.println("📩 [" + nombreUsuario + "]: " + mensajeCliente);
                    
                    // 🎮 PROCESAR COMANDOS ESPECIALES
                    if (mensajeCliente.startsWith("/")) {
                        procesarComando(mensajeCliente);
                    } else {
                        // 📢 Broadcast del mensaje a todos
                        String mensajeFormateado = "[" + nombreUsuario + "]: " + mensajeCliente;
                        broadcast(mensajeFormateado, this);
                        
                        // ✅ Confirmacion al remitente
                        salida.println("✅ Mensaje enviado");
                    }
                }
                
            } catch (IOException e) {
                System.out.println("⚠️ Cliente #" + id + " desconectado");
            } finally {
                desconectar();
            }
        }
        
        /**
         * 🎮 PROCESAR COMANDO - Maneja comandos especiales
         * ================================================
         */
        private void procesarComando(String comando) {
            String[] partes = comando.split(" ", 2);
            String cmd = partes[0].toLowerCase();
            
            switch (cmd) {
                case "/ayuda":
                case "/help":
                    salida.println("╔═══════════════════════════════════════╗");
                    salida.println("║         📖 COMANDOS DISPONIBLES       ║");
                    salida.println("╠═══════════════════════════════════════╣");
                    salida.println("║  /ayuda     - Muestra esta ayuda      ║");
                    salida.println("║  /usuarios  - Lista usuarios activos  ║");
                    salida.println("║  /nombre X  - Cambia tu nombre a X    ║");
                    salida.println("║  /salir     - Desconectar del chat    ║");
                    salida.println("╚═══════════════════════════════════════╝");
                    break;
                    
                case "/usuarios":
                case "/users":
                    salida.println("👥 Usuarios conectados (" + clientesConectados.size() + "):");
                    synchronized (clientesConectados) {
                        for (ManejadorCliente c : clientesConectados) {
                            String yo = (c == this) ? " (tu)" : "";
                            salida.println("  - " + c.nombreUsuario + yo);
                        }
                    }
                    break;
                    
                case "/nombre":
                case "/name":
                    if (partes.length > 1) {
                        String nuevoNombre = partes[1].trim();
                        if (!nuevoNombre.isEmpty() && nuevoNombre.length() <= 20) {
                            String nombreAntiguo = nombreUsuario;
                            nombreUsuario = nuevoNombre;
                            salida.println("✅ Nombre cambiado a: " + nombreUsuario);
                            broadcast("📝 " + nombreAntiguo + " ahora se llama " + nombreUsuario, this);
                        } else {
                            salida.println("❌ Nombre invalido (max 20 caracteres)");
                        }
                    } else {
                        salida.println("❌ Uso: /nombre TuNuevoNombre");
                    }
                    break;
                    
                case "/salir":
                case "/exit":
                case "/quit":
                    salida.println("👋 Desconectando... Adios!");
                    desconectar();
                    break;
                    
                default:
                    salida.println("❌ Comando desconocido. Escribe /ayuda");
            }
        }
        
        /**
         * 📤 ENVIAR MENSAJE - Envia texto al cliente
         * ==========================================
         */
        public void enviarMensaje(String mensaje) {
            if (salida != null && conectado) {
                salida.println(mensaje);
            }
        }
        
        /**
         * ❓ IS CONECTADO - Verifica si el cliente sigue conectado
         * =======================================================
         */
        public boolean isConectado() {
            return conectado;
        }
        
        /**
         * 🔌 DESCONECTAR - Cierra la conexion del cliente
         * ===============================================
         */
        private void desconectar() {
            if (!conectado) return;
            
            conectado = false;
            
            try {
                if (entrada != null) entrada.close();
                if (salida != null) salida.close();
                if (socket != null) socket.close();
            } catch (IOException e) {
                System.err.println("Error cerrando conexion: " + e.getMessage());
            }
            
            // 📢 Notificar desconexion
            broadcast("📢 " + nombreUsuario + " ha salido del chat", this);
            removerCliente(this);
            
            System.out.println("❌ Cliente #" + id + " (" + nombreUsuario + ") desconectado");
        }
    }
}

/*
 * 📊 ANALISIS DE FUNCIONAMIENTO
 * ==============================
 * 
 * 1️⃣ SERVIDOR PRINCIPAL (main):
 *    - Crea ServerSocket en puerto 5000
 *    - Bucle infinito aceptando clientes
 *    - Por cada cliente, crea ManejadorCliente
 * 
 * 2️⃣ MANEJADOR CLIENTE (hilo):
 *    - Lee mensajes del cliente con BufferedReader
 *    - Procesa comandos especiales (/ayuda, /usuarios, etc)
 *    - Hace broadcast de mensajes normales
 *    - Se desconecta limpiamente al cerrar
 * 
 * 3️⃣ BROADCAST:
 *    - Envia mensaje a TODOS los clientes conectados
 *    - Excepto al remitente (opcional)
 *    - Usa lista sincronizada para thread-safety
 * 
 * 4️⃣ COMANDOS ESPECIALES:
 *    /ayuda    - Muestra lista de comandos
 *    /usuarios - Lista clientes conectados
 *    /nombre X - Cambia nombre de usuario
 *    /salir    - Desconecta del chat
 * 
 * 
 * 🎯 EJERCICIOS PROPUESTOS
 * =========================
 * 
 * ✏️ Ejercicio 1: Limitar numero de clientes
 * - Rechazar conexiones si hay mas de 5 clientes
 * - Enviar mensaje "Servidor lleno"
 * 
 * ✏️ Ejercicio 2: Historial de mensajes
 * - Guardar ultimos 10 mensajes en lista
 * - Enviarlos a nuevos clientes al conectarse
 * 
 * ✏️ Ejercicio 3: Mensajes privados
 * - Comando /privado Usuario Mensaje
 * - Enviar solo a ese usuario
 * 
 * ✏️ Ejercicio 4: Timestamp en mensajes
 * - Anadir hora a cada mensaje
 * - Formato: [14:32:15] [Usuario]: Mensaje
 * 
 * ✏️ Ejercicio 5: Sistema de salas
 * - Comando /sala NombreSala
 * - Mensajes solo visibles en misma sala
 * 
 * 
 * 🔗 CONEXION CON FASE 3
 * ======================
 * 
 * En Fase 3 convertiremos este servidor TCP en una API REST
 * accesible via HTTP, permitiendo enviar mensajes con POST
 * y listarlos con GET desde cualquier cliente HTTP.
 * 
 * 
 * 💡 CONCEPTOS PARA MEMORIZAR
 * ===========================
 * 
 * ServerSocket.accept()    → Espera conexion (bloqueante)
 * Socket                   → Representa conexion cliente
 * BufferedReader           → Lee texto del socket
 * PrintWriter              → Escribe texto al socket
 * Collections.synchronizedList → Lista thread-safe
 * 
 * 
 * 🎓 FELICIDADES!
 * ===============
 * 
 * Has creado un servidor TCP multicliente funcional.
 * Ahora estas listo para crear el cliente en el siguiente archivo.
 * 
 * 📂 Siguiente: ChatFase2_Cliente.java
 */
