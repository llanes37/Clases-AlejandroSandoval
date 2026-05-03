import java.nio.file.Paths;
import java.util.List;

public class Fase3_Demo {
    public static void main(String[] args) throws Exception {
        MensajeDAO dao = new FileMensajeDAO(Paths.get("src","data"));
        dao.guardar("general", Mensaje.now("carlos", "Persistencia NDJSON"));
        dao.guardar("general", Mensaje.now("carlos", "Sigue tras reinicio"));
        List<Mensaje> ult = dao.ultimos("general", 5);
        System.out.println("Leídos " + ult.size() + " mensajes de 'general'");
        for (Mensaje m : ult) System.out.println(m.ts + " | " + m.user + ": " + m.text);
    }
}
