import java.net.ServerSocket;
import java.net.Socket;
import java.security.KeyPair;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Server {

    public static final int PORT = 5000;
    private static List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private static KeyPair serverKeyPair;

    public static void main(String[] args) {
        try {
            serverKeyPair = Utils.generateKeyPair();
            System.out.println("Claves RSA generadas.");

            ServerSocket serverSocket = new ServerSocket(PORT);
            System.out.println("Servidor escuchando en el puerto " + PORT);

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Nuevo cliente conectado: " + socket.getRemoteSocketAddress());

                ClientHandler handler = new ClientHandler(
                        socket,
                        serverKeyPair.getPrivate(),
                        serverKeyPair.getPublic()
                );

                clients.add(handler);

                new Thread(handler).start();
            }

        } catch (Exception e) {
            System.out.println("Error en el servidor: " + e.getMessage());
        }
    }

    public static void broadcast(String message, ClientHandler remitente) {
        for (ClientHandler c : clients) {
            c.send(message);
        }
    }
}
