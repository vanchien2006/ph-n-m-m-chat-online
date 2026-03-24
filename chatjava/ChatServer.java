import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {

    static Vector<ClientHandler> clients = new Vector<>();

    public static void main(String[] args) {

        try (ServerSocket serverSocket = new ServerSocket(5000)) {

            System.out.println("Server started...");

            while (true) {
                Socket socket = serverSocket.accept();

                ClientHandler client = new ClientHandler(socket);
                clients.add(client);

                new Thread(client).start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class ClientHandler implements Runnable {

        Socket socket;
        BufferedReader br;
        PrintWriter pw;

        public ClientHandler(Socket socket) throws Exception {
            this.socket = socket;
            br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            pw = new PrintWriter(socket.getOutputStream(), true);
        }

        public void run() {
            try {
                String msg;
                while ((msg = br.readLine()) != null) {

                    for (ClientHandler client : clients) {
                        if (client != this) {
                            client.pw.println(msg);
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Client disconnected");
            } finally {
                try {
                    br.close();
                    pw.close();
                    socket.close();
                } catch (Exception e) {}
            }
        }
    }
}