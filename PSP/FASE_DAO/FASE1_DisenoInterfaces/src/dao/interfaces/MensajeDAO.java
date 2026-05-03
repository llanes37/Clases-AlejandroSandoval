import java.io.IOException;
import java.util.List;

/**
 * CONTRATO DAO
 *
 * Define cómo accede la aplicación a los mensajes sin conocer el detalle
 * de la persistencia (memoria, fichero, base de datos, ...).
 */
public interface MensajeDAO {
    /** Guarda un mensaje en la sala indicada. */
    void guardar(String sala, Mensaje m) throws IOException;

    /** Devuelve los últimos N mensajes de una sala, en orden cronológico. */
    List<Mensaje> ultimos(String sala, int limit) throws IOException;
}
