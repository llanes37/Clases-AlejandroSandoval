import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Smoke test para la Fase 3.
 *
 * ⚠️ Asegúrate de tener ejecutando ChatFase3_ApiRest en localhost:8080 antes.
 *
 * Uso:
 *   javac Fase3_SmokeTest.java
 *   java Fase3_SmokeTest
 */
public class Fase3_SmokeTest {

    public static void main(String[] args) throws Exception {
        get("http://localhost:8080/status");
        get("http://localhost:8080/login?user=Ana");
        post("http://localhost:8080/send", "user=Ana&msg=Hola%20desde%20test");
        get("http://localhost:8080/messages?limit=5");
        System.out.println("\n✅ Smoke test completado");
    }

    private static void get(String url) throws Exception {
        System.out.println("\nGET " + url);
        HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
        con.setRequestMethod("GET");
        try (BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
            String line; while ((line = br.readLine()) != null) System.out.println(line);
        }
        con.disconnect();
    }

    private static void post(String url, String body) throws Exception {
        System.out.println("\nPOST " + url + " body=" + body);
        HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
        con.setRequestMethod("POST");
        con.setDoOutput(true);
        con.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        try (OutputStream os = con.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }
        try (BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
            String line; while ((line = br.readLine()) != null) System.out.println(line);
        }
        con.disconnect();
    }
}
