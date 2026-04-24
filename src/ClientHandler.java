import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.security.PrivateKey;
import java.security.PublicKey;

public class ClientHandler implements Runnable {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private PrivateKey serverPrivateKey;
    private PublicKey serverPublicKey;

    private PublicKey clientPublicKey;
    private String nombreCliente;

    public ClientHandler(Socket socket, PrivateKey priv, PublicKey pub) {
        this.socket = socket;
        this.serverPrivateKey = priv;
        this.serverPublicKey = pub;
    }

    @Override
    public void run() {
        try {
            in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // Recibir nombre del cliente
            nombreCliente = "[" + in.readLine() + "]";
            System.out.println(nombreCliente + " se ha conectado.");

            // Intercambio de claves
            out.println(Utils.publicKeyToBase64(serverPublicKey));
            String clientPubBase64 = in.readLine();
            clientPublicKey = Utils.publicKeyFromBase64(clientPubBase64);

            String encryptedMsg;
            while ((encryptedMsg = in.readLine()) != null) {

                String plain = Utils.decrypt(encryptedMsg, serverPrivateKey);
                System.out.println(nombreCliente + ": " + plain);

                Server.broadcast(nombreCliente + ": " + plain, this);
            }

        } catch (Exception e) {
            System.out.println(nombreCliente + " desconectado.");
        } finally {
            try { socket.close(); } catch (Exception ignored) {}
        }
    }

    public void send(String message) {
        try {
            String encrypted = Utils.encrypt(message, clientPublicKey);
            out.println(encrypted);
        } catch (Exception e) {
            System.out.println("Error enviando mensaje cifrado a " + nombreCliente);
        }
    }
}
