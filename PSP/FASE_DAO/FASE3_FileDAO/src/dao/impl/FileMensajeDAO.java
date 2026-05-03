import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Implementación simple en fichero NDJSON.
 * - Un archivo por sala: <sala>.jsonl
 * - Escritura: append de una línea JSON por mensaje
 * - Lectura: lee el archivo completo (para 2º DAM es suficiente)
 */
public class FileMensajeDAO implements MensajeDAO {
    private final Path baseDir;
    private final ConcurrentMap<String, Object> locks = new ConcurrentHashMap<>();

    public FileMensajeDAO(Path baseDir) throws IOException {
        this.baseDir = baseDir.toAbsolutePath();
        Files.createDirectories(this.baseDir);
    }

    @Override
    public void guardar(String sala, Mensaje m) throws IOException {
        Object lock = locks.computeIfAbsent(sala, k -> new Object());
        synchronized (lock) {
            Path f = pathFor(sala);
            try (BufferedWriter bw = Files.newBufferedWriter(
                    f, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                bw.write(m.toJson());
                bw.write("\n");
            }
        }
    }

    @Override
    public List<Mensaje> ultimos(String sala, int limit) throws IOException {
        Path f = pathFor(sala);
        List<Mensaje> res = new ArrayList<>();
        if (!Files.exists(f)) return res;
        Object lock = locks.computeIfAbsent(sala, k -> new Object());
        synchronized (lock) {
            for (String line : Files.readAllLines(f, StandardCharsets.UTF_8)) {
                Mensaje m = Mensaje.fromJsonLine(line.trim());
                if (m != null) res.add(m);
            }
        }
        int from = Math.max(0, res.size() - limit);
        return new ArrayList<>(res.subList(from, res.size()));
    }

    private Path pathFor(String sala) {
        String safe = sanitizeNombre(sala) + ".jsonl";
        return baseDir.resolve(safe);
    }

    private static String sanitizeNombre(String s) {
        if (s == null || s.isBlank()) return "default";
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetterOrDigit(c) || c == '.' || c == '-' || c == '_') out.append(c);
            else out.append('_');
        }
        return out.toString();
    }
}
