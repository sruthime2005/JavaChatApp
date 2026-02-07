 import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class Client {
    private BufferedReader in;
    private PrintWriter out;
    private JFrame frame = new JFrame("Chat - WhatsApp Style");
    private JTextArea messageArea = new JTextArea(20, 50);
    private JTextField textField = new JTextField(40);
    private String username;

    public Client(String serverAddress) throws IOException {
        Socket socket = new Socket(serverAddress, 12345);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);

        username = JOptionPane.showInputDialog(
            frame,
            "Enter your username:",
            "Login",
            JOptionPane.PLAIN_MESSAGE
        );
        if (username == null || username.trim().isEmpty()) {
            username = "User" + (int)(Math.random() * 1000); 
        }
        out.println(username);

        messageArea.setEditable(false);
        frame.getContentPane().add(new JScrollPane(messageArea), BorderLayout.CENTER);

        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.add(textField, BorderLayout.CENTER);

        JButton sendBtn = new JButton("Send");
        panel.add(sendBtn, BorderLayout.EAST);

        frame.getContentPane().add(panel, BorderLayout.SOUTH);

        textField.addActionListener(e -> sendMessage());
        sendBtn.addActionListener(e -> sendMessage());

        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        // Thread to read messages
        new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    messageArea.append(line + "\n");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    // Replace emoji codes with actual emojis
    private String replaceEmojis(String message) {
        return message
                .replace(":smile:", "😄")
                .replace(":heart:", "❤️")
                .replace(":thumbsup:", "👍")
                .replace(":laugh:", "😂")
                .replace(":sad:", "😢");
    }

    private void sendMessage() {
        String msg = textField.getText();
        if (!msg.isEmpty()) {
            msg = username + ": " + msg;
            out.println(msg);
            textField.setText("");
        }
    }

    public static void main(String[] args) throws Exception {
        String serverAddress = JOptionPane.showInputDialog(
            "Enter Server IP Address (e.g. localhost):");
        new Client(serverAddress);
    }
}
