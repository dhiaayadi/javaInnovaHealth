package controller;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

public class home extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Charger l'interface principale
        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/offre.fxml")));

        primaryStage.setTitle("Gestion des offres");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}