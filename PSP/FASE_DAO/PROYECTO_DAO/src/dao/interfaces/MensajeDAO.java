import java.io.IOException;
import java.util.List;

public interface MensajeDAO {
    void guardar(String sala, Mensaje m) throws IOException;
    List<Mensaje> ultimos(String sala, int limit) throws IOException;
}
