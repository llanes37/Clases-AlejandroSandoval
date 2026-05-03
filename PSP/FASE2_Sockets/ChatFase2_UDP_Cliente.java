import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/**
 * Cliente UDP simple: envía un mensaje y muestra la respuesta
 *
 * Uso:
 *   javac ChatFase2_UDP_Cliente.java
 *   java ChatFase2_UDP_Cliente [host] [puerto] [mensaje]
 */
public class ChatFase2_UDP_Cliente {

    public static void main(String[] args) throws IOException {
        String host = (args.length > 0) ? args[0] : "localhost";
        int puerto = (args.length > 1) ? Integer.parseInt(args[1]) : 5001;
        String mensaje = (args.length > 2) ? args[2] : "Hola UDP";

        try (DatagramSocket socket = new DatagramSocket()) {
            byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);
            DatagramPacket paquete = new DatagramPacket(datos, datos.length, InetAddress.getByName(host), puerto);
            socket.send(paquete);

            byte[] buffer = new byte[2048];
            DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
            socket.receive(respuesta);

            String eco = new String(respuesta.getData(), respuesta.getOffset(), respuesta.getLength(), StandardCharsets.UTF_8);
            System.out.println("🔁 Respuesta: " + eco);
        }
    }
}
