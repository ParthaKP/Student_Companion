package studentcompanion.chat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class ChatServer {
    public static final int PORT = 5000;

    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Chat server listening on " + PORT);

            try (Socket socket = server.accept();
                 BufferedReader input = new BufferedReader(
                         new InputStreamReader(socket.getInputStream()));
                 PrintWriter output = new PrintWriter(socket.getOutputStream(), true);
                 BufferedReader keyboard = new BufferedReader(
                         new InputStreamReader(System.in))) {

                String message;
                while ((message = input.readLine()) != null) {
                    System.out.println("Student: " + message);
                    if (message.equalsIgnoreCase("bye")) {
                        break;
                    }

                    System.out.print("Reply: ");
                    String reply = keyboard.readLine();
                    if (reply == null) {
                        break;
                    }
                    output.println(reply);
                    if (reply.equalsIgnoreCase("bye")) {
                        break;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Chat server error: " + e.getMessage());
        }
    }
}
