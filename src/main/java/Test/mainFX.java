package Test;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class mainFX extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader FXMLLoader = null;
        //Parent root = FXMLLoader.load(getClass().getResource("/gui/hello-view.fxml"));
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/gui/homepage.fxml"));
        Parent root = fxmlLoader.load();
        stage.setTitle("InnovaHealth | 2025");
        stage.setScene(new Scene(root));
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}