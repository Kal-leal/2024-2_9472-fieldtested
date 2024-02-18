package mvc;

import Client.ProjectMgmtClient;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.input.MouseEvent;
import Client.ProjectMgmtClient;

import java.awt.*;


public class EntryController extends Application {
    private Stage stage = new Stage();
    private Scene scene;
    private Parent root;

    @Override
    public void start(Stage primaryStage) throws Exception {
        root = FXMLLoader.load(getClass().getResource("Login.fxml"));
        scene = new Scene(root);
        stage.setResizable(false);
        stage.setTitle("WorkEase | Login");
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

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

    public void loginButtonPressed(ActionEvent actionEvent) throws Exception {

        //todo: add if-else statement (If the entered credentials are correct, switch to landing screen, else display incorrect credentials)
        root = FXMLLoader.load(getClass().getResource("Landing.fxml"));
        stage = (Stage)((Node)actionEvent.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setResizable(false);
        stage.setTitle("WorkEase | Main");
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }


    public void projectDashboard(ActionEvent actionEvent) throws Exception {
        root = FXMLLoader.load(getClass().getResource("ProjDashboard.fxml"));
        stage = (Stage)((Node)actionEvent.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.setTitle("WorkEase | Dashboard");
        stage.setScene(scene);
        stage.show();
    }

    public void projectDashboard(MouseEvent actionEvent) throws Exception {
        root = FXMLLoader.load(getClass().getResource("ProjDashboard.fxml"));
        stage = (Stage)((Node)actionEvent.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.setTitle("WorkEase | Dashboard");
        stage.setScene(scene);
        stage.show();
    }

    public void createProject(ActionEvent actionEvent) throws Exception {
        root = FXMLLoader.load(getClass().getResource("ProjectCreation.fxml"));
        stage = (Stage)((Node)actionEvent.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setResizable(false);
        stage.setTitle("WorkEase | Create Project");
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public void createTask(ActionEvent actionEvent) throws Exception {
        root = FXMLLoader.load(getClass().getResource("CreateTask.fxml"));
        stage = (Stage)((Node)actionEvent.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setResizable(false);
        stage.setTitle("WorkEase | Create Task");
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

}
