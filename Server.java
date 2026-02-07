import java.io.*;
import java.net.*;
import java.util.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Server {
    private static final String CHAT_HISTORY_FILE = "chat_history.txt";
    private static final Set<ClientHandler> clientHandlers = new HashSet<>();

    // Timestamp formatter
    private static final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        System.out.println("Server started...");
        try (ServerSocket serverSocket = new ServerSocket(12345)) {
            while (true) {
                Socket client = serverSocket.accept();
                System.out.println("Client connected: " + client);
                ClientHandler handler = new ClientHandler(client);
                clientHandlers.add(handler);
                new Thread(handler).start();

                // Send previous chat history to new client
                sendChatHistoryToClient(handler);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void sendChatHistoryToClient(ClientHandler handler) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(CHAT_HISTORY_FILE), StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                handler.out.println(line);
            }

        } catch (IOException e) {
            // File may not exist yet → ignore
        }
    }

    static class ClientHandler implements Runnable {
        private final Socket socket;
        private PrintWriter out;
        private BufferedReader in;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                // First message should be username
                String username = in.readLine();
                System.out.println(username + " connected");

                String msg;
                while ((msg = in.readLine()) != null) {
                    String timestamp = LocalDateTime.now().format(formatter);
                    String messageWithTimestamp = "[" + timestamp + "] " + msg;

                    appendToChatHistory(messageWithTimestamp);
                    broadcast(messageWithTimestamp);
                }

            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                try {
                    clientHandlers.remove(this);
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        private void appendToChatHistory(String message) {
            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(CHAT_HISTORY_FILE, true), "UTF-8"))) {
                writer.write(message + "\n");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        private void broadcast(String message) {
            for (ClientHandler handler : clientHandlers) {
                handler.out.println(message);
            }
        }
    }
}
