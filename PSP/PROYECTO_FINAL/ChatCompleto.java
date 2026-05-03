import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;

/**
 * PROYECTO FINAL: Sistema de Chat Completo (TCP + API REST + Persistencia por sala)
 *
 * Características:
 * - Servidor TCP multiusuario con salas, privados y comandos básicos.
 * - API REST para estado, usuarios, salas y lectura de historial.
 * - Persistencia por sala en archivos NDJSON (uno por sala).
 * - Concurrencia con ExecutorService y estructuras thread-safe.
 *
 * Ejecución:
 *   javac ChatCompleto.java
 *   java ChatCompleto [puertoTcp] [puertoHttp]
 */
public class ChatCompleto {

    // Puertos por defecto
    private static final int TCP_PORT_DEF = 5001;
    private static final int HTTP_PORT_DEF = 8082;

    // Persistencia
    private static final Path DIR_SALAS = Paths.get("salas");

    // Estado compartido
    private static final Map<String, Set<Cliente>> salas = new ConcurrentHashMap<>(); // sala -> clientes
    private static final Map<String, Cliente> porNombre = new ConcurrentHashMap<>();  // nombre -> cliente
    private static final Set<Cliente> activos = Collections.newSetFromMap(new ConcurrentHashMap<Cliente, Boolean>());

    // Pools
    private static final ExecutorService pool = Executors.newCachedThreadPool();
    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    // Formatters
    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("HH:mm:ss");
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

    public static void main(String[] args) throws Exception {
        int tcpPort = (args != null && args.length > 0) ? parseInt(args[0], TCP_PORT_DEF) : TCP_PORT_DEF;
        int httpPort = (args != null && args.length > 1) ? parseInt(args[1], HTTP_PORT_DEF) : HTTP_PORT_DEF;

        if (!Files.exists(DIR_SALAS)) Files.createDirectories(DIR_SALAS);
        salas.putIfAbsent("General", new CopyOnWriteArraySet<>());

        // Iniciar servidor TCP
        pool.submit(() -> servidorTcp(tcpPort));

        // Iniciar API REST
        servidorHttp(httpPort);
    }

    // ====== Servidor TCP ======

    private static void servidorTcp(int puerto) {
        try (ServerSocket srv = new ServerSocket(puerto)) {
            System.out.println("🔗 TCP Chat escuchando en puerto " + puerto);
            scheduler.scheduleAtFixedRate(ChatCompleto::heartbeatTcp, 20, 20, TimeUnit.SECONDS);
            while (true) {
                Socket s = srv.accept();
                pool.submit(() -> atenderClienteTcp(s));
            }
        } catch (IOException e) {
            System.err.println("Error TCP: " + e.getMessage());
        }
    }

    private static void heartbeatTcp() {
        for (Cliente c : new ArrayList<>(activos)) {
            try { if (c.out != null) c.out.println("[HEARTBEAT] " + System.currentTimeMillis()); }
            catch (Exception ignored) {}
        }
    }

    private static void atenderClienteTcp(Socket socket) {
        Cliente c = new Cliente(socket);
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)) {
            c.in = in; c.out = out; activos.add(c);
            out.println("Bienvenido al Chat Completo");
            out.println("/nombre <n> para establecer nombre, /ayuda para ayuda");

            String linea;
            while ((linea = in.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty()) continue;
                if (linea.startsWith("/")) {
                    if (!cmdTcp(c, linea)) break;
                } else {
                    enviarMensajeSala(c, linea);
                }
            }
        } catch (IOException e) {
            // silencio
        } finally {
            desconectar(c);
        }
    }

    private static boolean cmdTcp(Cliente c, String cmd) {
        String[] partes = cmd.split(" ", 2);
        String base = partes[0].toLowerCase();
        String args = (partes.length > 1) ? partes[1].trim() : "";
        switch (base) {
            case "/ayuda":
                c.out.println("/ayuda, /nombre <n>, /salas, /sala <n>, /usuarios, /privado <u> <m>, /historial <n>, /salir");
                return true;
            case "/nombre":
                if (args.isEmpty()) { c.out.println("Uso: /nombre <n>"); return true; }
                if (porNombre.containsKey(args)) { c.out.println("❌ Ya existe ese nombre"); return true; }
                if (c.nombre != null) porNombre.remove(c.nombre);
                c.nombre = args; porNombre.put(c.nombre, c);
                if (c.sala == null) unirseSala(c, "General");
                c.out.println("✅ Hola, " + c.nombre);
                return true;
            case "/salas":
                ArrayList<String> ns = new ArrayList<>(salas.keySet()); Collections.sort(ns);
                c.out.println("Salas: " + String.join(", ", ns));
                return true;
            case "/sala":
                if (args.isEmpty()) { c.out.println("Uso: /sala <n>"); return true; }
                unirseSala(c, args); return true;
            case "/usuarios":
                Set<Cliente> set = salas.getOrDefault(c.sala, Collections.emptySet());
                ArrayList<String> names = new ArrayList<>();
                for (Cliente x : set) names.add(x.nombre != null ? x.nombre : "(sin nombre)");
                c.out.println("Usuarios en " + c.sala + ": " + String.join(", ", names));
                return true;
            case "/privado":
                String[] p = args.split(" ", 2);
                if (p.length < 2) { c.out.println("Uso: /privado <u> <m>"); return true; }
                Cliente d = porNombre.get(p[0]);
                if (d == null) { c.out.println("❌ No encontrado"); return true; }
                d.out.println("📩 [PRIVADO] " + (c.nombre != null ? c.nombre : "(alguien)") + ": " + p[1]);
                c.out.println("✅ Enviado a " + p[0]);
                return true;
            case "/historial":
                int n = parseInt(args, 10);
                List<String> ult = leerUltimosHistorial(c.sala, n);
                c.out.println("📖 Últimos " + n + ":");
                for (String s : ult) c.out.println(s);
                return true;
            case "/salir":
                c.out.println("Adiós!"); return false;
            default:
                c.out.println("Comando desconocido"); return true;
        }
    }

    private static void enviarMensajeSala(Cliente c, String texto) {
        if (c.nombre == null) { c.out.println("Primero /nombre"); return; }
        if (c.sala == null) unirseSala(c, "General");
        String hora = TIME_FMT.format(new Date());
        String msg = "[" + hora + "] [" + c.nombre + "] " + texto;
        for (Cliente x : salas.getOrDefault(c.sala, Collections.emptySet())) {
            if (x != c) try { x.out.println(msg); } catch (Exception ignored) {}
        }
        c.out.println("✅ Enviado a sala " + c.sala);
        guardarSala(c.sala, c.nombre, texto);
    }

    private static void unirseSala(Cliente c, String sala) {
        salas.putIfAbsent(sala, new CopyOnWriteArraySet<>());
        if (c.sala != null) salas.getOrDefault(c.sala, Collections.emptySet()).remove(c);
        c.sala = sala;
        salas.get(sala).add(c);
        for (Cliente x : salas.get(sala)) { try { x.out.println("📢 " + (c.nombre != null ? c.nombre : "(alguien)") + " ha entrado a " + sala); } catch (Exception ignored) {} }
    }

    private static void desconectar(Cliente c) {
        activos.remove(c);
        if (c.nombre != null) porNombre.remove(c.nombre);
        if (c.sala != null) salas.getOrDefault(c.sala, Collections.emptySet()).remove(c);
        try { if (c.socket != null) c.socket.close(); } catch (IOException ignore) {}
    }

    // ====== Persistencia por sala ======

    private static void guardarSala(String sala, String user, String text) {
        try {
            Path f = DIR_SALAS.resolve(sala + ".jsonl");
            String json = "{" +
                    "\"ts\":" + System.currentTimeMillis() + "," +
                    "\"time\":\"" + TS_FMT.format(Instant.now()) + "\"," +
                    "\"user\":\"" + escape(user) + "\"," +
                    "\"text\":\"" + escape(text) + "\"}" + "\n";
            Files.write(f, json.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {}
    }

    private static List<String> leerUltimosHistorial(String sala, int n) {
        ArrayList<String> res = new ArrayList<>();
        try {
            Path f = DIR_SALAS.resolve(sala + ".jsonl");
            if (!Files.exists(f)) return res;
            List<String> all = Files.readAllLines(f, StandardCharsets.UTF_8);
            int start = Math.max(0, all.size() - n);
            for (int i = start; i < all.size(); i++) res.add(all.get(i));
        } catch (IOException ignored) {}
        return res;
    }

    private static String escape(String s) { return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n"); }

    // ====== API REST ======

    private static void servidorHttp(int puerto) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(puerto), 0);
        server.createContext("/status", ex -> {
            cors(ex);
            String json = "{" +
                    "\"ok\":true," +
                    "\"tcpClients\":" + activos.size() + "," +
                    "\"rooms\":" + salas.size() +
                    "}";
            send(ex, 200, json);
        });

        server.createContext("/rooms", ex -> {
            cors(ex);
            if (!ex.getRequestMethod().equalsIgnoreCase("GET")) { send(ex, 405, err("Método no permitido")); return; }
            ArrayList<String> ns = new ArrayList<>(salas.keySet()); Collections.sort(ns);
            StringBuilder sb = new StringBuilder();
            sb.append("{\"ok\":true,\"rooms\":[");
            for (int i=0;i<ns.size();i++) {
                if (i>0) sb.append(',');
                String r = ns.get(i);
                sb.append("{\"name\":\"").append(escape(r)).append("\",\"clients\":").append(salas.get(r).size()).append('}');
            }
            sb.append("]}");
            send(ex, 200, sb.toString());
        });

        server.createContext("/room/messages", ex -> {
            cors(ex);
            if (!ex.getRequestMethod().equalsIgnoreCase("GET")) { send(ex, 405, err("Método no permitido")); return; }
            Map<String,String> q = parseQuery(ex.getRequestURI().getRawQuery());
            String room = q.getOrDefault("room", "General");
            int limit = parseInt(q.getOrDefault("limit", "50"), 50);
            List<String> ult = leerUltimosHistorial(room, limit);
            StringBuilder sb = new StringBuilder();
            sb.append("{\"ok\":true,\"messages\":[");
            for (int i=0;i<ult.size();i++) {
                if (i>0) sb.append(',');
                sb.append(ult.get(i));
            }
            sb.append("]}");
            send(ex, 200, sb.toString());
        });

        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("🌐 API REST Final en puerto " + puerto + " (/status, /rooms, /room/messages)");
    }

    private static void cors(HttpExchange ex) {
        Headers h = ex.getResponseHeaders();
        h.add("Access-Control-Allow-Origin", "*");
        h.add("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
        h.add("Access-Control-Allow-Headers", "Content-Type");
        h.add("Content-Type", "application/json; charset=utf-8");
    }

    private static void send(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private static String err(String msg) { return "{\"ok\":false,\"error\":\"" + escape(msg) + "\"}"; }

    private static Map<String,String> parseQuery(String raw) {
        Map<String,String> m = new HashMap<>(); if (raw==null||raw.isEmpty()) return m;
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=",2);
            String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String v = kv.length>1? URLDecoder.decode(kv[1], StandardCharsets.UTF_8):"";
            m.put(k,v);
        }
        return m;
    }

    private static int parseInt(String s, int def) { try { return Integer.parseInt(s); } catch (Exception e) { return def; } }

    private static class Cliente {
        final Socket socket;
        BufferedReader in; PrintWriter out;
        String nombre; String sala;
        Cliente(Socket s) { this.socket = s; }
    }
}
