import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Paths;
import java.util.List;

public class MainProyectoDAO {
    public static void main(String[] args) throws Exception {
        String backend = "memory"; String sala = "general";
        for (String a : args) {
            if (a.startsWith("--backend=")) backend = a.substring("--backend=".length());
            if (a.startsWith("--sala=")) sala = a.substring("--sala=".length());
        }
        MensajeDAO dao = backend.equalsIgnoreCase("file") ? new FileMensajeDAO(Paths.get("src","data")) : new MemoryMensajeDAO(200);
        System.out.println("Backend="+ (dao instanceof MemoryMensajeDAO?"memory":"file") + ", sala="+sala);

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        while (true) {
            System.out.print("comando (send/list/quit)> ");
            String line = br.readLine(); if (line == null) break;
            switch ((line+"").trim().toLowerCase()) {
                case "send":
                    System.out.print("user> "); String u = br.readLine();
                    System.out.print("text> "); String t = br.readLine();
                    dao.guardar(sala, Mensaje.now(u, t));
                    System.out.println("OK guardado\n");
                    break;
                case "list":
                    System.out.print("n ultimos> "); int n = Integer.parseInt(br.readLine());
                    List<Mensaje> ult = dao.ultimos(sala, n);
                    for (Mensaje m : ult) System.out.println(m.time+" | "+m.user+": "+m.text);
                    System.out.println();
                    break;
                case "quit":
                    System.out.println("Saliendo..."); return;
                default:
                    System.out.println("Comandos: send, list, quit\n");
            }
        }
    }
}
