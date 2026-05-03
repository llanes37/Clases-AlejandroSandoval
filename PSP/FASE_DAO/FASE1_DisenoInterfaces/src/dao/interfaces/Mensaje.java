import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Modelo de dominio del curso DAO.
 * - ts: timestamp en milisegundos (epoch)
 * - time: fecha formateada legible (yyyy-MM-dd HH:mm:ss)
 * - user: autor del mensaje
 * - text: contenido del mensaje
 */
public class Mensaje {
    public final long ts;
    public final String time;
    public final String user;
    public final String text;

    private static final DateTimeFormatter TS_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

    public Mensaje(long ts, String time, String user, String text) {
        this.ts = ts; this.time = time; this.user = user; this.text = text;
    }

    /** Crea un mensaje con la hora actual. */
    public static Mensaje now(String user, String text) {
        long now = System.currentTimeMillis();
        String t = TS_FMT.format(Instant.ofEpochMilli(now));
        return new Mensaje(now, t, user, text);
    }

    /** Serializa a JSON simple, sin librerías externas. */
    public String toJson() {
        return "{" +
                "\"ts\":" + ts + "," +
                "\"time\":\"" + esc(time) + "\"," +
                "\"user\":\"" + esc(user) + "\"," +
                "\"text\":\"" + esc(text) + "\"}";
    }

    /** Deserializa una línea JSON (NDJSON). Devuelve null si no puede parsear. */
    public static Mensaje fromJsonLine(String json) {
        try {
            long ts = extractLong(json, "\"ts\"");
            String time = extractString(json, "\"time\"");
            String user = extractString(json, "\"user\"");
            String text = extractString(json, "\"text\"");
            if (time == null || time.isEmpty())
                time = TS_FMT.format(Instant.ofEpochMilli(ts > 0 ? ts : System.currentTimeMillis()));
            return new Mensaje(ts > 0 ? ts : System.currentTimeMillis(), time, user, text);
        } catch (Exception e) {
            return null;
        }
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
    private static long extractLong(String json, String key) {
        int i = json.indexOf(key); if (i < 0) return 0L;
        int colon = json.indexOf(':', i);
        int end = json.indexOf(',', colon); if (end < 0) end = json.indexOf('}', colon);
        return Long.parseLong(json.substring(colon + 1, end).trim());
    }
    private static String extractString(String json, String key) {
        int i = json.indexOf(key); if (i < 0) return "";
        int colon = json.indexOf(':', i);
        int a = json.indexOf('"', colon + 1) + 1;
        int b = json.indexOf('"', a);
        return json.substring(a, b);
    }
}
