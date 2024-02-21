package mvc;

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;
import javafx.scene.input.MouseEvent;


import javafx.scene.control.*;
import javafx.stage.StageStyle;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class EntryController extends Application {
    private Stage stage = new Stage();
    private Scene scene;
    private Parent root;

    @FXML
    private TextField entryField, nameField, usernameField, emailField;
    @FXML
    private PasswordField passwordField, confirmPasswordField;
    @FXML
    private Label errorLabel;
    @FXML
    private Button closeButton;

    // Default page when opening
    @Override
    public void start(Stage primaryStage) throws Exception {
        root = FXMLLoader.load(getClass().getResource("Login.fxml"));
        scene = new Scene(root);
        primaryStage.setResizable(false);
        primaryStage.setTitle("WorkEase | Login");
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }
    // Method for changing scenes if certain criteras has met
    public void changeScene(String fxml, Stage stage, String title) throws Exception {
        root = FXMLLoader.load(getClass().getResource(fxml));
        stage.setResizable(false);
        stage.setTitle("WorkEase | " + title);
        stage.setScene(new Scene(root));
        stage.centerOnScreen();
        stage.show();
    }

    // Login portion
    public void login(MouseEvent mouseEvent) throws Exception {

        root = FXMLLoader.load(getClass().getResource("Login.fxml"));
        stage = (Stage)((Node)mouseEvent.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setResizable(false);
        stage.setTitle("WorkEase | Login");
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public void userLogin(ActionEvent event) throws Exception {
//        checkLogin((Stage) ((Node) event.getSource()).getScene().getWindow());
        try (Socket socket = new Socket("localhost", 8888);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            writer.println("LOGIN," + entryField.getText() + "," + passwordField.getText());
            String response = reader.readLine();
            if ("LOGIN_SUCCESS".equals(response)) {
                changeScene("ProjectDashboard.fxml", (Stage) ((Node) event.getSource()).getScene().getWindow(), "Dashboard");
            } else {
                errorLabel.setText("Incorrect credentials, Try again.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void checkLogin(Stage stage) throws Exception {
        // todo: check if both username/email and password matches each other in the xml file
//            if (entryField.getText().equals("user") && passwordField.getText().equals("root")) {
//                changeScene("ProjectDashboard.fxml", stage, "Dashboard");
//            } else if (entryField.getText().isEmpty() || passwordField.getText().isEmpty()) {
//                errorLabel.setText("Incomplete input, Try Again.");
//            } else {
//                errorLabel.setText("Incorrect credentials, Try again.");
//            }
    }

    // Register portion
    public void register(MouseEvent mouseEvent) throws Exception {
        root = FXMLLoader.load(getClass().getResource("Register.fxml"));
        stage = (Stage)((Node)mouseEvent.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setResizable(false);
        stage.setTitle("WorkEase | Register");
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public void userRegister(ActionEvent event) throws Exception {
       checkRegister((Stage) ((Node) event.getSource()).getScene().getWindow());
    }

    private void checkRegister(Stage stage) throws Exception {
        try (Socket socket = new Socket("localhost", 8888);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            if (usernameField.getText().isEmpty() && emailField.getText().isEmpty()
                && passwordField.getText().isEmpty() && confirmPasswordField.getText().isEmpty()) {
                errorLabel.setText("Incomplete input, Try Again.");
            } else if (!passwordField.getText().equals(confirmPasswordField.getText())) {
                errorLabel.setText("Password do not match, Try Again.");
            } else {
                writer.println("CREATE_ACCOUNT,"+ emailField.getText() + ","+nameField.getText() + "," + usernameField.getText() + "," + passwordField.getText()+","+confirmPasswordField.getText());
                String response = reader.readLine();
                if ("CREATE_ACCOUNT,".equals(response)) {
                    try {
                    stage.close(); // CLose the register window
                    FXMLLoader success = new FXMLLoader(getClass().getResource("RegisterConfirmed.fxml"));
                    Parent root1 = success.load();
                    Stage stage1 = new Stage();
                    stage1.initStyle(StageStyle.UNDECORATED);
                    stage1.setTitle("Success");
                    stage1.setScene(new Scene(root1));
                    stage1.show();
                }catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    errorLabel.setText("Incorrect credentials, Try again.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Connection error. Please try again later.");
        }
    }

    public void confirmRegisterClose(ActionEvent actionEvent) throws Exception {
        Stage registerConfirmedStage = (Stage) closeButton.getScene().getWindow();
        registerConfirmedStage.close(); // Close RegisterConfirmed stage

        // Open Login scene
        changeScene("Login.fxml", stage, "Login");
    }

    //Dashboard Portion
    public void projectDashboard(MouseEvent actionEvent) throws Exception {
        root = FXMLLoader.load(getClass().getResource("ProjectDashboard.fxml"));
        stage = (Stage)((Node)actionEvent.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.setTitle("WorkEase | Dashboard");
        stage.setScene(scene);
        stage.show();
    }


    public void createProject(ActionEvent actionEvent) throws Exception {
        changeScene("ProjectCreation.fxml", stage, "Create Project");
    }

    public void createTask(ActionEvent actionEvent) throws Exception {
        changeScene("TaskCreation.fxml", stage, "Create Task");
    }

    public void createPost(MouseEvent actionEvent) throws Exception {
        root = FXMLLoader.load(getClass().getResource("CreatePost.fxml"));
        stage = (Stage)((Node)actionEvent.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.setTitle("WorkEase | Dashboard");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

}