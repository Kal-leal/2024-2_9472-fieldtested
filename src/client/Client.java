package client;

import server.model.Model;
import server.managers.ProjectManager;
import server.managers.TaskManager;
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
import javafx.scene.control.RadioButton;

import java.io.*;
import java.net.Socket;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

public class Client extends Application implements EventHandler<ActionEvent> {
    private final Stage stage = new Stage();
    TaskManager taskManager = new TaskManager();
    ProjectManager projectManager = new ProjectManager();
    @FXML
    private TextField entryField, nameField, usernameField, emailField;
    @FXML
    private TextField deleteProjectName, deleteProjectTask, memberName, namemoveProjDueDate;
    @FXML
    private TextField projectName, projectDesc, taskName, taskDesc, priority1;
    @FXML
    private TextField member1, member2, member3, member4, nameofMembertask;
    @FXML
    private PasswordField passwordField, confirmPasswordField;
    @FXML
    private Label errorLabel, errorLabel1;
    @FXML
    private Button loginButton, registerButton, closeButton, createTaskButton, createProjectButton, createPostButton, backButton, backButtonLanding;
    @FXML
    private ChoiceBox<String> roleSelect;
    @FXML
    private RadioButton highestPriority, moderatePriority, lowestPriority;
    @FXML
    private DatePicker deadline, deadline1;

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

    // Method for changing scenes if certain criteria has met
    private void changeScene(String fxml, String title) throws IOException {
        stage.close();
        loadAndShowScene(fxml, title);
    }

    @Override
    public void handle(ActionEvent actionEvent) {
        try {
            if (actionEvent.getSource() == loginButton) {
                checkLogin(actionEvent);
            } else if (actionEvent.getSource() == registerButton) {
                Stage registerStage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow(); // Get current stage
                checkRegister(registerStage); // Pass stage to register method
            } else if (actionEvent.getSource() == closeButton) {
                Stage currentStage = (Stage) closeButton.getScene().getWindow(); // Get current stage
                currentStage.close();
                loadAndShowScene("Login.fxml", "Login");
            } else if (actionEvent.getSource() == createProjectButton) {
                createnewProject();
            } else if (actionEvent.getSource() == createPostButton) {
                createPost(actionEvent);
            } else if (actionEvent.getSource() == createTaskButton) {
                createTask(actionEvent);
            } else if (actionEvent.getSource() == backButton) {
                Stage currentStage = (Stage) closeButton.getScene().getWindow(); // Get current stage
                currentStage.close();
                loadAndShowScene("ProjectDashboard.fxml", "Dashboard");
            } else if (actionEvent.getSource() == backButtonLanding) {
                Stage currentStage = (Stage) closeButton.getScene().getWindow(); // Get current stage
                currentStage.close();
                loadAndShowScene("Landing.fxml", "Landing");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Login window
    public void login(MouseEvent mouseEvent) throws Exception {
        getAndClose(mouseEvent);
        changeScene("Login.fxml", "Login");
    }

    // Register window
    public void register(MouseEvent mouseEvent) throws Exception {
        getAndClose(mouseEvent);
        changeScene("Register.fxml", "Register");
    }

    // Method for checking login credentials
    private void checkLogin(ActionEvent actionEvent) {
        try (Socket socket = new Socket("localhost", 8888);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            if (entryField.getText().isEmpty() && passwordField.getText().isEmpty()) {
                errorLabel.setText("Incomplete credentials, Try again.");
            } else {
                writer.println("LOGIN," + entryField.getText() + "," + passwordField.getText());
                String response = reader.readLine();

                if ("LOGIN_SUCCESS".equals(response)) {
                    getAndClose(actionEvent);
                    loadAndShowScene("Landing.fxml", "Landing");
                } else {
                    entryField.clear();
                    passwordField.clear();
                    errorLabel.setText("Incorrect credentials, Try again.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // Method for checking registration credentials
    private void checkRegister(Stage registerStage) {
        try (Socket socket = new Socket("localhost", 8888);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            if (usernameField.getText().isEmpty() && emailField.getText().isEmpty() && passwordField.getText().isEmpty() && confirmPasswordField.getText().isEmpty()) {
                errorLabel.setText("Incomplete input, Try Again.");
            } else if (!passwordField.getText().equals(confirmPasswordField.getText())) {
                passwordField.clear();
                confirmPasswordField.clear();
                errorLabel.setText("Password do not match, Try Again.");
            } else {
                writer.println("CREATE_ACCOUNT," + emailField.getText() + "," + nameField.getText() + "," + usernameField.getText() + "," + passwordField.getText() + "," + confirmPasswordField.getText());
                String response = reader.readLine();
                if ("ACCOUNT_CREATED".equals(response)) {
                    try {
                        showRegisterSuccess(registerStage);
                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {
                        emailField.clear();
                        passwordField.clear();
                        confirmPasswordField.clear();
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
        registrationStage.close();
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

    // Dashboard Portion
    public void projectDashboard(ActionEvent actionEvent) throws Exception {
        getAndClose(actionEvent);
        changeScene("ProjectDashboard.fxml", "Dashboard");
    }


    // Create project window
    public void createProject(ActionEvent actionEvent) throws Exception {
        getAndClose(actionEvent);
        changeScene("ProjectCreation.fxml", "Create Project");
    }

    public void createnewProject() {
        try (Socket socket = new Socket("localhost", 8888);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            String selectedDate1 = getdate1();
            String projDetails = projectName.getText() + "," + projectDesc.getText() + "," +
                    member1.getText() + "," + member2.getText() + "," + member3.getText() + "," +
                    member4.getText() + "," + selectedDate1;
            if (projectName.getText().isEmpty() || projectDesc.getText().isEmpty() || member1.getText().isEmpty() ||
                    member2.getText().isEmpty() || member3.getText().isEmpty() || member4.getText().isEmpty()) {
                errorLabel1.setText("Incomplete input, Try Again");
            } else {
                System.out.println(projDetails);
                // Send the project details to the server
                writer.println("CREATEPROJECT" + projDetails);

                // Read the response from the server
                String response = reader.readLine();
                System.out.println("Server response: " + response);

                // Assuming the response indicates success, update UI or perform further actions
                if (response.equals("SUCCESS")) {
                    // Perform actions on success (e.g., update UI)
                    errorLabel1.setText("Success");
                } else {
                    // Handle failure (e.g., display error message)
                    errorLabel1.setText("Failed to create project");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Deletions / Moving proj due date
    public void deletions(ActionEvent actionEvent) throws Exception {
        getAndClose(actionEvent);
        changeScene("Deletions.fxml", "Create Task");
    }

    public void deletionsofAll(ActionEvent actionEvent) {
        memberName = new TextField();
        try (Socket socket = new Socket("localhost", 8888);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String selectedDate = getdate2();
            String deleteName = deleteProjectName.getText();
            String deleteTask = deleteProjectTask.getText();
            String deleteMember = memberName.getText();
            String nameOfTasknameMove = namemoveProjDueDate.getText() + "," + selectedDate;
            if (!deleteName.isEmpty()) {
                errorLabel1.setText("Deleting " + deleteName);
                writer.println("DELETE" + deleteName);
            } else if (!deleteTask.isEmpty()) {
                errorLabel1.setText("Deleting " + deleteTask);
                writer.println("DELETE" + deleteTask);
            } else if (!deleteMember.isEmpty()) {
                errorLabel1.setText("Deleting " + deleteMember);
                writer.println("DELETE" + deleteMember);
            } else if (!nameOfTasknameMove.isEmpty()) {
                errorLabel1.setText("Deleting " + nameOfTasknameMove);
                String deletionCriterion = "duedate";
                String dueDate = "02-20-24";
                String deletionInfo = deletionCriterion + "," + dueDate;
                writer.println("DELETE " + deletionInfo);
            } else if (getdate2().isEmpty()) {
                errorLabel1.setText("No date selected"); // Display error message for no date selected
            } else errorLabel1.setText("Can only delete one from choices");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Create task window
    public void createTask(ActionEvent actionEvent) throws Exception {
        getAndClose(actionEvent);
        changeScene("TaskCreation.fxml", "Create Task");
    }

    public void createnewTask(ActionEvent createNewTask) {
        try (Socket socket = new Socket("localhost", 8888);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String selectedDate = getdate();
            String priority = priority1.getText();
            String taskDetails = taskName.getText() + "," + taskDesc.getText() + "," + nameofMembertask.getText() + "," + priority + "," + selectedDate;
            if (taskName.getText().isEmpty() || taskDesc.getText().isEmpty() || priority1.getText().isEmpty() || nameofMembertask.getText().isEmpty()) {
                errorLabel1.setText("Incomplete input, Try Again");
            } else if (!priority1.getText().equals("1") && !priority1.getText().equals("2") && !priority1.getText().equals("3")) {
                errorLabel1.setText("Number not allowed");
            } else if (getdate().isEmpty()) {
                errorLabel1.setText("No date selected means No due date"); // Display error message for no date selected
            } else errorLabel1.setText("SUCCESS");
            taskManager.addTask(taskName.getText(), taskDesc.getText(), selectedDate, "Your Project Name", Collections.singletonList(nameofMembertask.getText()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // Method to handle received project details from the server
    public void handleSentProjDetails() {
        try (Socket socket = new Socket("localhost", 8888);
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

            // Read the list of projects from the input stream
            List<Model.Project> projects = (List<Model.Project>) in.readObject();

            // Process the received projects and create UI elements
            //createUIElements(projects);

            System.out.println("Received and processed projects successfully.");

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }


    public String getdate() {
        LocalDate selectedDate = deadline.getValue();
        if (selectedDate != null) {
            // Format the selected date
            return selectedDate.format(DateTimeFormatter.ofPattern("MM-dd-yy"));
        } else {
            // Handle case where no date is selected
            return "";
        }
    }

    public String getdate1() {
        LocalDate selectedDate = deadline1.getValue();
        if (selectedDate != null) {
            // Format the selected date
            return selectedDate.format(DateTimeFormatter.ofPattern("MM-dd-yy"));
        } else {
            // Handle case where no date is selected
            return "";
        }
    }

    public String getdate2() {
        LocalDate selectedDate = deadline1.getValue();
        if (selectedDate != null) {
            // Format the selected date
            return selectedDate.format(DateTimeFormatter.ofPattern("MM-dd-yy"));
        } else {
            // Handle case where no date is selected
            return "";
        }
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