package controller;

import entite.Offre;
import entite.Sponsor;
import entite.commande;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import service.OffreService;
import service.SponsorService;
import service.commandeService;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StatistiqueController {

    // FXML injected fields for navigation
    @FXML private VBox navButtonsContainer;
    @FXML private Button gestionOffreBtn; // Nouveau bouton
    @FXML private VBox gestionOffreSubMenu; // Conteneur pour le sous-menu
    private Button dashboardBtn; // Bouton déplacé dans le sous-menu
    private Button homeBtn;
    private Button offresBtn;
    private Button sponsorsBtn;
    private Button commandesBtn;
    private Button statistiquesBtn;

    // FXML injected fields for statistics display
    @FXML private BarChart<String, Number> offersBySponsorChart;
    @FXML private PieChart commandeDistributionChart;
    @FXML private TableView<RevenueStat> revenueTable;
    @FXML private TableColumn<RevenueStat, String> offerTitleColumn;
    @FXML private TableColumn<RevenueStat, Double> revenueColumn;
    @FXML private DatePicker startDateFilter;
    @FXML private DatePicker endDateFilter;
    @FXML private Button exportBtn;

    private Stage primaryStage;
    private boolean navVisible = true;
    private boolean gestionOffreMenuVisible = false; // État du sous-menu
    private final OffreService offreService = new OffreService();
    private final SponsorService sponsorService = new SponsorService();
    private final commandeService commandeService = new commandeService();

    // Data lists for statistics
    private ObservableList<RevenueStat> revenueData = FXCollections.observableArrayList();

    // Setter for primary stage
    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    // Initialize method called after FXML is loaded
    @FXML
    public void initialize() {
        setupTableColumns();
        setupDateFilters();
        initializeGestionOffreSubMenu(); // Initialiser le sous-menu
        loadStatisticsData();
        toggleNavigation();
    }

    // Nouvelle méthode pour initialiser le sous-menu
    private void initializeGestionOffreSubMenu() {
        // Créer les boutons du sous-menu
        dashboardBtn = new Button("  Dashboard");
        dashboardBtn.setPrefHeight(53.0);
        dashboardBtn.setPrefWidth(460.0);
        dashboardBtn.getStyleClass().add("nav-btn");
        dashboardBtn.setOnAction(event -> afficherDashboard());

        homeBtn = new Button("  Home");
        homeBtn.setPrefHeight(53.0);
        homeBtn.setPrefWidth(460.0);
        homeBtn.getStyleClass().add("nav-btn");

        offresBtn = new Button("  Offres");
        offresBtn.setPrefHeight(53.0);
        offresBtn.setPrefWidth(460.0);
        offresBtn.getStyleClass().add("nav-btn");
        offresBtn.setOnAction(event -> afficherOffres());

        sponsorsBtn = new Button("  Sponsors");
        sponsorsBtn.setPrefHeight(53.0);
        sponsorsBtn.setPrefWidth(460.0);
        sponsorsBtn.getStyleClass().add("nav-btn");
        sponsorsBtn.setOnAction(event -> afficherSponsors());

        commandesBtn = new Button("  Commandes");
        commandesBtn.setPrefHeight(53.0);
        commandesBtn.setPrefWidth(460.0);
        commandesBtn.getStyleClass().add("nav-btn");
        commandesBtn.setOnAction(event -> afficherCommandes());

        statistiquesBtn = new Button("  Statistiques");
        statistiquesBtn.setPrefHeight(53.0);
        statistiquesBtn.setPrefWidth(460.0);
        statistiquesBtn.getStyleClass().add("nav-btn");
        statistiquesBtn.setOnAction(event -> afficherStatistiques());

        // Ajouter les boutons au sous-menu
        gestionOffreSubMenu.getChildren().addAll(dashboardBtn, homeBtn, offresBtn, sponsorsBtn, commandesBtn, statistiquesBtn);
    }

    // Nouvelle méthode pour afficher/masquer le sous-menu
    @FXML
    private void toggleGestionOffreMenu() {
        gestionOffreMenuVisible = !gestionOffreMenuVisible;
        gestionOffreSubMenu.setVisible(gestionOffreMenuVisible);
        gestionOffreSubMenu.setManaged(gestionOffreMenuVisible);

        // Animation de fondu
        FadeTransition fade = new FadeTransition(Duration.millis(300), gestionOffreSubMenu);
        fade.setFromValue(gestionOffreMenuVisible ? 0 : 1);
        fade.setToValue(gestionOffreMenuVisible ? 1 : 0);
        fade.play();
    }

    // Setup table columns for revenue statistics
    private void setupTableColumns() {
        offerTitleColumn.setCellValueFactory(new PropertyValueFactory<>("offerTitle"));
        revenueColumn.setCellValueFactory(new PropertyValueFactory<>("revenue"));
    }

    // Setup date filter listeners
    private void setupDateFilters() {
        startDateFilter.valueProperty().addListener((obs, oldValue, newValue) -> loadStatisticsData());
        endDateFilter.valueProperty().addListener((obs, oldValue, newValue) -> loadStatisticsData());
    }

    // Load statistics data from services
    private void loadStatisticsData() {
        LocalDate startDate = startDateFilter.getValue();
        LocalDate endDate = endDateFilter.getValue();

        // Load offers by sponsor (BarChart)
        loadOffersBySponsorChart(startDate, endDate);

        // Load commande distribution (PieChart)
        loadCommandeDistributionChart(startDate, endDate);

        // Load revenue statistics (TableView)
        loadRevenueTable(startDate, endDate);
    }

    // Load data for offers by sponsor chart
    private void loadOffersBySponsorChart(LocalDate startDate, LocalDate endDate) {
        if (offersBySponsorChart != null) {
            offersBySponsorChart.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Offers per Sponsor");

            List<Offre> offres = offreService.readAllWithSponsor();
            List<Sponsor> sponsors = sponsorService.readAll();

            // Filter offers by date range if provided
            if (startDate != null && endDate != null) {
                offres = offres.stream()
                        .filter(o -> {
                            try {
                                LocalDate dateDebut = LocalDate.parse(o.getDateDebut().split(" ")[0]);
                                return !dateDebut.isBefore(startDate) && !dateDebut.isAfter(endDate);
                            } catch (Exception e) {
                                return true;
                            }
                        })
                        .collect(Collectors.toList());
            }

            // Count offers per sponsor
            for (Sponsor sponsor : sponsors) {
                long count = offres.stream()
                        .filter(o -> o.getSponsorId() == sponsor.getId())
                        .count();
                series.getData().add(new XYChart.Data<>(sponsor.getNom(), count));
            }

            offersBySponsorChart.getData().add(series);
        } else {
            System.err.println("Warning: offersBySponsorChart is null. Check FXML file for fx:id='offersBySponsorChart'.");
        }
    }

    // Load data for commande distribution chart
    private void loadCommandeDistributionChart(LocalDate startDate, LocalDate endDate) {
        if (commandeDistributionChart != null) {
            commandeDistributionChart.getData().clear();
            List<commande> commandes = commandeService.getAllCommandes();

            // Filter commandes by date range if provided
            if (startDate != null && endDate != null) {
                commandes = commandes.stream()
                        .filter(c -> {
                            LocalDate commandeDate = c.getCreatedAt().toLocalDate();
                            return !commandeDate.isBefore(startDate) && !commandeDate.isAfter(endDate);
                        })
                        .collect(Collectors.toList());
            }

            // Group commandes by offer
            Map<Integer, Long> commandesByOffer = commandes.stream()
                    .flatMap(c -> c.getOffres().stream())
                    .collect(Collectors.groupingBy(Offre::getId, Collectors.counting()));

            // Create PieChart data
            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
            for (Map.Entry<Integer, Long> entry : commandesByOffer.entrySet()) {
                Offre offre = offreService.readById(entry.getKey());
                String title = offre != null ? offre.getTitre() : "Unknown Offer";
                pieChartData.add(new PieChart.Data(title, entry.getValue()));
            }

            commandeDistributionChart.setData(pieChartData);
        } else {
            System.err.println("Warning: commandeDistributionChart is null. Check FXML file for fx:id='commandeDistributionChart'.");
        }
    }

    // Load data for revenue table
    private void loadRevenueTable(LocalDate startDate, LocalDate endDate) {
        revenueData.clear();
        List<commande> commandes = commandeService.getAllCommandes();

        // Filter commandes by date range if provided
        if (startDate != null && endDate != null) {
            commandes = commandes.stream()
                    .filter(c -> {
                        LocalDate commandeDate = c.getCreatedAt().toLocalDate();
                        return !commandeDate.isBefore(startDate) && !commandeDate.isAfter(endDate);
                    })
                    .collect(Collectors.toList());
        }

        // Calculate revenue per offer
        List<commande> finalCommandes = commandes;
        Map<Integer, Double> revenueByOffer = commandes.stream()
                .flatMap(c -> c.getOffres().stream())
                .collect(Collectors.groupingBy(
                        Offre::getId,
                        Collectors.summingDouble(o -> {
                            commande cmd = finalCommandes.stream()
                                    .filter(c -> c.getOffres().contains(o))
                                    .findFirst()
                                    .orElse(null);
                            return cmd != null ? cmd.getMontantTotal() / cmd.getOffres().size() : 0.0;
                        })
                ));

        // Populate table
        for (Map.Entry<Integer, Double> entry : revenueByOffer.entrySet()) {
            Offre offre = offreService.readById(entry.getKey());
            String title = offre != null ? offre.getTitre() : "Unknown Offer";
            revenueData.add(new RevenueStat(title, entry.getValue()));
        }
        revenueTable.setItems(revenueData);
    }

    // Export statistics to CSV
    @FXML
    private void exportStatistics() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Statistics");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = fileChooser.showSaveDialog(primaryStage);

        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                // Write header
                writer.write("Statistic,Value\n");

                // Write offers by sponsor
                for (XYChart.Series<String, Number> series : offersBySponsorChart.getData()) {
                    for (XYChart.Data<String, Number> data : series.getData()) {
                        writer.write(String.format("Offers for %s,%d\n", data.getXValue(), data.getYValue().intValue()));
                    }
                }

                // Write commande distribution
                for (PieChart.Data data : commandeDistributionChart.getData()) {
                    writer.write(String.format("Commandes for %s,%.0f\n", data.getName(), data.getPieValue()));
                }

                // Write revenue
                for (RevenueStat stat : revenueData) {
                    writer.write(String.format("Revenue for %s,%.2f\n", stat.getOfferTitle(), stat.getRevenue()));
                }

                afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Statistiques exportées avec succès !");
            } catch (IOException e) {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Erreur lors de l'exportation : " + e.getMessage());
            }
        }
    }

    // Toggle navigation menu visibility
    @FXML
    private void toggleNavigation() {
        navVisible = !navVisible;
        FadeTransition fade = new FadeTransition(Duration.millis(300), navButtonsContainer);
        fade.setFromValue(navVisible ? 0 : 1);
        fade.setToValue(navVisible ? 1 : 0);
        navButtonsContainer.setDisable(!navVisible);
        fade.play();
    }

    // Navigation actions
    @FXML
    public void afficherOffres() {
        navigateTo("/offre_ajout.fxml", "Offres", controller -> {
            if (controller instanceof OffreController) {
                ((OffreController) controller).setPrimaryStage(primaryStage);
            }
        });
    }

    @FXML
    public void afficherSponsors() {
        navigateTo("/ajouter_sponsor.fxml", "Sponsors", controller -> {
            if (controller instanceof AjouterSponsorController) {
                ((AjouterSponsorController) controller).setStage(primaryStage);
            }
        });
    }

    @FXML
    public void afficherCommandes() {
        navigateTo("/ListeCommande.fxml", "Commandes", controller -> {
            if (controller instanceof ListeCommandeController) {
                ((ListeCommandeController) controller).setPrimaryStage(primaryStage);
            }
        });
    }

    @FXML
    public void afficherStatistiques() {
        // Already on statistics page, no action needed
        System.out.println("Already on Statistiques page");
    }

    @FXML
    public void afficherDashboard() {
        navigateTo("/offre.fxml", "Dashboard", controller -> {
            if (controller instanceof OffreController) {
                ((OffreController) controller).setPrimaryStage(primaryStage);
            }
        });
    }

    // Helper method for navigation
    private void navigateTo(String fxmlPath, String pageName, java.util.function.Consumer<Object> controllerSetup) {
        try {
            if (primaryStage == null) {
                primaryStage = (Stage) navButtonsContainer.getScene().getWindow();
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Object controller = loader.getController();

            if (controller != null) {
                controllerSetup.accept(controller);
            }

            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            primaryStage.show();
        } catch (IOException e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des " + pageName + ": " + e.getMessage());
        }
    }

    // Helper method to show alerts
    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Inner class for revenue table data
    public static class RevenueStat {
        private final String offerTitle;
        private final double revenue;

        public RevenueStat(String offerTitle, double revenue) {
            this.offerTitle = offerTitle;
            this.revenue = revenue;
        }

        public String getOfferTitle() {
            return offerTitle;
        }

        public double getRevenue() {
            return revenue;
        }
    }
}