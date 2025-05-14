package tn.esprit.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Window;
import java.io.IOException;

public class NavigationUtil {

    private NavigationUtil() {
        // Private constructor to prevent instantiation
    }
    public static void changeScene(Stage currentStage, String fxmlPath, String title) throws IOException {
        Parent root = FXMLLoader.load(NavigationUtil.class.getResource(fxmlPath));
        currentStage.setTitle(title);
        currentStage.setScene(new Scene(root));
        currentStage.show();
    }
    public static void navigateTo(String fxmlPath, String title) throws IOException {
        // Get the resource URL with proper path resolution
        FXMLLoader loader = new FXMLLoader(NavigationUtil.class.getResource(fxmlPath));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.show();
    }

    public static void closeCurrentWindow(Window window) {
        if (window instanceof Stage) {
            ((Stage) window).close();
        }
    }
}