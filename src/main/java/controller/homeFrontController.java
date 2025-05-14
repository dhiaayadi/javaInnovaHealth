package controller;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import util.SessionManager;

import java.io.IOException;
import java.util.prefs.Preferences;

public class homeFrontController {
    private ColorAdjust colorAdjust;
    private static final Preferences prefs = Preferences.userNodeForPackage(AcceuilController.class);
    private static final String THEME_PREF = "theme";
    private static final String LIGHT_THEME = "light";
    private static final String DARK_THEME = "dark";
    private boolean isDarkTheme = false;

    @FXML private Button offresButton;
    @FXML private Button rendezVousButton;
    @FXML private Button gestionSuiviButton;
    @FXML private Button userButton;
    @FXML private VBox userMenu;
    @FXML private Button editProfileButton;
    @FXML private Button logoutButton;
    @FXML private Button ButtonRec;
    @FXML private Button ButtonRdv;
    @FXML private Button SuiviDossier;
    @FXML private Button ButtonService;

    @FXML
    private ImageView backgroundImage;
    @FXML
    private Label themeIcon;
    @FXML
    private AnchorPane rootPane;
    @FXML
    private Button themeToggleButton;

    @FXML
    public void initialize() {
        // Initialiser l'effet ColorAdjust
        colorAdjust = new ColorAdjust();
        backgroundImage.setEffect(colorAdjust);
        // Charger le thème sauvegardé
        String savedTheme = prefs.get(THEME_PREF, LIGHT_THEME);
        isDarkTheme = DARK_THEME.equals(savedTheme);
        applyTheme();

        userMenu.setVisible(false);
        userMenu.setManaged(false);
    }

    @FXML
    private void handleOffresButtonAction() {
        loadView("/ListOffres.fxml");
    }
    @FXML
    private void handleRdvButtonAction()  {
        loadView("/FormRendezVous.fxml");
    }
    @FXML
    private void handleSuiviButtonAction(){
        loadView("/DossierMedicale/AddDossierMedicale.fxml");
    }
    @FXML
    private void handleRecButtonAction(){
        loadView("/Reclamation/client/IndexReclamation.fxml");
    }
    @FXML
    private void handleServiceButtonAction(){
        loadView("/FrontRendez.fxml");
    }

    @FXML
    private void toggleTheme() {
        isDarkTheme = !isDarkTheme;
        applyTheme();
        // Sauvegarder la préférence
        prefs.put(THEME_PREF, isDarkTheme ? DARK_THEME : LIGHT_THEME);
    }

    @FXML
    private void handleGestionSuiviButtonAction() {
        System.out.println("Gestion de suivi cliqué");
        // loadView("/GestionSuivi.fxml");
    }

    @FXML
    private void handleUserButtonAction() {
        userMenu.setVisible(!userMenu.isVisible());
    }

    @FXML
    private void goToUpdate() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/update.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) userButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Modifier Profil");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @FXML
    private void handleLogout() {
        SessionManager.clearSession();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void applyTheme() {
        if (themeIcon == null) {
            System.err.println("Erreur : themeIcon est null. Vérifiez le FXML.");
            return;
        }
        // Animation de fondu pour le conteneur principal
        FadeTransition fadeOut = new FadeTransition(Duration.millis(200), rootPane);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(e -> {
            // Mettre à jour l'icône
            themeIcon.setText(isDarkTheme ? "☀️" : "🌙");
            // Changer le fichier CSS
            rootPane.getStylesheets().clear();
            rootPane.getStylesheets().add(getClass().getResource(isDarkTheme ? "/dark-theme.css" : "/styles.css").toExternalForm());
            // Ajuster la luminosité de l'image de fond
            colorAdjust.setBrightness(isDarkTheme ? -0.3 : 0.0);

            // Animation de retour
            FadeTransition fadeIn = new FadeTransition(Duration.millis(200), rootPane);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });
        fadeOut.play();
    }

    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) offresButton.getScene().getWindow();
            Scene scene = new Scene(root, 1233, 760);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading FXML file: " + fxmlPath);
        }
    }

}