import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class MemoryMensajeDAO implements MensajeDAO {
    private final ConcurrentMap<String, Deque<Mensaje>> porSala = new ConcurrentHashMap<>();
    private final int maxPorSala;
    public MemoryMensajeDAO(int maxPorSala){this.maxPorSala=maxPorSala;}
    @Override public void guardar(String sala, Mensaje m) throws IOException { Deque<Mensaje> dq=porSala.computeIfAbsent(sala,k->new ArrayDeque<>()); synchronized(dq){ dq.addLast(m); while(dq.size()>maxPorSala) dq.pollFirst(); } }
    @Override public List<Mensaje> ultimos(String sala, int limit) throws IOException { Deque<Mensaje> dq=porSala.getOrDefault(sala,new ArrayDeque<>()); List<Mensaje> tmp; synchronized(dq){ tmp=new ArrayList<>(dq);} int from=Math.max(0,tmp.size()-limit); return new ArrayList<>(tmp.subList(from,tmp.size())); }
}
