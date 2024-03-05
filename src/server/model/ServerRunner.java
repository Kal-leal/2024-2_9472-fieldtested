package server.model;

import server.managers.ProjectManager;
import server.managers.UserManager;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import javafx.concurrent.Task;

public class ServerRunner {
    @FXML
    private Button serverStart, shutdownServer;
    @FXML
    private Label inorActive, deleteUserlabel;
    @FXML
    private TextField delete;

    private static final int PORT = 8888;
    private ServerSocket serverSocket;

    // Method for activating Server in the UI
    public void Start(ActionEvent event){
        inorActive.setText("Server Active");
        if (serverSocket != null && !serverSocket.isClosed()) {
            updateLabel("Server is Already Active");
        } else {
            Task<Void> task = new Task<>() { // for updating the label when shutting down server
                @Override
                protected Void call() throws Exception {
                    startServer(); // starts server connection
                    return null;
                }
            };
            task.setOnSucceeded(e -> {
                inorActive.setText("Server Stopped");
            });
            new Thread(task).start();
        }
    }

    private void startServer() throws IOException{
        try {serverSocket = new ServerSocket(PORT);
            System.out.println("Server listening on port " + PORT);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(() -> {
                    try {
                        handleClient(clientSocket);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }).start();

            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private static void handleClient(Socket clientSocket) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter writer = new PrintWriter(clientSocket.getOutputStream(), true)) {
            String request = reader.readLine();
            if (request != null) {
                if (request.startsWith("LOGIN")) {
                    UserManager.handleLogin(writer, request.substring(6));
                } else if (request.startsWith("CREATE_ACCOUNT")) {
                    UserManager.handleCreateAccount(writer, request.substring(15));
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

    // Method to stop the server
    public void stopServer(ActionEvent event) {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
                serverStart.setDisable(false); // Enable start button after server is stopped
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void updateLabel(String text) {
        Platform.runLater(() -> inorActive.setText(text));
    }

//    public void deleteUser() {
//    }
//    public void disconnectUser() {
//
//    }
//    public void acceptOrRejectUsers() {
//
//    }

}