import java.nio.file.Paths;

public class Fase4_Demo {
    public static void main(String[] args) throws Exception {
        MensajeDAO dao;
        if (args.length > 0 && args[0].equalsIgnoreCase("file")) {
            // Si se compila también FileMensajeDAO, podemos usarla aquí
            dao = new FileMensajeDAO(Paths.get("data"));
            System.out.println("Usando FileMensajeDAO");
        } else {
            dao = new MemoryMensajeDAO(100);
            System.out.println("Usando MemoryMensajeDAO");
        }
        ChatService service = new ChatService(dao, "general");
        service.enviar("eva", "Hola DI");
        service.enviar("eva", "Cambiando backend sin tocar el servicio");
        for (Mensaje m : service.ultimos(10)) System.out.println(m.time + " | " + m.user + ": " + m.text);
    }
}
