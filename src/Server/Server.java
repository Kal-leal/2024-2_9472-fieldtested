package Server;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import javax.xml.parsers.*;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.*;

public class Server {

    private static final int PORT = 8888;
    private static final String USERS_FOLDER = "users/";
    private static final String[] ALLOWED_EMAIL_DOMAINS = { "gmail.com", "yahoo.com", "outlook.com", "slu.edu.ph" };

    public static void main(String[] args) {
        startServer();
    }

    private static void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server listening on port " + PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(Socket clientSocket) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter writer = new PrintWriter(clientSocket.getOutputStream(), true)) {

            String request = reader.readLine();

            if (request.startsWith("LOGIN")) {
                handleLogin(writer, request.substring(6));
            } else if (request.startsWith("CREATE_ACCOUNT")) {
                handleCreateAccount(writer, request.substring(15));
            } else {
                writer.println("Invalid request");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleLogin(PrintWriter writer, String credentials) {
        String[] parts = credentials.split(",");
        String emailOrUsername = parts[0];
        String password = parts[1];

        if (verifyLogin(emailOrUsername, password)) {
            writer.println("LOGIN_SUCCESS");
        } else {
            writer.println("LOGIN_FAILED");
        }
    }

    private static void handleCreateAccount(PrintWriter writer, String credentials) {
        String[] parts = credentials.split(",");
        String email = parts[0];
        String password = parts[1];
        String name = parts[2];
        String username = parts[3];

        if (isValidEmail(email) && !userExists(username)) {
            createUser(username, name, email, password);
            writer.println("ACCOUNT_CREATED");
        } else {
            writer.println("INVALID_INPUT");
        }
    }
}
