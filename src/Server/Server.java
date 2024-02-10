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
    private static final String USERS_FOLDER = "LoginInfo/";
    private static final String[] ALLOWED_EMAIL_DOMAINS = { "gmail.com", "yahoo.com", "hotmail.com", "aol.com",
            "msn.com", "slu.edu.ph" };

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

        String loginResult = verifyLogin(emailOrUsername, password);
        writer.println(loginResult);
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

    private static String verifyLogin(String emailOrUsername, String password) {
        try {
            if (isValidEmail(emailOrUsername)) {
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                DocumentBuilder builder = factory.newDocumentBuilder();

                File usersFile = new File(USERS_FOLDER + "users.xml");

                if (usersFile.exists()) {
                    Document document = builder.parse(usersFile);
                    NodeList userList = document.getElementsByTagName("user");

                    for (int i = 0; i < userList.getLength(); i++) {
                        Element userElement = (Element) userList.item(i);

                        String storedEmail = userElement.getAttribute("email");
                        String storedUsername = userElement.getAttribute("username");
                        String storedPassword = userElement.getAttribute("password");

                        if (storedEmail.equalsIgnoreCase(emailOrUsername)
                                || storedUsername.equalsIgnoreCase(emailOrUsername)) {
                            if (storedPassword.equals(password)) {
                                return "LOGIN_SUCCESS";
                            } else {
                                return "LOGIN_FAILED";
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "LOGIN_FAILED";
        }

        return "LOGIN_FAILED";
    }

    private static boolean isValidEmail(String email) {
        for (String allowedDomain : ALLOWED_EMAIL_DOMAINS) {
            if (email.endsWith("@" + allowedDomain)) {
                return true;
            }
        }
        return false;
    }

    private static void createUser(String username, String password, String email, String name) {
        try {
            File usersFolder = new File(USERS_FOLDER);
            if (!usersFolder.exists()) {
                usersFolder.mkdirs(); // Creates the 'users' directory if it doesn't exist
            }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.newDocument();

            Element root = document.createElement("user");
            root.setAttribute("username", username);
            root.setAttribute("password", password);
            root.setAttribute("email", email);
            root.setAttribute("name", name);

            document.appendChild(root);

            // Create the XML file using standard file I/O
            try (OutputStream outputStream = new FileOutputStream(USERS_FOLDER + "/" + username + ".xml")) {
                TransformerFactory transformerFactory = TransformerFactory.newInstance();
                Transformer transformer = transformerFactory.newTransformer();
                transformer.transform(new DOMSource(document), new StreamResult(outputStream));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static boolean userExists(String username) {
        File file = new File(USERS_FOLDER + username + ".xml");
        return file.exists();
    }
}
