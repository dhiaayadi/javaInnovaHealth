package controller;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import services.NotificationService;


// Remplace cette importation si tu utilises une classe Notification personnalisée
import entities.Notification;
import util.SessionManager;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.prefs.Preferences;

public class HomeFrontMedecinController {
    private ColorAdjust colorAdjust;
    private static final Preferences prefs = Preferences.userNodeForPackage(AcceuilController.class);
    private static final String THEME_PREF = "theme";
    private static final String LIGHT_THEME = "light";
    private static final String DARK_THEME = "dark";
    private boolean isDarkTheme = false;
    @FXML
    private AnchorPane rootPane;

    @FXML private Button formationButton;
    @FXML private Button rendezVousButton;
    @FXML private Button gestionSuiviButton;
    @FXML private Button userButton;
    @FXML private VBox userMenu;
    @FXML private Button editProfileButton;
    @FXML private Button logoutButton;
    @FXML private Button notifyBtn;
    @FXML private Label notificationBadge;
    @FXML private VBox notificationMenu;
    @FXML private ListView<Notification> notificationList;
    @FXML private Button ButtonRdv;
    @FXML private Button ButtonDoss;
    @FXML
    private ImageView backgroundImage;
    @FXML
    private Label themeIcon;

    NotificationService notificationService = new NotificationService(); // Corrected here
    private boolean notificationsLoaded = false;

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
        setupNotifications();
        // Test: Add a manual notification to verify ListView rendering
        notificationList.getItems().add(new Notification(0, "Manual Test Notification", new Date(), false));
    }
    @FXML
    private void toggleTheme() {
        isDarkTheme = !isDarkTheme;
        applyTheme();
        // Sauvegarder la préférence
        prefs.put(THEME_PREF, isDarkTheme ? DARK_THEME : LIGHT_THEME);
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

    private void setupNotifications() {
        notificationMenu.setLayoutX(950);
        notificationMenu.setLayoutY(80);
        updateNotificationBadge();
        // Debug: Ensure ListView is visible
        notificationList.setStyle("-fx-border-color: red;");
    }

    @FXML
    private void handleNotificationClick() {
        if (!notificationMenu.isVisible()) {
            // Clear previous items to avoid duplicates
            notificationList.getItems().clear();

            // Load notifications from the service
            List<Notification> notif = notificationService.getLastNotifications();

            // Debug: Check if notifications are retrieved
            System.out.println("Retrieved notifications: " + notif.size());
            for (Notification n : notif) {
                String message = n.getMessage() != null ? n.getMessage() : "NULL_MESSAGE";
                String date = n.getDate() != null ? n.getDate().toString() : "NULL_DATE";
                System.out.println("Notification [ID=" + n.getId() + ", Message=" + message + ", Date=" + date + ", isRead=" + n.isIs_read() + "]");
            }

            // Add notifications to the ListView
            if (!notif.isEmpty()) {
                notificationList.getItems().addAll(notif);
            } else {
                System.out.println("No unread notifications for today.");
                // Add placeholder
                notificationList.getItems().add(new Notification(0, "No new notifications", new Date(), false));
            }

            // Set up cell factory to display notifications properly
            notificationList.setCellFactory(param -> new ListCell<Notification>() {
                @Override
                protected void updateItem(Notification item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        String message = item.getMessage() != null && !item.getMessage().isEmpty() ? item.getMessage() : "Empty Notification";
                        String date = item.getDate() != null ? item.getDate().toString() : "No Date";
                        setText(message + " (" + date + ")");
                    }
                }
            });

            // Show the notification menu
            notificationMenu.setVisible(true);

            // Update the badge
            updateNotificationBadge();
        } else {
            notificationMenu.setVisible(false);
        }
    }

    @FXML
    private void markAllAsRead() {
        // Update database only and clear ListView
        notificationList.getItems().clear();
        notificationService.markAllAsRead();
        // Hide the badge
        notificationBadge.setVisible(false);
    }

    private void updateNotificationBadge() {
        int unreadCount = notificationService.getUnreadCount();
        if (unreadCount > 0) {
            notificationBadge.setText(String.valueOf(unreadCount));
            notificationBadge.setVisible(true);
        } else {
            notificationBadge.setVisible(false);
        }
    }

    @FXML
    private void   handleRDVButtonAction() {
        loadView("/FrontRendezVousList.fxml");
    }
    @FXML
    private void   handleDossButtonAction() {
        loadView("/DossierMedicale/IndexDossierMedicale.fxml");
    }
    @FXML
    private void handleFormationButtonAction() {
        loadView("/gui/listFormationFront.fxml");
    }

    @FXML
    private void handleRendezVousButtonAction() {
        System.out.println("Rendez_Vous cliqué");
        // loadView("/RendezVous.fxml");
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
    private void handleEditProfileAction() {
        System.out.println("Modifier profil cliqué");
        // loadView("/EditProfile.fxml");
    }

    @FXML
    private void handleLogoutAction() {
        System.out.println("Déconnexion cliquée");
        // loadView("/Login.fxml");
    }

    private void loadView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) formationButton.getScene().getWindow();
            Scene scene = new Scene(root, 1233, 760);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading FXML file: " + fxmlPath);
        }
    }
}