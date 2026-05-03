import java.util.List;

public class Fase2_Demo {
    public static void main(String[] args) throws Exception {
        MensajeDAO dao = new MemoryMensajeDAO(3); // límite 3 mensajes por sala
        dao.guardar("general", Mensaje.now("ana", "1"));
        dao.guardar("general", Mensaje.now("ana", "2"));
        dao.guardar("general", Mensaje.now("ana", "3"));
        dao.guardar("general", Mensaje.now("ana", "4")); // expulsa el primero
        List<Mensaje> ult = dao.ultimos("general", 10);
        System.out.println("Tamaño esperado=3, real=" + ult.size());
        for (Mensaje m : ult) System.out.println(m.time + " | " + m.user + ": " + m.text);
    }
}
