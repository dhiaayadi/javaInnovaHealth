package controller;

import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import util.DataSource;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class statistiquesController {

    @FXML private PieChart pieChart;
    @FXML private BarChart<String, Number> barChart;
    @FXML private LineChart<String, Number> lineChart;
    @FXML private VBox navButtonsContainer;
    @FXML private Button dashboardBtn;
    @FXML private VBox dashboardSubMenu;
    @FXML private Button utilisateursBtn;
    @FXML private VBox utilisateursSubMenu;
    @FXML private Button gestionOffreBtn;
    @FXML private VBox gestionOffreSubMenu;
    @FXML private Button gestionRendezVousBtn;
    @FXML private VBox gestionRendezVousSubMenu;
    @FXML private Button gestionFormationBtn;
    @FXML private VBox gestionFormationSubMenu;
    @FXML private Button gestionReclamationBtn;
    @FXML private VBox gestionReclamationSubMenu;
    @FXML private Button statistiquesBtn;
    @FXML private VBox statistiquesSubMenu;
    @FXML private Button logoutBtn;

    private Button offresBtn;
    private Button sponsorsBtn;
    private Button commandesBtn;
    private Button ServiceBtn;
    private Button RendezVousBtn;
    private Button StatistiqueBtn;
    private Button FormationBtn;
    private Button CategorieBtn;
    private Button InscriptionBtn;
    private Button ReclamationBtn;

    private Connection cnx;
    private boolean navVisible = true;
    private boolean dashboardMenuVisible = false;
    private boolean utilisateursMenuVisible = false;
    private boolean gestionOffreMenuVisible = false;
    private boolean gestionRendezVousMenuVisible = false;
    private boolean gestionFormationMenuVisible = false;
    private boolean gestionReclamationMenuVisible = false;
    private boolean statistiquesMenuVisible = false;
    private Stage primaryStage;

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    @FXML
    public void initialize() {
        cnx = DataSource.getInstance().getConnection();
        loadPieChartData();
        loadBarChartData();
        loadLineChartData();
        applyHoverEffects();
        animateLineChart();
        initializeSubMenus();
        navVisible = true;
        navButtonsContainer.setOpacity(1.0);
        navButtonsContainer.setDisable(false);
    }

    private void initializeSubMenus() {
        // Initialiser seulement les sous-menus qui sont créés dynamiquement
        initializeGestionOffreSubMenu();
        initializeGestionRendezVousSubMenu();
        initializeGestionFormationSubMenu();
        initializeGestionReclamationSubMenu();

        // Vider les sous-menus qui sont initialisés dynamiquement pour éviter les doublons
        gestionOffreSubMenu.getChildren().clear();
        gestionRendezVousSubMenu.getChildren().clear();
        gestionFormationSubMenu.getChildren().clear();
        gestionReclamationSubMenu.getChildren().clear();

        // Réinitialiser les sous-menus
        initializeGestionOffreSubMenu();
        initializeGestionRendezVousSubMenu();
        initializeGestionFormationSubMenu();
        initializeGestionReclamationSubMenu();
    }

    private void initializeGestionOffreSubMenu() {
        offresBtn = new Button("  Offres");
        offresBtn.setPrefHeight(53.0);
        offresBtn.setPrefWidth(460.0);
        offresBtn.getStyleClass().add("nav-btn");
        offresBtn.setOnAction(this::afficherOffres);

        sponsorsBtn = new Button("  Sponsors");
        sponsorsBtn.setPrefHeight(53.0);
        sponsorsBtn.setPrefWidth(460.0);
        sponsorsBtn.getStyleClass().add("nav-btn");
        sponsorsBtn.setOnAction(this::afficherSponsors);

        commandesBtn = new Button("  Commandes");
        commandesBtn.setPrefHeight(53.0);
        commandesBtn.setPrefWidth(460.0);
        commandesBtn.getStyleClass().add("nav-btn");
        commandesBtn.setOnAction(this::afficherCommandes);

        gestionOffreSubMenu.getChildren().addAll(offresBtn, sponsorsBtn, commandesBtn);
    }

    private void initializeGestionRendezVousSubMenu() {
        ServiceBtn = new Button("  Service");
        ServiceBtn.setPrefHeight(53.0);
        ServiceBtn.setPrefWidth(460.0);
        ServiceBtn.getStyleClass().add("nav-btn");
        ServiceBtn.setOnAction(this::afficherService);

        RendezVousBtn = new Button("  RendezVous");
        RendezVousBtn.setPrefHeight(53.0);
        RendezVousBtn.setPrefWidth(460.0);
        RendezVousBtn.getStyleClass().add("nav-btn");
        RendezVousBtn.setOnAction(this::afficherRendezVous);

        StatistiqueBtn = new Button("  Statistique");
        StatistiqueBtn.setPrefHeight(53.0);
        StatistiqueBtn.setPrefWidth(460.0);
        StatistiqueBtn.getStyleClass().add("nav-btn");
        StatistiqueBtn.setOnAction(this::afficherStatistique);

        gestionRendezVousSubMenu.getChildren().addAll(ServiceBtn, RendezVousBtn, StatistiqueBtn);
    }

    private void initializeGestionFormationSubMenu() {
        FormationBtn = new Button("  Formation");
        FormationBtn.setPrefHeight(53.0);
        FormationBtn.setPrefWidth(460.0);
        FormationBtn.getStyleClass().add("nav-btn");
        FormationBtn.setOnAction(this::afficherFormation);

        CategorieBtn = new Button("  Categorie");
        CategorieBtn.setPrefHeight(53.0);
        CategorieBtn.setPrefWidth(460.0);
        CategorieBtn.getStyleClass().add("nav-btn");
        CategorieBtn.setOnAction(this::afficherCategorie);

        InscriptionBtn = new Button("  Inscription");
        InscriptionBtn.setPrefHeight(53.0);
        InscriptionBtn.setPrefWidth(460.0);
        InscriptionBtn.getStyleClass().add("nav-btn");
        InscriptionBtn.setOnAction(this::afficherInscription);

        gestionFormationSubMenu.getChildren().addAll(FormationBtn, CategorieBtn, InscriptionBtn);
    }

    private void initializeGestionReclamationSubMenu() {
        ReclamationBtn = new Button("  Reclamation");
        ReclamationBtn.setPrefHeight(53.0);
        ReclamationBtn.setPrefWidth(460.0);
        ReclamationBtn.getStyleClass().add("nav-btn");
        ReclamationBtn.setOnAction(this::afficherReclamation);

        gestionReclamationSubMenu.getChildren().add(ReclamationBtn);
    }

    private void loadPieChartData() {
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        try {
            String query = "SELECT adresse, COUNT(*) as count FROM rendez_vous GROUP BY adresse";
            PreparedStatement pst = cnx.prepareStatement(query);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                pieChartData.add(new PieChart.Data(rs.getString("adresse"), rs.getInt("count")));
            }
            pieChart.setData(pieChartData);
            pieChart.setTitle("Répartition des Rendez-vous par Adresse");
            pieChart.setLabelsVisible(true);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadBarChartData() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Rendez-vous");

        Map<String, Integer> monthCounts = new HashMap<>();
        try {
            String query = "SELECT start FROM rendez_vous";
            PreparedStatement pst = cnx.prepareStatement(query);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                LocalDate date = rs.getDate("start").toLocalDate();
                String month = date.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH);
                monthCounts.put(month, monthCounts.getOrDefault(month, 0) + 1);
            }

            for (String month : monthCounts.keySet()) {
                series.getData().add(new XYChart.Data<>(month, monthCounts.get(month)));
            }

            barChart.getData().add(series);
            barChart.setTitle("Nombre de Rendez-vous par Mois");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadLineChartData() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Évolution des Rendez-vous");

        Map<String, Integer> dayCounts = new HashMap<>();
        try {
            String query = "SELECT start FROM rendez_vous";
            PreparedStatement pst = cnx.prepareStatement(query);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                LocalDate date = rs.getDate("start").toLocalDate();
                String day = date.getDayOfMonth() + "/" + date.getMonthValue();
                dayCounts.put(day, dayCounts.getOrDefault(day, 0) + 1);
            }

            for (String day : dayCounts.keySet()) {
                series.getData().add(new XYChart.Data<>(day, dayCounts.get(day)));
            }

            lineChart.getData().add(series);
            lineChart.setTitle("Évolution Quotidienne des Rendez-vous");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void applyHoverEffects() {
        for (PieChart.Data data : pieChart.getData()) {
            Tooltip tooltip = new Tooltip((int) data.getPieValue() + " rendez-vous");
            Tooltip.install(data.getNode(), tooltip);
            data.getNode().setOnMouseEntered(e -> {
                data.getNode().setScaleX(1.2);
                data.getNode().setScaleY(1.2);
            });
            data.getNode().setOnMouseExited(e -> {
                data.getNode().setScaleX(1.0);
                data.getNode().setScaleY(1.0);
            });
        }

        for (XYChart.Series<String, Number> series : barChart.getData()) {
            for (XYChart.Data<String, Number> data : series.getData()) {
                Tooltip tooltip = new Tooltip(data.getXValue() + " : " + data.getYValue().intValue() + " rendez-vous");
                Tooltip.install(data.getNode(), tooltip);
                data.getNode().setOnMouseEntered(e -> {
                    data.getNode().setScaleX(1.2);
                    data.getNode().setScaleY(1.2);
                });
                data.getNode().setOnMouseExited(e -> {
                    data.getNode().setScaleX(1.0);
                    data.getNode().setScaleY(1.0);
                });
            }
        }

        for (XYChart.Series<String, Number> series : lineChart.getData()) {
            for (XYChart.Data<String, Number> data : series.getData()) {
                Tooltip tooltip = new Tooltip(data.getXValue() + " : " + data.getYValue().intValue() + " rendez-vous");
                Tooltip.install(data.getNode(), tooltip);
                data.getNode().setOnMouseEntered(event -> {
                    data.getNode().setScaleX(1.4);
                    data.getNode().setScaleY(1.4);
                    FadeTransition ft = new FadeTransition(Duration.millis(300), data.getNode());
                    ft.setFromValue(1.0);
                    ft.setToValue(0.5);
                    ft.setAutoReverse(true);
                    ft.setCycleCount(2);
                    ft.play();
                });
                data.getNode().setOnMouseExited(event -> {
                    data.getNode().setScaleX(1.0);
                    data.getNode().setScaleY(1.0);
                });
            }
        }
    }

    private void animateLineChart() {
        if (!lineChart.getData().isEmpty()) {
            XYChart.Series<String, Number> series = lineChart.getData().get(0);
            for (XYChart.Data<String, Number> data : series.getData()) {
                data.getNode().setOpacity(0);
            }
            for (int i = 0; i < series.getData().size(); i++) {
                XYChart.Data<String, Number> data = series.getData().get(i);
                FadeTransition ft = new FadeTransition(Duration.millis(500 + i * 300), data.getNode());
                ft.setFromValue(0);
                ft.setToValue(1);
                ft.setDelay(Duration.millis(i * 300));
                ft.play();
            }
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
    private void toggleDashboardMenu() {
        dashboardMenuVisible = !dashboardMenuVisible;
        dashboardSubMenu.setVisible(dashboardMenuVisible);
        dashboardSubMenu.setManaged(dashboardMenuVisible);
        closeOtherMenus("dashboard");
        applyFade(dashboardSubMenu, dashboardMenuVisible);
    }

    @FXML
    private void toggleUtilisateursMenu() {
        utilisateursMenuVisible = !utilisateursMenuVisible;
        utilisateursSubMenu.setVisible(utilisateursMenuVisible);
        utilisateursSubMenu.setManaged(utilisateursMenuVisible);
        closeOtherMenus("utilisateurs");
        applyFade(utilisateursSubMenu, utilisateursMenuVisible);
    }

    @FXML
    private void toggleGestionOffreMenu() {
        gestionOffreMenuVisible = !gestionOffreMenuVisible;
        gestionOffreSubMenu.setVisible(gestionOffreMenuVisible);
        gestionOffreSubMenu.setManaged(gestionOffreMenuVisible);
        closeOtherMenus("gestionOffre");
        applyFade(gestionOffreSubMenu, gestionOffreMenuVisible);
    }

    @FXML
    private void toggleGestionRendezVousMenu() {
        gestionRendezVousMenuVisible = !gestionRendezVousMenuVisible;
        gestionRendezVousSubMenu.setVisible(gestionRendezVousMenuVisible);
        gestionRendezVousSubMenu.setManaged(gestionRendezVousMenuVisible);
        closeOtherMenus("gestionRendezVous");
        applyFade(gestionRendezVousSubMenu, gestionRendezVousMenuVisible);
    }

    @FXML
    private void toggleGestionFormationMenu() {
        gestionFormationMenuVisible = !gestionFormationMenuVisible;
        gestionFormationSubMenu.setVisible(gestionFormationMenuVisible);
        gestionFormationSubMenu.setManaged(gestionFormationMenuVisible);
        closeOtherMenus("gestionFormation");
        applyFade(gestionFormationSubMenu, gestionFormationMenuVisible);
    }

    @FXML
    private void toggleGestionReclamationMenu() {
        gestionReclamationMenuVisible = !gestionReclamationMenuVisible;
        gestionReclamationSubMenu.setVisible(gestionReclamationMenuVisible);
        gestionReclamationSubMenu.setManaged(gestionReclamationMenuVisible);
        closeOtherMenus("gestionReclamation");
        applyFade(gestionReclamationSubMenu, gestionReclamationMenuVisible);
    }

    @FXML
    private void toggleStatistiquesMenu() {
        statistiquesMenuVisible = !statistiquesMenuVisible;
        statistiquesSubMenu.setVisible(statistiquesMenuVisible);
        statistiquesSubMenu.setManaged(statistiquesMenuVisible);
        closeOtherMenus("statistiques");
        applyFade(statistiquesSubMenu, statistiquesMenuVisible);
    }

    private void closeOtherMenus(String currentMenu) {
        if (!currentMenu.equals("dashboard")) {
            dashboardMenuVisible = false;
            dashboardSubMenu.setVisible(false);
            dashboardSubMenu.setManaged(false);
        }
        if (!currentMenu.equals("utilisateurs")) {
            utilisateursMenuVisible = false;
            utilisateursSubMenu.setVisible(false);
            utilisateursSubMenu.setManaged(false);
        }
        if (!currentMenu.equals("gestionOffre")) {
            gestionOffreMenuVisible = false;
            gestionOffreSubMenu.setVisible(false);
            gestionOffreSubMenu.setManaged(false);
        }
        if (!currentMenu.equals("gestionRendezVous")) {
            gestionRendezVousMenuVisible = false;
            gestionRendezVousSubMenu.setVisible(false);
            gestionRendezVousSubMenu.setManaged(false);
        }
        if (!currentMenu.equals("gestionFormation")) {
            gestionFormationMenuVisible = false;
            gestionFormationSubMenu.setVisible(false);
            gestionFormationSubMenu.setManaged(false);
        }
        if (!currentMenu.equals("gestionReclamation")) {
            gestionReclamationMenuVisible = false;
            gestionReclamationSubMenu.setVisible(false);
            gestionReclamationSubMenu.setManaged(false);
        }
        if (!currentMenu.equals("statistiques")) {
            statistiquesMenuVisible = false;
            statistiquesSubMenu.setVisible(false);
            statistiquesSubMenu.setManaged(false);
        }
    }

    private void applyFade(VBox menu, boolean isVisible) {
        FadeTransition fade = new FadeTransition(Duration.millis(300), menu);
        fade.setFromValue(isVisible ? 0 : 1);
        fade.setToValue(isVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    public void afficherAdminDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main_dashboard.fxml"));
            Parent root = loader.load();
            if (primaryStage == null) {
                primaryStage = (Stage) dashboardBtn.getScene().getWindow();
            }
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            primaryStage.setTitle("Tableau de Bord Admin");
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture de l'admin dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void openGestionUtilisateurs() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gestion_utilisateurs.fxml"));
            Parent root = loader.load();
            if (primaryStage == null) {
                primaryStage = (Stage) utilisateursBtn.getScene().getWindow();
            }
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            primaryStage.setTitle("Gestion des Utilisateurs");
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture de la gestion des utilisateurs: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void afficherOffres(javafx.event.ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/offre_ajout.fxml"));
            Parent root = loader.load();
            if (primaryStage == null) {
                primaryStage = (Stage) ((javafx.scene.Node) actionEvent.getSource()).getScene().getWindow();
            }
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            primaryStage.setTitle("Gestion des Offres");
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des offres: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void afficherSponsors(javafx.event.ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ajouter_sponsor.fxml"));
            Parent root = loader.load();
            if (primaryStage == null) {
                primaryStage = (Stage) ((javafx.scene.Node) actionEvent.getSource()).getScene().getWindow();
            }
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            primaryStage.setTitle("Gestion des Sponsors");
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des sponsors: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void afficherCommandes(javafx.event.ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ListeCommande.fxml"));
            Parent root = loader.load();
            if (primaryStage == null) {
                primaryStage = (Stage) ((javafx.scene.Node) actionEvent.getSource()).getScene().getWindow();
            }
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            primaryStage.setTitle("Liste des Commandes");
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des commandes: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void afficherService(javafx.event.ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Service.fxml"));
            Parent root = loader.load();
            if (primaryStage == null) {
                primaryStage = (Stage) ((javafx.scene.Node) actionEvent.getSource()).getScene().getWindow();
            }
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            primaryStage.setTitle("Gestion des Service");
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des services: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void afficherRendezVous(javafx.event.ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/RendezVousList.fxml"));
            Parent root = loader.load();
            if (primaryStage == null) {
                primaryStage = (Stage) ((javafx.scene.Node) actionEvent.getSource()).getScene().getWindow();
            }
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            primaryStage.setTitle("Gestion des RendezVous");
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des rendez-vous: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void afficherStatistique(javafx.event.ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/statistiques.fxml"));
            Parent root = loader.load();
            if (primaryStage == null) {
                primaryStage = (Stage) ((javafx.scene.Node) actionEvent.getSource()).getScene().getWindow();
            }
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            primaryStage.setTitle("Statistiques");
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des statistiques: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void afficherFormation(javafx.event.ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/formationManagement.fxml"));
            Parent root = loader.load();
            if (primaryStage == null) {
                primaryStage = (Stage) ((javafx.scene.Node) actionEvent.getSource()).getScene().getWindow();
            }
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            primaryStage.setTitle("Gestion des Formations");
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des formations: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void afficherCategorie(javafx.event.ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/categorieManagement.fxml"));
            Parent root = loader.load();
            if (primaryStage == null) {
                primaryStage = (Stage) ((javafx.scene.Node) actionEvent.getSource()).getScene().getWindow();
            }
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            primaryStage.setTitle("Gestion des Catégories");
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des catégories: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void afficherInscription(javafx.event.ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/listFormationInscritBack.fxml"));
            Parent root = loader.load();
            if (primaryStage == null) {
                primaryStage = (Stage) ((javafx.scene.Node) actionEvent.getSource()).getScene().getWindow();
            }
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            primaryStage.setTitle("Gestion des Inscriptions");
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des inscriptions: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void afficherReclamation(javafx.event.ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Reclamation/IndexReclamation.fxml"));
            Parent root = loader.load();
            if (primaryStage == null) {
                primaryStage = (Stage) ((javafx.scene.Node) actionEvent.getSource()).getScene().getWindow();
            }
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            primaryStage.setTitle("Gestion de Réclamation");
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des réclamations: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void afficherStatistiques() {
        System.out.println("Vue des statistiques déjà active.");
    }

    @FXML
    public void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            if (primaryStage == null) {
                primaryStage = (Stage) logoutBtn.getScene().getWindow();
            }
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            primaryStage.setTitle("Connexion");
        } catch (IOException e) {
            showError("Erreur lors de la déconnexion: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}