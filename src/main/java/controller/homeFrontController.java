package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import services.NotificationService;
import utils.MyDB;

// Remplace cette importation si tu utilises une classe Notification personnalisée
import entities.Notification;

import java.io.IOException;
import java.util.Date;
import java.util.List;

public class homeFrontController {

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

    NotificationService notificationService = new NotificationService(); // Corrected here
    private boolean notificationsLoaded = false;

    @FXML
    public void initialize() {
        userMenu.setVisible(false);
        setupNotifications();
        // Test: Add a manual notification to verify ListView rendering
        notificationList.getItems().add(new Notification(0, "Manual Test Notification", new Date(), false));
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
