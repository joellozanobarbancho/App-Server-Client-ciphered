import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Scanner;

public class Client {

    public static final String HOST = "localhost";
    public static final int PORT = 5000;

    public static void main(String[] args) {
        try {
            Scanner scanner = new Scanner(System.in);

            // Pedir nombre del cliente
            System.out.print("Introduce tu nombre: ");
            String nombre = scanner.nextLine();

            // 1) Generar claves RSA del cliente
            KeyPair clientKeyPair = Utils.generateKeyPair();
            PrivateKey clientPrivateKey = clientKeyPair.getPrivate();
            PublicKey clientPublicKey  = clientKeyPair.getPublic();

            // 2) Conectar con el servidor
            Socket socket = new Socket(HOST, PORT);
            System.out.println("Conectado al servidor.");

            BufferedReader in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out    = new PrintWriter(socket.getOutputStream(), true);

            // Enviar nombre del cliente
            out.println(nombre);

            // Intercambio de claves
            String serverPubBase64 = in.readLine();
            PublicKey serverPublicKey = Utils.publicKeyFromBase64(serverPubBase64);
            System.out.println("Clave pública del servidor recibida.");

            out.println(Utils.publicKeyToBase64(clientPublicKey));

            Thread listener = new Thread(() -> {
                try {
                    String encrypted;
                    while ((encrypted = in.readLine()) != null) {
                        String plain = Utils.decrypt(encrypted, clientPrivateKey);
                        System.out.println(plain);
                    }
                } catch (Exception e) {
                    System.out.println("Se ha perdido la conexión con el servidor.");
                }
            });

            listener.setDaemon(true);
            listener.start();

            System.out.println("Escriba un mensaje o \"exit\" para salir.");

            while (true) {
                String msg = scanner.nextLine();
                if (msg.equalsIgnoreCase("exit")) break;

                String encrypted = Utils.encrypt(msg, serverPublicKey);
                out.println(encrypted);
            }

            socket.close();

        } catch (Exception e) {
            System.out.println("Error en el cliente: " + e.getMessage());
        }
    }
}
