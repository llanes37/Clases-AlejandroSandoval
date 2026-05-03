import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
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
 * FASE 3: API REST de Chat (sin dependencias externas)
 * 
 * - Servidor HTTP con HttpServer (JDK) para exponer endpoints REST sencillos
 * - Gestión en memoria de usuarios y mensajes (thread-safe)
 * - Endpoints:
 *   GET  /status                     -> estado del servidor
 *   GET  /login?user=Ana             -> alta/login de usuario
 *   GET  /users                      -> lista de usuarios conectados
 *   GET  /messages?limit=20          -> últimos mensajes (JSON)
 *   POST /send   body: user=Ana&msg=Hola -> enviar mensaje
 * 
 * Pensado para 2º DAM/DAW: simple, claro y extensible.
 */
public class ChatFase3_ApiRest {

    // Puerto por defecto
    private static final int PUERTO_DEFECTO = 8080;

    // Estado del "chat" en memoria (estructuras thread-safe)
    private static final Map<String, Usuario> usuarios = new ConcurrentHashMap<>();
    private static final List<Mensaje> mensajes = new CopyOnWriteArrayList<>();
    private static final long inicio = System.currentTimeMillis();

    public static void main(String[] args) throws IOException {
        int puerto = PUERTO_DEFECTO;
        if (args != null && args.length > 0) {
            try { puerto = Integer.parseInt(args[0]); } catch (NumberFormatException ignored) {}
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(puerto), 0);

        // Rutas
        server.createContext("/status", new StatusHandler());
        server.createContext("/login", new LoginHandler());
        server.createContext("/users", new UsersHandler());
        server.createContext("/messages", new MessagesHandler());
        server.createContext("/send", new SendHandler());

        // Hilo pool para atender peticiones concurrentes
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();

        System.out.println("🚀 API REST del Chat iniciada en puerto " + puerto);
        System.out.println("👉 Endpoints: /status, /login, /users, /messages, /send");
        System.out.println("ℹ️  Ejemplos: ver README_Fase3.md");
    }

    // ====== Handlers ======

    // GET /status -> estado del servidor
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

    // GET /login?user=Ana -> alta/login usuario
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

    // GET /users -> lista de usuarios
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

    // GET /messages?limit=20&sinceMs=... -> últimos mensajes
    static class MessagesHandler implements HttpHandler {
        @Override public void handle(HttpExchange ex) throws IOException {
            allowCORS(ex);
            if (!ex.getRequestMethod().equalsIgnoreCase("GET")) { sendMethodNotAllowed(ex); return; }
            Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
            int limit = clampInt(q.get("limit"), 1, 200, 20);
            long sinceMs = parseLong(q.get("sinceMs"), -1L);

            List<Mensaje> filtrados = new ArrayList<>();
            for (Mensaje m : mensajes) {
                if (sinceMs < 0 || m.timestamp >= sinceMs) {
                    filtrados.add(m);
                }
            }
            filtrados.sort(Comparator.comparingLong(m -> m.timestamp));
            if (filtrados.size() > limit) {
                filtrados = filtrados.subList(filtrados.size() - limit, filtrados.size());
            }

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                    .withZone(ZoneId.systemDefault());

            StringBuilder sb = new StringBuilder();
            sb.append("{\"ok\":true,\"messages\":[");
            for (int i = 0; i < filtrados.size(); i++) {
                Mensaje m = filtrados.get(i);
                if (i > 0) sb.append(',');
                sb.append('{')
                  .append("\"ts\":").append(m.timestamp).append(',')
                  .append("\"time\":").append(quote(fmt.format(Instant.ofEpochMilli(m.timestamp)))).append(',')
                  .append("\"user\":").append(quote(m.user)).append(',')
                  .append("\"text\":").append(quote(m.text))
                  .append('}');
            }
            sb.append("]}");
            sendJson(ex, 200, sb.toString());
        }
    }

    // POST /send  (body x-www-form-urlencoded: user=Ana&msg=Hola)
    static class SendHandler implements HttpHandler {
        @Override public void handle(HttpExchange ex) throws IOException {
            allowCORS(ex);
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) { // preflight CORS
                sendNoContent(ex);
                return;
            }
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

            String json = "{" +
                    "\"ok\":true," +
                    "\"stored\":1," +
                    "\"ts\":" + m.timestamp +
                    "}";
            sendJson(ex, 201, json);
        }
    }

    // ====== Modelos ======

    static class Usuario {
        final String name;
        final long connectedAt;
        Usuario(String name) {
            this.name = name;
            this.connectedAt = System.currentTimeMillis();
        }
    }

    static class Mensaje {
        final long timestamp;
        final String user;
        final String text;
        Mensaje(String user, String text) {
            this.timestamp = System.currentTimeMillis();
            this.user = user;
            this.text = text;
        }
    }

    // ====== Utilidades HTTP/JSON ======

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

    // Encapsula valores en JSON string con escape básico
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
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int)c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append('"');
        return sb.toString();
    }

    // Parseo simple de query string o form urlencoded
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

    private static String urlDecode(String s) {
        return URLDecoder.decode(s, StandardCharsets.UTF_8);
    }

    private static int clampInt(String raw, int min, int max, int def) {
        try {
            int v = Integer.parseInt(raw);
            if (v < min) return min; if (v > max) return max; return v;
        } catch (Exception e) { return def; }
    }

    private static long parseLong(String raw, long def) {
        try { return Long.parseLong(raw); } catch (Exception e) { return def; }
    }
}
