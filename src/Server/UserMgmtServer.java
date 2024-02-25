package Server;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class UserMgmtServer {
//
//    private static final int PORT = 8888;
    private static final String USERS_FOLDER = "LoginInfo/";
    private static final String[] ALLOWED_EMAIL_DOMAINS = { "gmail.com", "yahoo.com", "hotmail.com", "aol.com",
            "msn.com", "slu.edu.ph" };

//      transfered this to server runner
//    public static void main(String[] args) {
//        startServer();
//    }
//
//    private static void startServer() {
//        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
//            System.out.println("Server listening on port " + PORT);
//
//            while (true) {
//                Socket clientSocket = serverSocket.accept();
//                new Thread(() -> handleClient(clientSocket)).start();
//            }
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }

    static void handleClient(Socket clientSocket) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter writer = new PrintWriter(clientSocket.getOutputStream(), true)) {
            String request = reader.readLine();
            if (request != null) {
                if (request.startsWith("LOGIN")) {
                    handleLogin(writer, request.substring(6));
                } else if (request.startsWith("CREATE_ACCOUNT")) {
                    handleCreateAccount(writer, request.substring(15));
                } else if (request.startsWith("CREATEPROJECT")) {
                    ProjectManager.handleProject(writer, request.substring(13));
                } else if (request.startsWith("DELETE")) {
                    ProjectManager.handleDeletion(writer, request.substring(6));
                } else {
                    writer.println("Invalid request");
                }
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
        String name = parts[1];
        String username = parts[2];
        String password = parts[3];

        String createAccountResult = createAccount(username, password, email, name);
        writer.println(createAccountResult);
    }

    private static String verifyLogin(String email, String password) {
        try {
            if (isValidEmail(email)) {
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                DocumentBuilder builder = factory.newDocumentBuilder();

                File usersFile = new File(USERS_FOLDER + "users.xml");

                if (usersFile.exists()) {
                    Document document = builder.parse(usersFile);
                    NodeList userList = document.getElementsByTagName("user");

                    for (int i = 0; i < userList.getLength(); i++) {
                        Element userElement = (Element) userList.item(i);

                        String storedEmail = userElement.getAttribute("email");
                        String storedPassword = userElement.getAttribute("password");

                        if (storedEmail.equalsIgnoreCase(email)) {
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

    private static String createAccount(String username, String password, String email, String name) {
        try {
            File usersFile = new File(USERS_FOLDER + "users.xml");

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            Document document;
            Element root;

            if (usersFile.exists()) {
                document = builder.parse(usersFile);
                root = document.getDocumentElement();
            } else {
                document = builder.newDocument();
                root = document.createElement("users");
                document.appendChild(root);
            }

            Element user = document.createElement("user");
            user.setAttribute("email", email);
            user.setAttribute("name", name);
            user.setAttribute("username", username);
            user.setAttribute("password", password);

            root.appendChild(user);

            // Update the XML file
            try (OutputStream outputStream = new FileOutputStream(usersFile)) {
                TransformerFactory transformerFactory = TransformerFactory.newInstance();
                Transformer transformer = transformerFactory.newTransformer();

                // Enable indentation for proper formatting
                transformer.setOutputProperty(OutputKeys.INDENT, "yes");
                transformer.transform(new DOMSource(document), new StreamResult(outputStream));
            }

            return "ACCOUNT_CREATED";

        } catch (Exception e) {
            e.printStackTrace();
            return "INVALID_INPUT";
        }
    }
}

// main listener for client connections