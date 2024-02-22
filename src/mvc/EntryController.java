package mvc;

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.input.MouseEvent;


import javafx.scene.control.*;
import javafx.stage.StageStyle;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class EntryController extends Application {
import java.io.IOException;

public class EntryController extends Application implements EventHandler<ActionEvent> {
    private Stage stage = new Stage();
    private Scene scene;
    private Parent root;

    @FXML
    private TextField entryField, nameField, usernameField, emailField;
    private TextField entryField, usernameField, emailField, taskName, taskDesc;
    @FXML
    private PasswordField passwordField, confirmPasswordField;
    @FXML
    private Label errorLabel;
    @FXML
    private Button loginButton, registerButton, closeButton, createTaskButton, backButton;
    @FXML
    private ChoiceBox<String> roleSelect;
    @FXML
    private RadioButton highestPriority, moderatePriority, lowestPriority;
    @FXML
    private DatePicker deadline;

    // Default page when opening
    @Override
    public void start(Stage primaryStage) throws Exception {
        primaryStage = loadAndShowScene("Login.fxml", "WorkEase | Login");
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();
    }

    private Stage loadAndShowScene(String fxml, String title) throws IOException {
        Parent root = loadFXML(fxml);
        stage.setScene(new Scene(root));
        stage.setTitle(title);
        stage.show();
        return stage;
    }

    private Parent loadFXML(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
        return loader.load();
    }

    // Method for changing scenes if certain criteras has met
    private void changeScene(String fxml, String title) throws IOException {
        stage.close();
        loadAndShowScene(fxml, title);
    }

    @Override
    public void handle(ActionEvent actionEvent) {
        try {
            if (actionEvent.getSource() == loginButton) {
                checkLogin();
            } else if (actionEvent.getSource() == registerButton) {
                Stage registerStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow(); // Get current stage
                checkRegister(registerStage); // Pass stage to register method
            } else if (actionEvent.getSource() == closeButton) {
                Stage currentStage = (Stage) closeButton.getScene().getWindow(); // Get current stage
                currentStage.close();
            } else if (actionEvent.getSource() == createTaskButton) {
                taskCreation();
            } else if (actionEvent.getSource() == backButton) {
                loadAndShowScene("ProjectDashboard.fxml", "Dashboard");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Login window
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

    // Check login credentials
    private void checkLogin() throws Exception {
        // todo: check if both username/email and password matches each other in the xml file
            if (entryField.getText().equals("user") && passwordField.getText().equals("root")) {
                stage.close();
                changeScene("Landing.fxml", "Main");
            } else if (entryField.getText().isEmpty() || passwordField.getText().isEmpty()) {
                errorLabel.setText("Incomplete input, Try Again.");
                entryField.clear();
                passwordField.clear();
            } else {
                errorLabel.setText("Incorrect credentials, Try again.");
                entryField.clear();
                passwordField.clear();
            }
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

    // Display registration success window
    private void showRegisterSuccess(Stage registrationStage) throws IOException {
        Stage successPopup = new Stage();
        successPopup.initStyle(StageStyle.UNDECORATED);
        Parent root = loadFXML("RegisterConfirmed.fxml");
        successPopup.setScene(new Scene(root));

        successPopup.initModality(Modality.APPLICATION_MODAL);
        successPopup.initOwner(registrationStage); // Set registration window as owner

        successPopup.show();
    }

    // Method that gets the current window and closes it
    private void getAndClose(ActionEvent actionEvent) {
        Stage currentStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        currentStage.close();
    }
    // Method overload - mouse event
    private void getAndClose(MouseEvent mouseEvent) {
        Stage currentStage = (Stage) ((Node) mouseEvent.getSource()).getScene().getWindow();
        currentStage.close();
    }

    // Display Landing page
    public void landing(MouseEvent mouseEvent) throws Exception {
        getAndClose(mouseEvent);
        changeScene("Landing.fxml", "Main");
    }

    //Dashboard Portion
    public void projectDashboard(ActionEvent actionEvent) throws Exception {
        // todo: check if the text of the selected workspace matches in the xml file, and load its contents
        getAndClose(actionEvent);
        changeScene("ProjectDashboard.fxml", "Dashboard");
    }

    // Create project window
    public void createProject(ActionEvent actionEvent) throws Exception {
        getAndClose(actionEvent);
        changeScene("ProjectCreation.fxml", "Create Project");
    }

    // Create task window
    public void createTask(ActionEvent actionEvent) throws Exception {
        getAndClose(actionEvent);
        changeScene("TaskCreation.fxml", "Create Task");
    }

    private void taskCreation() {
    }

    // Create post window
    public void createPost(ActionEvent actionEvent) throws Exception {
        getAndClose(actionEvent);
        changeScene("Createpost.fxml", "Create Post");
    }


    public static void main(String[] args) {
        launch(args);
    }

}