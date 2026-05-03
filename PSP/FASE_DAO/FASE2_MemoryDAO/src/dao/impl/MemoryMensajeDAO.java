import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Implementación en memoria del MensajeDAO.
 * - Un deque por sala (cola), tamaño máximo configurable.
 * - Cuando se supera el máximo, se expulsan los mensajes más antiguos.
 * - Concurrencia: sincronizamos por deque (lock fino por sala).
 */
public class MemoryMensajeDAO implements MensajeDAO {
    private final ConcurrentMap<String, Deque<Mensaje>> porSala = new ConcurrentHashMap<>();
    private final int maxPorSala;

    public MemoryMensajeDAO(int maxPorSala) { this.maxPorSala = maxPorSala; }

    @Override
    public void guardar(String sala, Mensaje m) throws IOException {
        Deque<Mensaje> dq = porSala.computeIfAbsent(sala, k -> new ArrayDeque<>());
        synchronized (dq) {
            dq.addLast(m);
            while (dq.size() > maxPorSala) dq.pollFirst();
        }
    }

    @Override
    public List<Mensaje> ultimos(String sala, int limit) throws IOException {
        Deque<Mensaje> dq = porSala.getOrDefault(sala, new ArrayDeque<>());
        List<Mensaje> copia;
        synchronized (dq) { copia = new ArrayList<>(dq); }
        int from = Math.max(0, copia.size() - limit);
        return new ArrayList<>(copia.subList(from, copia.size()));
    }
}
