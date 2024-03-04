package Server.controllerMethods;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;


public class serverController extends Application {

    @Override
    public void start (Stage primaryStage) throws Exception {
    Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("serverDashboard.fxml")));
    primaryStage.setTitle("Server Controller");
    primaryStage.setScene(new Scene(root, 1366, 768));
    primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }


}
