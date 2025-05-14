package controller;

import controller.SignupController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import entite.JettyServer;
import java.io.IOException;

public class home extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/signup.fxml"));
        Parent root = loader.load();
        SignupController signupController = loader.getController();

        if (signupController == null) {
            System.out.println("SignupController is null after loading signup.fxml");
            showAlert("Erreur", "SignupController n'a pas pu être initialisé à partir de signup.fxml");
            return;
        } else {
            System.out.println("SignupController loaded successfully: " + signupController);
        }
        signupController.setStage(primaryStage);
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.setTitle("Connexion");
        primaryStage.show();

        try {
            JettyServer.startServer(signupController);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de démarrer le serveur Jetty pour gérer les connexions OAuth : " + e.getMessage());
        }
    }

    private void showAlert(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @Override
    public void stop() throws Exception {
        JettyServer.stopServer();
        super.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}