import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * Programa de ejemplo que usa la INTERFAZ (no la implementación).
 * Para compilar, usamos una "stub" mínima que devuelve lista vacía.
 */
public class Fase1_Demo {
    public static void main(String[] args) throws Exception {
        MensajeDAO dao = new MensajeDAO() {
            @Override public void guardar(String sala, Mensaje m) throws IOException { /* no-op */ }
            @Override public List<Mensaje> ultimos(String sala, int limit) { return Collections.emptyList(); }
        };

        dao.guardar("general", Mensaje.now("alice", "Hola DAO!"));
        List<Mensaje> ult = dao.ultimos("general", 10);
        System.out.println("Consulta de ultimos => " + ult.size() + " mensajes");
    }
}
