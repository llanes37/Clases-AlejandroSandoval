import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;

/**
 * FASE 4: API REST + Persistencia de Historial (sin librerías externas)
 *
 * - Extiende la Fase 3 añadiendo persistencia a disco.
 * - Se guarda cada mensaje como una línea JSON (formato JSONL/NDJSON) en historial.jsonl
 * - Al arrancar, carga los últimos N mensajes (por defecto 1000) en memoria.
 * - Nuevos endpoints: GET /history?limit=50
 */
public class ChatFase4_ConHistorial {

    // Configuración
    private static final int PUERTO_DEFECTO = 8081; // distinto a Fase 3 para evitar choque
    private static final String ARCHIVO_HISTORIAL = "historial.jsonl"; // JSON por línea (NDJSON)
    private static final int CARGA_INICIAL_MENSAJES = 1000;

    // Estado en memoria
    private static final Map<String, Usuario> usuarios = new ConcurrentHashMap<>();
    private static final List<Mensaje> mensajes = new CopyOnWriteArrayList<>();
    private static final long inicio = System.currentTimeMillis();

    // Formatter para representar fecha legible
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

    public static void main(String[] args) throws IOException {
        // Carga inicial del historial desde disco
        cargarHistorialInicial(Paths.get(ARCHIVO_HISTORIAL), CARGA_INICIAL_MENSAJES);

        int puerto = PUERTO_DEFECTO;
        if (args != null && args.length > 0) {
            try { puerto = Integer.parseInt(args[0]); } catch (NumberFormatException ignored) {}
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(puerto), 0);

        // Endpoints
        server.createContext("/status", new StatusHandler());
        server.createContext("/login", new LoginHandler());
        server.createContext("/users", new UsersHandler());
        server.createContext("/messages", new MessagesHandler());
        server.createContext("/send", new SendHandler());
        server.createContext("/history", new HistoryFileHandler());

        server.setExecutor(Executors.newCachedThreadPool());
        server.start();

        System.out.println("🗄️  API REST + Persistencia iniciada en puerto " + puerto);
        System.out.println("📄 Historial: " + Paths.get(ARCHIVO_HISTORIAL).toAbsolutePath());
    }

    // ====== Carga/guardado de historial ======

    private static void cargarHistorialInicial(Path archivo, int maxLineas) {
        if (!Files.exists(archivo)) return;
        try {
            // Leer todas las líneas y quedarnos con las últimas maxLineas (si el archivo es grande)
            List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
            int inicio = Math.max(0, lineas.size() - maxLineas);
            for (int i = inicio; i < lineas.size(); i++) {
                String linea = lineas.get(i).trim();
                if (linea.isEmpty()) continue;
                Mensaje m = parseMensajeJsonLine(linea);
                if (m != null) mensajes.add(m);
            }
            System.out.println("✔️  Cargados " + mensajes.size() + " mensajes desde historial");
        } catch (IOException e) {
            System.err.println("No se pudo leer el historial: " + e.getMessage());
        }
    }

    // Guardar mensaje en archivo como JSON por línea
    private static synchronized void guardarMensajeEnHistorial(Mensaje m) {
        String json = mensajeToJson(m) + "\n";
        try (BufferedWriter bw = Files.newBufferedWriter(
                Paths.get(ARCHIVO_HISTORIAL), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND
        )) {
            bw.write(json);
        } catch (IOException e) {
            System.err.println("Error guardando historial: " + e.getMessage());
        }
    }

    // ====== Handlers ======

    static class StatusHandler implements HttpHandler {
        @Override public void handle(HttpExchange ex) throws IOException {
            allowCORS(ex);
            if (!ex.getRequestMethod().equalsIgnoreCase("GET")) { sendMethodNotAllowed(ex); return; }
            long uptime = System.currentTimeMillis() - inicio;
            String json = "{" +
                    "\"ok\":true," +
                    "\"uptimeMs\":" + uptime + "," +
                    "\"users\":" + usuarios.size() + "," +
                    "\"messages\":" + mensajes.size() +
                    "}";
            sendJson(ex, 200, json);
        }
    }

    static class LoginHandler implements HttpHandler {
        @Override public void handle(HttpExchange ex) throws IOException {
            allowCORS(ex);
            if (!ex.getRequestMethod().equalsIgnoreCase("GET")) { sendMethodNotAllowed(ex); return; }
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            String user = q.getOrDefault("user", "").trim();
            if (user.isEmpty()) { sendJsonError(ex, 400, "Parámetro 'user' requerido"); return; }
            Usuario u = usuarios.computeIfAbsent(user, Usuario::new);
            String json = "{" +
                    "\"ok\":true," +
                    "\"user\":" + quote(user) + "," +
                    "\"connectedAt\":" + u.connectedAt +
                    "}";
            sendJson(ex, 200, json);
        }
    }

    static class UsersHandler implements HttpHandler {
        @Override public void handle(HttpExchange ex) throws IOException {
            allowCORS(ex);
            if (!ex.getRequestMethod().equalsIgnoreCase("GET")) { sendMethodNotAllowed(ex); return; }
            List<String> lista = new ArrayList<>(usuarios.keySet());
            Collections.sort(lista, String::compareToIgnoreCase);
            StringBuilder sb = new StringBuilder();
            sb.append("{\"ok\":true,\"users\":[");
            for (int i = 0; i < lista.size(); i++) {
                if (i > 0) sb.append(',');
                String u = lista.get(i);
                sb.append('{')
                  .append("\"name\":").append(quote(u)).append(',')
                  .append("\"connectedAt\":").append(usuarios.get(u).connectedAt)
                  .append('}');
            }
            sb.append("]}");
            sendJson(ex, 200, sb.toString());
        }
    }

    static class MessagesHandler implements HttpHandler {
        @Override public void handle(HttpExchange ex) throws IOException {
            allowCORS(ex);
            if (!ex.getRequestMethod().equalsIgnoreCase("GET")) { sendMethodNotAllowed(ex); return; }
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            int limit = clampInt(q.get("limit"), 1, 500, 30);
            int offset = clampInt(q.get("offset"), 0, 1000000, 0);
            String userFilter = q.getOrDefault("user", "").trim();
            long sinceMs = parseLong(q.get("sinceMs"), -1L);

            List<Mensaje> filtrados = new ArrayList<>();
            for (Mensaje m : mensajes) {
                if ((sinceMs < 0 || m.timestamp >= sinceMs) &&
                    (userFilter.isEmpty() || m.user.equalsIgnoreCase(userFilter))) {
                    filtrados.add(m);
                }
            }
            filtrados.sort(Comparator.comparingLong(m -> m.timestamp));

            int start = Math.min(offset, filtrados.size());
            int end = Math.min(start + limit, filtrados.size());
            List<Mensaje> page = filtrados.subList(start, end);

            String json = mensajesToJson(page);
            sendJson(ex, 200, json);
        }
    }

    static class SendHandler implements HttpHandler {
        @Override public void handle(HttpExchange ex) throws IOException {
            allowCORS(ex);
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) { sendNoContent(ex); return; }
            if (!ex.getRequestMethod().equalsIgnoreCase("POST")) { sendMethodNotAllowed(ex); return; }

            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Map<String, String> form = parseQuery(body);
            String user = form.getOrDefault("user", "").trim();
            String msg  = form.getOrDefault("msg",  "").trim();

            if (user.isEmpty() || msg.isEmpty()) {
                sendJsonError(ex, 400, "Parámetros 'user' y 'msg' requeridos");
                return;
            }
            usuarios.computeIfAbsent(user, Usuario::new); // alta implícita

            Mensaje m = new Mensaje(user, msg);
            mensajes.add(m);
            guardarMensajeEnHistorial(m);

            String json = "{" +
                    "\"ok\":true," +
                    "\"stored\":1," +
                    "\"ts\":" + m.timestamp +
                    "}";
            sendJson(ex, 201, json);
        }
    }

    // Lee directamente del archivo (sin depender de lo cargado en memoria)
    static class HistoryFileHandler implements HttpHandler {
        @Override public void handle(HttpExchange ex) throws IOException {
            allowCORS(ex);
            if (!ex.getRequestMethod().equalsIgnoreCase("GET")) { sendMethodNotAllowed(ex); return; }
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            int limit = clampInt(q.get("limit"), 1, 1000, 50);

            List<Mensaje> ultimos = leerUltimosDesdeArchivo(Paths.get(ARCHIVO_HISTORIAL), limit);
            String json = mensajesToJson(ultimos);
            sendJson(ex, 200, json);
        }
    }

    private static List<Mensaje> leerUltimosDesdeArchivo(Path archivo, int limit) {
        List<Mensaje> res = new ArrayList<>();
        if (!Files.exists(archivo)) return res;
        try (BufferedReader br = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            ArrayList<Mensaje> todos = new ArrayList<>();
            String linea;
            while ((linea = br.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty()) continue;
                Mensaje m = parseMensajeJsonLine(linea);
                if (m != null) todos.add(m);
            }
            int desde = Math.max(0, todos.size() - limit);
            for (int i = desde; i < todos.size(); i++) res.add(todos.get(i));
        } catch (IOException e) {
            System.err.println("Error leyendo historial: " + e.getMessage());
        }
        return res;
    }

    // ====== Modelos ======

    static class Usuario {
        final String name;
        final long connectedAt;
        Usuario(String name) { this.name = name; this.connectedAt = System.currentTimeMillis(); }
    }

    static class Mensaje {
        final long timestamp;
        final String user;
        final String text;
        Mensaje(String user, String text) {
            this(System.currentTimeMillis(), user, text);
        }
        Mensaje(long timestamp, String user, String text) {
            this.timestamp = timestamp;
            this.user = user;
            this.text = text;
        }
    }

    // ====== Utilidades ======

    private static void allowCORS(HttpExchange ex) {
        Headers h = ex.getResponseHeaders();
        h.add("Access-Control-Allow-Origin", "*");
        h.add("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
        h.add("Access-Control-Allow-Headers", "Content-Type");
        h.add("Content-Type", "application/json; charset=utf-8");
    }

    private static void sendJson(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private static void sendJsonError(HttpExchange ex, int status, String message) throws IOException {
        String json = "{" + "\"ok\":false,\"error\":" + quote(message) + "}";
        sendJson(ex, status, json);
    }

    private static void sendMethodNotAllowed(HttpExchange ex) throws IOException {
        sendJsonError(ex, 405, "Método no permitido");
    }

    private static void sendNoContent(HttpExchange ex) throws IOException {
        ex.sendResponseHeaders(204, -1);
        ex.getResponseBody().close();
    }

    // JSON helpers
    private static String quote(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int)c)); else sb.append(c);
            }
        }
        sb.append('"');
        return sb.toString();
    }

    private static String mensajeToJson(Mensaje m) {
        return "{" +
                "\"ts\":" + m.timestamp + "," +
                "\"time\":" + quote(FMT.format(Instant.ofEpochMilli(m.timestamp))) + "," +
                "\"user\":" + quote(m.user) + "," +
                "\"text\":" + quote(m.text) +
                "}";
    }

    private static String mensajesToJson(List<Mensaje> lista) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"ok\":true,\"messages\":[");
        for (int i = 0; i < lista.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(mensajeToJson(lista.get(i)));
        }
        sb.append("]}");
        return sb.toString();
    }

    private static Mensaje parseMensajeJsonLine(String json) {
        // Parser MUY simple para notrequirir librerías: busca campos conocidos.
        try {
            long ts = extractLong(json, "\"ts\"");
            String user = extractString(json, "\"user\"");
            String text = extractString(json, "\"text\"");
            return new Mensaje(ts, user, text);
        } catch (Exception e) {
            // Fallback: parsing manual por índices
            try {
                int uKey = json.indexOf("\"user\":\"");
                int uStart = (uKey >= 0) ? uKey + 8 : -1;
                int uEnd = (uStart >= 0) ? json.indexOf('"', uStart) : -1;
                String u = (uStart >= 0 && uEnd > uStart) ? json.substring(uStart, uEnd) : "";

                int tKey = json.indexOf("\"text\":\"");
                int tStart = (tKey >= 0) ? tKey + 8 : -1;
                int tEnd = (tStart >= 0) ? json.indexOf('"', tStart) : -1;
                String t = (tStart >= 0 && tEnd > tStart) ? json.substring(tStart, tEnd) : "";

                long ts = extractLong(json, "\"ts\"");
                if (ts <= 0) ts = System.currentTimeMillis();
                return new Mensaje(ts, u, t);
            } catch (Exception ignore) {
                return null;
            }
        }
    }

    // Helpers de parsing básico (no robustos para casos complejos)
    private static long extractLong(String json, String key) {
        int i = json.indexOf(key);
        if (i < 0) return 0L;
        int colon = json.indexOf(':', i);
        int end = json.indexOf(',', colon);
        if (end < 0) end = json.indexOf('}', colon);
        return Long.parseLong(json.substring(colon + 1, end).trim());
    }

    private static String extractString(String json, String key) {
        int i = json.indexOf(key);
        if (i < 0) return "";
        int colon = json.indexOf(':', i);
        int firstQuote = json.indexOf('"', colon + 1) + 1;
        int secondQuote = json.indexOf('"', firstQuote);
        return json.substring(firstQuote, secondQuote);
    }

    // Query helpers
    private static Map<String, String> parseQuery(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isEmpty()) return map;
        String[] pares = raw.split("&");
        for (String par : pares) {
            if (par.isEmpty()) continue;
            String[] kv = par.split("=", 2);
            String key = urlDecode(kv[0]);
            String val = kv.length > 1 ? urlDecode(kv[1]) : "";
            map.put(key, val);
        }
        return map;
    }

    private static String urlDecode(String s) { return URLDecoder.decode(s, StandardCharsets.UTF_8); }

    private static int clampInt(String raw, int min, int max, int def) {
        try { int v = Integer.parseInt(raw); if (v < min) return min; if (v > max) return max; return v; }
        catch (Exception e) { return def; }
    }

    private static long parseLong(String raw, long def) { try { return Long.parseLong(raw); } catch (Exception e) { return def; } }
}
