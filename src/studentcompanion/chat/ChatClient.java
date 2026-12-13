package studentcompanion.chat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient {
    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", ChatServer.PORT);
             BufferedReader input = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
             PrintWriter output = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader keyboard = new BufferedReader(
                     new InputStreamReader(System.in))) {

            String message;
            while (true) {
                System.out.print("You: ");
                message = keyboard.readLine();
                if (message == null) {
                    break;
                }

                output.println(message);
                if (message.equalsIgnoreCase("bye")) {
                    break;
                }

                String reply = input.readLine();
                if (reply == null) {
                    break;
                }
                System.out.println("Server: " + reply);
                if (reply.equalsIgnoreCase("bye")) {
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Chat client error: " + e.getMessage());
        }
    }
}
