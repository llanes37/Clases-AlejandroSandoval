import java.io.IOException;
import java.util.List;

/**
 * Lógica de negocio simple desacoplada: no sabe si persiste en memoria o en fichero.
 */
public class ChatService {
    private final MensajeDAO dao;
    private final String sala;

    public ChatService(MensajeDAO dao, String sala) { this.dao = dao; this.sala = sala; }

    public void enviar(String user, String text) throws IOException {
        dao.guardar(sala, Mensaje.now(user, text));
    }

    public List<Mensaje> ultimos(int n) throws IOException { return dao.ultimos(sala, n); }
}
