package Test;

// No imports needed for controller classes
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class mainFX extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Load the template
            //FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/homepage.fxml"));
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));

            Parent root = loader.load();
            
            // No need to get controller
            
            // Create and set the scene
            Scene scene = new Scene(root, 1315, 810);
            primaryStage.setTitle("InnovaHealth Dashboard");
            primaryStage.setScene(scene);
            primaryStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Fatal error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}