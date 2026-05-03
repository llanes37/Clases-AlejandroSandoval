import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * FASE 5: Chat TCP Multiusuario con Salas y Concurrencia Avanzada
 *
 * - Servidor TCP con pool de hilos para clientes.
 * - Salas de chat (General por defecto) y mensajes privados.
 * - Comandos: /ayuda, /nombre, /salas, /sala <n>, /usuarios, /privado <u> <m>, /salir
 * - Heartbeat periódico a clientes para detectar desconexiones.
 * - Broadcast filtrado por sala, estructura segura para concurrencia.
 *
 * Uso:
 *   Compilar:   javac ChatFase5_Multiusuario.java
 *   Ejecutar:   java ChatFase5_Multiusuario [puerto]
 *   Conectar:   telnet localhost 5000 (o netcat)
 */
public class ChatFase5_Multiusuario {

    private static final int PUERTO_DEFECTO = 5000;

    // Usuarios conectados por nombre (único)
    private static final Map<String, Cliente> clientesPorNombre = new ConcurrentHashMap<>();

    // Todos los clientes vivos (para iterar y gestionar difusiones)
    private static final Set<Cliente> clientesActivos = Collections.newSetFromMap(new ConcurrentHashMap<Cliente, Boolean>());

    // Salas: nombre -> conjunto de clientes
    private static final Map<String, Set<Cliente>> salas = new ConcurrentHashMap<>();

    // Formateo de tiempo simple
    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("HH:mm:ss");

    // Pool de hilos para clientes + programador para heartbeats
    private static final ExecutorService pool = Executors.newCachedThreadPool();
    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public static void main(String[] args) throws IOException {
        int puerto = PUERTO_DEFECTO;
        if (args != null && args.length > 0) {
            try { puerto = Integer.parseInt(args[0]); } catch (NumberFormatException ignored) {}
        }

        // Crear sala por defecto
        salas.putIfAbsent("General", new CopyOnWriteArraySet<>());

        try (ServerSocket server = new ServerSocket(puerto)) {
            System.out.println("🧵 Servidor Chat Fase 5 escuchando en puerto " + puerto);

            // Heartbeat periódico para mantener vivos a los clientes
            scheduler.scheduleAtFixedRate(ChatFase5_Multiusuario::enviarHeartbeats, 15, 15, TimeUnit.SECONDS);

            while (true) {
                Socket socket = server.accept();
                socket.setSoTimeout(0); // bloqueo normal
                pool.submit(() -> atenderNuevoCliente(socket));
            }
        }
    }

    private static void atenderNuevoCliente(Socket socket) {
        try {
            Cliente cliente = new Cliente(socket);
            clientesActivos.add(cliente);

            // Flujos
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            cliente.in = in;
            cliente.out = out;

            // Bienvenida y login
            out.println("Bienvenido al Chat Fase 5");
            out.println("Introduce tu nombre con: /nombre TU_NOMBRE");
            out.println("Escribe /ayuda para ver comandos");

            // Loop principal
            String linea;
            while ((linea = in.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty()) continue;
                if (linea.startsWith("/")) {
                    if (!procesarComando(cliente, linea)) break; // si devuelve false, salir
                } else {
                    enviarMensajeNormal(cliente, linea);
                }
            }
        } catch (IOException e) {
            // socket caído
        } finally {
            desconectarClientePorSocket(socket);
        }
    }

    // ====== Lógica de comandos ======

    private static boolean procesarComando(Cliente c, String cmd) {
        try {
            String[] partes = cmd.split(" ", 2);
            String base = partes[0].toLowerCase();
            String args = (partes.length > 1) ? partes[1].trim() : "";

            switch (base) {
                case "/ayuda":
                    c.out.println("Comandos disponibles:");
                    c.out.println("/ayuda, /nombre <n>, /salas, /sala <n>, /usuarios, /privado <u> <m>, /salir");
                    return true;
                case "/nombre":
                    if (args.isEmpty()) { c.out.println("Uso: /nombre TU_NOMBRE"); return true; }
                    cambiarNombre(c, args);
                    return true;
                case "/salas":
                    listarSalas(c);
                    return true;
                case "/sala":
                    if (args.isEmpty()) { c.out.println("Uso: /sala NOMBRE"); return true; }
                    unirseSala(c, args);
                    return true;
                case "/usuarios":
                    listarUsuariosSala(c);
                    return true;
                case "/privado":
                    String[] p = args.split(" ", 2);
                    if (p.length < 2) { c.out.println("Uso: /privado <usuario> <mensaje>"); return true; }
                    enviarPrivado(c, p[0], p[1]);
                    return true;
                case "/salir":
                    c.out.println("Hasta pronto!");
                    return false; // cerrar
                default:
                    c.out.println("Comando desconocido: " + base);
                    return true;
            }
        } catch (Exception e) {
            c.out.println("Error procesando comando");
            return true;
        }
    }

    private static void cambiarNombre(Cliente c, String nuevoNombre) {
        if (nuevoNombre.length() < 3 || nuevoNombre.length() > 20) {
            c.out.println("❌ Nombre inválido (3-20)");
            return;
        }
        if (clientesPorNombre.containsKey(nuevoNombre)) {
            c.out.println("❌ Nombre ocupado");
            return;
        }
        String anterior = c.nombre;
        if (anterior != null) clientesPorNombre.remove(anterior);
        c.nombre = nuevoNombre;
        clientesPorNombre.put(nuevoNombre, c);
        // Unirse a General si aún no tiene
        if (c.salaActual == null) unirseSala(c, "General");
        broadcastSala(c.salaActual, "📢 " + c.nombre + " se ha unido a la sala");
        c.out.println("✅ Tu nombre ahora es: " + c.nombre);
    }

    private static void listarSalas(Cliente c) {
        ArrayList<String> nombres = new ArrayList<>(salas.keySet());
        Collections.sort(nombres);
        c.out.println("Salas disponibles:");
        for (String s : nombres) {
            c.out.println(" - " + s + " (" + salas.get(s).size() + " conectado/s)");
        }
    }

    private static void unirseSala(Cliente c, String sala) {
        salas.putIfAbsent(sala, new CopyOnWriteArraySet<>());
        if (c.salaActual != null) {
            Set<Cliente> vieja = salas.get(c.salaActual);
            if (vieja != null) vieja.remove(c);
        }
        c.salaActual = sala;
        salas.get(sala).add(c);
        c.out.println("✅ Te has unido a la sala: " + sala);
    }

    private static void listarUsuariosSala(Cliente c) {
        if (c.salaActual == null) { c.out.println("No estás en ninguna sala"); return; }
        Set<Cliente> set = salas.getOrDefault(c.salaActual, Collections.emptySet());
        c.out.println("Usuarios en sala " + c.salaActual + ":");
        for (Cliente cli : set) {
            c.out.println(" - " + (cli.nombre != null ? cli.nombre : "(sin nombre)"));
        }
    }

    private static void enviarPrivado(Cliente remitente, String destinatario, String mensaje) {
        Cliente dest = clientesPorNombre.get(destinatario);
        if (dest == null) { remitente.out.println("❌ Usuario no encontrado: " + destinatario); return; }
        String hora = TIME_FMT.format(new Date());
        dest.out.println("[" + hora + "] 📩 [PRIVADO] " + remitente.nombre + ": " + mensaje);
        remitente.out.println("✅ Enviado a " + destinatario);
    }

    private static void enviarMensajeNormal(Cliente c, String texto) {
        if (c.nombre == null) { c.out.println("Primero elige un nombre con /nombre"); return; }
        if (c.salaActual == null) { unirseSala(c, "General"); }
        String hora = TIME_FMT.format(new Date());
        String msg = "[" + hora + "] [" + c.nombre + "] " + texto;
        difundirEnSala(c.salaActual, msg, c);
        c.out.println("✅ Mensaje enviado a sala " + c.salaActual);
    }

    private static void difundirEnSala(String sala, String mensaje, Cliente remitente) {
        Set<Cliente> set = salas.getOrDefault(sala, Collections.emptySet());
        for (Cliente cli : set) {
            if (cli != remitente) {
                try { cli.out.println(mensaje); } catch (Exception ignore) {}
            }
        }
    }

    private static void broadcastSala(String sala, String mensaje) {
        Set<Cliente> set = salas.getOrDefault(sala, Collections.emptySet());
        for (Cliente cli : set) {
            try { cli.out.println(mensaje); } catch (Exception ignore) {}
        }
    }

    private static void enviarHeartbeats() {
        for (Cliente c : new ArrayList<>(clientesActivos)) {
            try {
                if (c.out != null) c.out.println("[HEARTBEAT] " + System.currentTimeMillis());
            } catch (Exception e) {
                // Si falla, desconectar
                desconectarCliente(c);
            }
        }
    }

    private static void desconectarClientePorSocket(Socket s) {
        for (Cliente c : new ArrayList<>(clientesActivos)) {
            if (c.socket == s) { desconectarCliente(c); break; }
        }
        try { s.close(); } catch (IOException ignore) {}
    }

    private static void desconectarCliente(Cliente c) {
        clientesActivos.remove(c);
        if (c.nombre != null) clientesPorNombre.remove(c.nombre);
        if (c.salaActual != null) {
            Set<Cliente> set = salas.get(c.salaActual);
            if (set != null) set.remove(c);
            broadcastSala(c.salaActual, "❌ " + (c.nombre != null ? c.nombre : "(alguien)") + " se ha desconectado");
        }
        try { if (c.socket != null && !c.socket.isClosed()) c.socket.close(); } catch (IOException ignore) {}
    }

    // ====== Modelo Cliente ======

    private static class Cliente {
        final Socket socket;
        BufferedReader in;
        PrintWriter out;
        String nombre;
        String salaActual; // ej: General, Java, Python
        Cliente(Socket socket) { this.socket = socket; }
    }
}
