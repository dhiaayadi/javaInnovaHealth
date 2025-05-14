package Controllers;

import entite.Utilisateur;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import service.UtilisateurService;
import util.SessionManager;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.TreeMap;

public class AdminDashboardController {
    @FXML private AnchorPane rootPane;
    @FXML private Button dashboardBtn;
    @FXML private Button utilisateursBtn;
    @FXML private Label lblBienvenue;
    @FXML private PieChart userDistributionChart;
    @FXML private LineChart<String, Number> monthlyRegistrationsChart;
    @FXML private PieChart blockedUsersChart; // Nouveau PieChart pour les utilisateurs bloqués
    @FXML private PieChart faceRecognitionUsageChart;// Nouveau PieChart pour l'utilisation de la reconnaissance faciale
    @FXML private VBox navButtonsContainer;
    private boolean navVisible = true;

    private final UtilisateurService utilisateurService = new UtilisateurService();

    public AdminDashboardController() throws SQLException {
    }

    @FXML
    public void initialize() {
        toggleNavigation();
        rootPane.setPrefWidth(javafx.stage.Screen.getPrimary().getBounds().getWidth());
        rootPane.setPrefHeight(javafx.stage.Screen.getPrimary().getBounds().getHeight());
        if (SessionManager.getCurrentUser() != null) {
            String nom = SessionManager.getCurrentUser().getNom();
            String prenom = SessionManager.getCurrentUser().getPrenom();
            lblBienvenue.setText("Bienvenue, " + prenom + " " + nom + " !");
            loadUserDistribution();
            loadMonthlyRegistrations();
            loadBlockedUsersDistribution(); // Ajout
            loadFaceRecognitionUsage(); // Ajout
        }
    }

    private void loadUserDistribution() {
        int patients = 0, medecins = 0, admins = 0;

        String query = "SELECT type, COUNT(*) as count FROM utilisateur GROUP BY type";
        try (Connection conn = utilisateurService.getDataSource().getCnx();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String type = rs.getString("type");
                int count = rs.getInt("count");
                if (type != null) {
                    switch (type.trim().toLowerCase()) {
                        case "patient":
                            patients = count;
                            break;
                        case "medecin":
                            medecins = count;
                            break;
                        case "admin":
                            admins = count;
                            break;
                        default:
                            System.err.println("Type d'utilisateur inconnu : " + type);
                    }
                }
            }
            // Calculer le total pour les pourcentages
            int total = patients + medecins + admins;

            // Ajouter les données au PieChart avec des étiquettes en majuscules
            PieChart.Data patientsData = new PieChart.Data("Patients", patients);
            PieChart.Data medecinsData = new PieChart.Data("Médecins", medecins);
            PieChart.Data adminsData = new PieChart.Data("Admins", admins);

            userDistributionChart.getData().addAll(patientsData, medecinsData, adminsData);
            // Ajouter des étiquettes personnalisées avec les pourcentages
            if (total > 0) {
                patientsData.setName(String.format("Patients (%d, %.1f%%)", (int) patientsData.getPieValue(), (patientsData.getPieValue() / total) * 100));
                medecinsData.setName(String.format("Médecins (%d, %.1f%%)", (int) medecinsData.getPieValue(), (medecinsData.getPieValue() / total) * 100));
                adminsData.setName(String.format("Admins (%d, %.1f%%)", (int) adminsData.getPieValue(), (adminsData.getPieValue() / total) * 100));
            }

            // Appliquer les styles via CSS (les classes sont définies dans style.css)
            patientsData.getNode().getStyleClass().add("pie-patients");
            medecinsData.getNode().getStyleClass().add("pie-medecins");
            adminsData.getNode().getStyleClass().add("pie-admins");

            // Si aucune donnée, afficher un message dans le titre
            if (patients == 0 && medecins == 0 && admins == 0) {
                userDistributionChart.setTitle("Aucun utilisateur trouvé");
            }

        } catch (SQLException e) {
            System.err.println("Erreur SQL lors du chargement de la répartition des utilisateurs : " + e.getMessage());
            e.printStackTrace();
            userDistributionChart.setTitle("Erreur lors du chargement des données");
        }
    }
    private void loadBlockedUsersDistribution() {
        int blocked = 0, notBlocked = 0;

        String query = "SELECT is_blocked, COUNT(*) as count FROM utilisateur GROUP BY is_blocked";
        try (Connection conn = utilisateurService.getDataSource().getCnx();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                boolean isBlocked = rs.getBoolean("is_blocked");
                int count = rs.getInt("count");
                if (isBlocked) {
                    blocked = count;
                } else {
                    notBlocked = count;
                }
            }

            // Calculer le total pour les pourcentages
            int total = blocked + notBlocked;

            // Ajouter les données au PieChart
            PieChart.Data blockedData = new PieChart.Data("Bloqués", blocked);
            PieChart.Data notBlockedData = new PieChart.Data("Non Bloqués", notBlocked);

            blockedUsersChart.getData().addAll(blockedData, notBlockedData);

            // Ajouter des étiquettes personnalisées avec les pourcentages
            if (total > 0) {
                blockedData.setName(String.format("Bloqués (%d, %.1f%%)", (int) blockedData.getPieValue(), (blockedData.getPieValue() / total) * 100));
                notBlockedData.setName(String.format("Non Bloqués (%d, %.1f%%)", (int) notBlockedData.getPieValue(), (notBlockedData.getPieValue() / total) * 100));
            }

            // Appliquer les styles via CSS
            blockedData.getNode().getStyleClass().add("pie-blocked");
            notBlockedData.getNode().getStyleClass().add("pie-not-blocked");

            // Si aucune donnée, afficher un message dans le titre
            if (blocked == 0 && notBlocked == 0) {
                blockedUsersChart.setTitle("Aucun utilisateur trouvé");
            }

        } catch (SQLException e) {
            System.err.println("Erreur SQL lors du chargement de la répartition des utilisateurs bloqués : " + e.getMessage());
            e.printStackTrace();
            blockedUsersChart.setTitle("Erreur lors du chargement des données");
        }
    }
    private void loadFaceRecognitionUsage() {
        int usedFaceRecognition = 0, notUsedFaceRecognition = 0;

        String query = "SELECT has_face_data, COUNT(*) as count FROM utilisateur GROUP BY has_face_data";
        try (Connection conn = utilisateurService.getDataSource().getCnx();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Boolean used = rs.getBoolean("has_face_data");
                int count = rs.getInt("count");
                if (used == null || !used) {
                    notUsedFaceRecognition += count;
                } else {
                    usedFaceRecognition = count;
                }
            }

            // Calculer le total pour les pourcentages
            int total = usedFaceRecognition + notUsedFaceRecognition;

            // Ajouter les données au PieChart
            PieChart.Data usedData = new PieChart.Data("Utilisé", usedFaceRecognition);
            PieChart.Data notUsedData = new PieChart.Data("Non Utilisé", notUsedFaceRecognition);

            faceRecognitionUsageChart.getData().addAll(usedData, notUsedData);

            // Ajouter des étiquettes personnalisées avec les pourcentages
            if (total > 0) {
                usedData.setName(String.format("Utilisé (%d, %.1f%%)", (int) usedData.getPieValue(), (usedData.getPieValue() / total) * 100));
                notUsedData.setName(String.format("Non Utilisé (%d, %.1f%%)", (int) notUsedData.getPieValue(), (notUsedData.getPieValue() / total) * 100));
            }

            // Appliquer les styles via CSS
            usedData.getNode().getStyleClass().add("pie-used-face-recognition");
            notUsedData.getNode().getStyleClass().add("pie-not-used-face-recognition");

            // Si aucune donnée, afficher un message dans le titre
            if (usedFaceRecognition == 0 && notUsedFaceRecognition == 0) {
                faceRecognitionUsageChart.setTitle("Aucune donnée disponible");
            }

        } catch (SQLException e) {
            System.err.println("Erreur SQL lors du chargement de l'utilisation de la reconnaissance faciale : " + e.getMessage());
            e.printStackTrace();
            faceRecognitionUsageChart.setTitle("Erreur lors du chargement des données");
        }
    }

    private void loadMonthlyRegistrations() {
        // Utiliser TreeMap pour trier les mois par ordre chronologique
        Map<String, Integer> monthlyData = new TreeMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        LocalDateTime now = LocalDateTime.now();
        // Calculer les 12 derniers mois jusqu'au mois courant
        int monthsToShow = Math.min(12, (int) ChronoUnit.MONTHS.between(LocalDateTime.of(2024, 1, 1, 0, 0), now));
        for (int i = 0; i < monthsToShow; i++) {
            LocalDateTime month = now.minusMonths(monthsToShow - 1 - i);
            String monthKey = month.format(formatter);
            monthlyData.put(monthKey, 0);
        }

        String query = "SELECT DATE_FORMAT(created_at, '%Y-%m') as month, COUNT(*) as count " +
                "FROM utilisateur " +
                "WHERE created_at >= ? AND created_at <= ? " +
                "GROUP BY DATE_FORMAT(created_at, '%Y-%m')";
        try (Connection conn = utilisateurService.getDataSource().getCnx();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            LocalDateTime startDate = now.minusMonths(monthsToShow);
            stmt.setTimestamp(1, java.sql.Timestamp.valueOf(startDate));
            stmt.setTimestamp(2, java.sql.Timestamp.valueOf(now));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String month = rs.getString("month");
                    int count = rs.getInt("count");
                    monthlyData.put(month, count);
                }
            }

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Inscriptions Mensuelles");

            for (Map.Entry<String, Integer> entry : monthlyData.entrySet()) {
                series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            }

            monthlyRegistrationsChart.getData().add(series);


        } catch (SQLException e) {
            System.err.println("Erreur SQL lors du chargement des inscriptions mensuelles : " + e.getMessage());
            e.printStackTrace();
            monthlyRegistrationsChart.setTitle("Erreur lors du chargement des données");
        }
    }

    @FXML
    private void toggleNavigation() {
        navVisible = !navVisible;

        FadeTransition fade = new FadeTransition(Duration.millis(300), navButtonsContainer);
        fade.setFromValue(navVisible ? 0 : 1);
        fade.setToValue(navVisible ? 1 : 0);

        navButtonsContainer.setDisable(!navVisible);
        fade.play();
    }


    @FXML
    public void handleLogout() {
        // Supprimer la session
        SessionManager.clearSession();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) dashboardBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void openGestionUtilisateurs() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gestion_utilisateurs.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) utilisateursBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Utilisateurs");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private void showAlert(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}