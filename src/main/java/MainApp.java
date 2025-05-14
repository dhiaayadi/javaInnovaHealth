import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Load the FXML file from the resources directory
        FXMLLoader fxmlLoader = new FXMLLoader(
            getClass().getResource("AdminMenuTemplate.fxml")
        );
        Parent root = fxmlLoader.load();
        
        // Set the stage properties
        stage.setTitle("InnovaHealth | 2025");
        stage.setScene(new Scene(root));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
} 