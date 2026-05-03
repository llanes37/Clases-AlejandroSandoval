import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class Mensaje {
    public final long ts; public final String time; public final String user; public final String text;
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());
    public Mensaje(long ts, String time, String user, String text) { this.ts = ts; this.time = time; this.user = user; this.text = text; }
    public static Mensaje now(String user, String text) {
        long now = System.currentTimeMillis(); return new Mensaje(now, TS_FMT.format(Instant.ofEpochMilli(now)), user, text);
    }
    public String toJson() {
        return "{" + "\"ts\":"+ts+"," + "\"time\":\""+time+"\"," + "\"user\":\""+user+"\"," + "\"text\":\""+text+"\"}";
    }
    public static Mensaje fromJsonLine(String json) {
        try {
            long ts = extractLong(json, "\"ts\""); String time = extractString(json, "\"time\""); String user = extractString(json, "\"user\""); String text = extractString(json, "\"text\"");
            return new Mensaje(ts, time, user, text);
        } catch (Exception e) { return null; }
    }
    private static long extractLong(String json, String key){int i=json.indexOf(key);if(i<0)return 0L;int c=json.indexOf(':',i);int e=json.indexOf(',',c);if(e<0)e=json.indexOf('}',c);return Long.parseLong(json.substring(c+1,e).trim());}
    private static String extractString(String json, String key){int i=json.indexOf(key);if(i<0)return"";int c=json.indexOf(':',i);int a=json.indexOf('"',c+1)+1;int b=json.indexOf('"',a);return json.substring(a,b);}    
}
