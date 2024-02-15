package mvc;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.input.MouseEvent;

public class EntryController extends Application {
    private Stage stage = new Stage();
    private Scene scene;
    private Parent root;

    @Override
    public void start(Stage primaryStage) throws Exception {
        root = FXMLLoader.load(getClass().getResource("Login.fxml"));
        scene = new Scene(root);
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.setTitle("WorkEase | Login");
        stage.setScene(scene);
        stage.show();
    }

    public void login(MouseEvent event) throws Exception {
        root = FXMLLoader.load(getClass().getResource("Login.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.setTitle("WorkEase | Login");
        stage.setScene(scene);
        stage.show();
    }

    public void register(MouseEvent event) throws Exception {
        root = FXMLLoader.load(getClass().getResource("Register.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.setTitle("WorkEase | Register");
        stage.setScene(scene);
        stage.show();
    }


    public static void main(String[] args) {
        launch(args);
    }
}
