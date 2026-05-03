import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/**
 * Servidor UDP simple (ECO): recibe datagramas y responde con "ECHO: <mensaje>"
 *
 * Uso:
 *   javac ChatFase2_UDP_Servidor.java
 *   java ChatFase2_UDP_Servidor [puerto]
 */
public class ChatFase2_UDP_Servidor {

    public static void main(String[] args) throws IOException {
        int puerto = 5001;
        if (args != null && args.length > 0) {
            try { puerto = Integer.parseInt(args[0]); } catch (NumberFormatException ignored) {}
        }
        try (DatagramSocket socket = new DatagramSocket(puerto)) {
            System.out.println("📡 Servidor UDP escuchando en puerto " + puerto);
            byte[] buffer = new byte[2048];
            while (true) {
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
                socket.receive(paquete);

                String recibido = new String(paquete.getData(), paquete.getOffset(), paquete.getLength(), StandardCharsets.UTF_8);
                System.out.println("📩 Desde " + paquete.getAddress() + ":" + paquete.getPort() + " -> " + recibido);

                String respuesta = "ECHO: " + recibido;
                byte[] out = respuesta.getBytes(StandardCharsets.UTF_8);
                DatagramPacket eco = new DatagramPacket(out, out.length, paquete.getAddress(), paquete.getPort());
                socket.send(eco);
            }
        }
    }
}
