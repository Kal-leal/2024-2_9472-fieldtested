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

}
