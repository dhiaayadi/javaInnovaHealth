package controller.DossierMedicale;


import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import tn.esprit.entities.DossierMedicale;
import tn.esprit.services.DossierMedicaleService;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import static tn.esprit.utils.NavigationUtil.navigateTo;

public class IndexDossierMedicaleController {
    private final DossierMedicaleService dossierService = new DossierMedicaleService();
    private final ObservableList<DossierMedicale> dossierList = FXCollections.observableArrayList();
    private final FilteredList<DossierMedicale> filteredList = new FilteredList<>(dossierList); // Use FilteredList
    private int currentPage = 0;
    private static final int ITEMS_PER_PAGE = 6;
    @FXML private VBox statsContainer;
    @FXML private GridPane dossiersGrid;
    @FXML private Pagination pagination;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> bloodGroupFilter;
    @FXML private Button addBtn;
    @FXML private Button resetFiltersBtn;

    @FXML
    public void initialize() {
        initializeBloodGroupFilter();
        loadDossiers();
        setupSearchListener();
        setupBloodGroupFilterListener();
        setupPaginationListener();
        addBtn.setOnAction(this::goToAdd);
        resetFiltersBtn.setOnAction(e -> resetFilters());
        setupBloodGroupStats();
    }
    private void setupBloodGroupStats() {
        try {
            // Create title with icon
            HBox titleBox = new HBox(10);
            titleBox.setAlignment(Pos.CENTER_LEFT);

            Label statsTitle = new Label("📊 Statistiques des Groupes Sanguins");
            statsTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #333;");

            titleBox.getChildren().add(statsTitle);

            // Calculate statistics
            Map<String, Long> bloodGroupStats;
            try {
                bloodGroupStats = dossierService.getBloodGroupStatistics();
            } catch (Exception e) {
                // Create an error display for the stats section
                VBox errorContainer = new VBox(10);
                Label errorTitle = new Label("⚠️ Statistiques non disponibles");
                errorTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #721c24;");
                
                Label errorMsg = new Label("Impossible de charger les statistiques. Erreur de connexion à la base de données.");
                errorMsg.setStyle("-fx-font-size: 14px; -fx-text-fill: #721c24; -fx-wrap-text: true;");
                
                Button retryBtn = new Button("Actualiser");
                retryBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
                retryBtn.setOnAction(event -> setupBloodGroupStats());
                
                errorContainer.getChildren().addAll(errorTitle, errorMsg, retryBtn);
                errorContainer.setStyle("-fx-padding: 20; -fx-background-color: #f8d7da; -fx-background-radius: 10; " +
                        "-fx-border-color: #f5c6cb; -fx-border-radius: 10; -fx-alignment: center;");
                
                // Add to the stats container
                statsContainer.getChildren().clear();
                statsContainer.getChildren().add(errorContainer);
                return;
            }

            // Create chart with improved styling
            PieChart pieChart = createBloodGroupPieChart(bloodGroupStats);
            pieChart.setStyle("-fx-font-size: 12px;");
            pieChart.setAnimated(true);
            // Create summary table with better styling
            GridPane statsGrid = createStatsGrid(bloodGroupStats);
            statsGrid.setStyle("-fx-background-color: #f9f9f9; -fx-border-radius: 5; -fx-padding: 10;");

            // Create a container with shadow and rounded corners
            VBox container = new VBox(15, titleBox, pieChart, statsGrid);
            container.setStyle("-fx-padding: 20; -fx-background-color: white; -fx-background-radius: 10; " +
                    "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 0);");

            // Add to the stats container
            statsContainer.getChildren().clear();
            statsContainer.getChildren().add(container);
            statsContainer.setSpacing(15);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Une erreur s'est produite lors du chargement des statistiques: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private PieChart createBloodGroupPieChart(Map<String, Long> stats) {
        PieChart pieChart = new PieChart();
        pieChart.setTitle("Répartition des Groupes Sanguins");
        pieChart.setLegendVisible(true);
        pieChart.setPrefSize(400, 300);
        pieChart.setStyle("-fx-font-size: 12px; -fx-legend-visible: true; -fx-legend-side: bottom;");

        long total = stats.values().stream().mapToLong(Long::longValue).sum();

        // Define a color palette for the pie chart
        String[] colors = {"#4CAF50", "#2196F3", "#FFC107", "#FF5722", "#9C27B0", "#607D8B", "#009688", "#795548"};

        int colorIndex = 0;
        for (Map.Entry<String, Long> entry : stats.entrySet()) {
            double percentage = total > 0 ? (entry.getValue() * 100.0 / total) : 0;
            PieChart.Data slice = new PieChart.Data(
                    String.format("%s (%.1f%%)", entry.getKey(), percentage),
                    entry.getValue()
            );
            pieChart.getData().add(slice);

            // Apply color to each slice
            if (colorIndex < colors.length) {
                final String color = colors[colorIndex % colors.length];
                slice.getNode().setStyle("-fx-pie-color: " + color + ";");
                colorIndex++;
            }
        }

        return pieChart;
    }

    private GridPane createStatsGrid(Map<String, Long> stats) {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));
        grid.setStyle("-fx-background-color: #f5f5f5; -fx-background-radius: 5;");

        // Header with improved styling
        Label header1 = new Label("Groupe Sanguin");
        Label header2 = new Label("Nombre de Patients");
        header1.setStyle("-fx-font-weight: bold; -fx-text-fill: #333; -fx-font-size: 14;");
        header2.setStyle("-fx-font-weight: bold; -fx-text-fill: #333; -fx-font-size: 14;");

        grid.add(header1, 0, 0);
        grid.add(header2, 1, 0);

        // Add separator
        Separator separator = new Separator();
        grid.add(separator, 0, 1, 2, 1);
        GridPane.setMargin(separator, new Insets(0, 0, 5, 0));

        // Data rows with alternating colors
        int row = 2;
        long total = stats.values().stream().mapToLong(Long::longValue).sum();

        for (Map.Entry<String, Long> entry : stats.entrySet()) {
            Label groupLabel = new Label(entry.getKey());
            groupLabel.setStyle("-fx-font-size: 13;");

            // Calculate percentage
            double percentage = total > 0 ? (entry.getValue() * 100.0 / total) : 0;
            Label countLabel = new Label(String.format("%,d", entry.getValue()));
            Label percentLabel = new Label(String.format("(%.1f%%)", percentage));
            percentLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12;");

            HBox countBox = new HBox(5, countLabel, percentLabel);
            countBox.setAlignment(Pos.CENTER_LEFT);

            // Alternate row colors
            if (row % 2 == 0) {
                groupLabel.setStyle("-fx-font-size: 13; -fx-background-color: #f0f0f0; -fx-padding: 5;");
                countBox.setStyle("-fx-font-size: 13; -fx-background-color: #f0f0f0; -fx-padding: 5;");
            }

            grid.add(groupLabel, 0, row);
            grid.add(countBox, 1, row);

            row++;
        }

        // Total row with different styling
        Separator totalSeparator = new Separator();
        grid.add(totalSeparator, 0, row, 2, 1);
        GridPane.setMargin(totalSeparator, new Insets(5, 0, 5, 0));

        row++;

        Label totalLabel = new Label("Total");
        Label totalCountLabel = new Label(String.format("%,d", total));
        totalLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #333; -fx-font-size: 14;");
        totalCountLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #333; -fx-font-size: 14;");

        grid.add(totalLabel, 0, row);
        grid.add(totalCountLabel, 1, row);

        return grid;
    }

    private void initializeBloodGroupFilter() {
        bloodGroupFilter.getItems().addAll(
                "Tous",
                "A+", "A-",
                "B+", "B-",
                "AB+", "AB-",
                "O+", "O-"
        );
        bloodGroupFilter.setValue("Tous");
    }

    private void loadDossiers() {
        try {
            List<DossierMedicale> dossiers;
            try {
                dossiers = dossierService.getAll();
                
                // Log the number of dossiers fetched for debugging
                System.out.println("Fetched " + dossiers.size() + " dossiers from database");
                
                // Check if any dossiers are null
                int nullCount = 0;
                for (DossierMedicale dossier : dossiers) {
                    if (dossier == null) {
                        nullCount++;
                    }
                }
                if (nullCount > 0) {
                    System.out.println("Warning: " + nullCount + " null dossiers found in the result set");
                }
                
            } catch (Exception ex) {
                // Handle database connection error
                showAlert("Erreur de Connexion", 
                    "Impossible de charger les dossiers médicaux: " + ex.getMessage(), Alert.AlertType.ERROR);
                
                // Create empty grid with error message
                dossiersGrid.getChildren().clear();
                Label errorLabel = new Label("Impossible de se connecter à la base de données");
                errorLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #721c24;");
                
                VBox errorContainer = new VBox(10, errorLabel);
                errorContainer.setStyle("-fx-alignment: center; -fx-padding: 20;");
                
                Button retryButton = new Button("Réessayer");
                retryButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
                retryButton.setOnAction(e -> loadDossiers());
                
                errorContainer.getChildren().add(retryButton);
                dossiersGrid.add(errorContainer, 0, 0, 3, 1);
                
                return;
            }
            
            // Clear and repopulate the list
            dossierList.clear();
            dossierList.addAll(dossiers);
            
            // Reset filter predicates to ensure all dossiers are shown initially
            resetFilters();
            
            // Refresh the display
            refreshList();
            setupBloodGroupStats(); // Actualiser les stats
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Une erreur s'est produite lors du chargement des dossiers: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void refreshList() {
        // Calculate total pages based on the filtered list size
        int totalItems = filteredList.size();
        int totalPages = (int) Math.ceil((double) totalItems / ITEMS_PER_PAGE);
        
        // Ensure we have at least one page even if there are no items
        pagination.setPageCount(Math.max(1, totalPages));
        
        // Log pagination information for debugging
        System.out.println("Filtered items: " + totalItems + ", Pages: " + Math.max(1, totalPages));
        
        // Update UI with current page data
        updateDossierList(currentPage);
    }

    private void updateDossierList(int page) {
        dossiersGrid.getChildren().clear();

        int start = page * ITEMS_PER_PAGE;
        int end = Math.min(start + ITEMS_PER_PAGE, filteredList.size());

        int row = 0;
        int col = 0;

        for (int i = start; i < end; i++) {
            DossierMedicale dossier = filteredList.get(i);
            VBox card = createDossierCard(dossier);
            dossiersGrid.add(card, col, row);

            col++;
            if (col >= 3) {
                col = 0;
                row++;
            }
        }
    }

    private VBox createDossierCard(DossierMedicale dossier) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-border-radius: 5; -fx-border-color: #ddd;");

        Label idLabel = new Label("Dossier #" + dossier.getId());
         idLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: black;");

        Label dateLabel = new Label("Date: " + dossier.getDatecreation());
        dateLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: black;");

        Label bloodLabel = new Label("Groupe sanguin: " + dossier.getGroupe_sanguin());
        bloodLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: black;");

        HBox buttonBox = new HBox(10);
        buttonBox.setStyle("-fx-alignment: center;");

        Button detailBtn = new Button("Détails");
        detailBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        detailBtn.setOnAction(e -> showDossierDetails(dossier));

        Button editBtn = new Button("Modifier");
        editBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        editBtn.setOnAction(e -> goToEdit(dossier));

        Button deleteBtn = new Button("Supprimer");
        deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        deleteBtn.setOnAction(e -> handleDelete(dossier));

        buttonBox.getChildren().addAll(detailBtn, editBtn, deleteBtn);
        card.getChildren().addAll(idLabel, dateLabel, bloodLabel, buttonBox);

        return card;
    }

    private void showDossierDetails(DossierMedicale dossier) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/DossierMedicale/showDossierMedicale.fxml"));
            Parent root = loader.load();

            tn.esprit.controllers.DossierMedicale.ShowDossierMedicaleController controller = loader.getController();
            controller.setDossier(dossier);

            Stage stage = (Stage) dossiersGrid.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Détails du dossier médical");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir les détails: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void goToEdit(DossierMedicale dossier) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/DossierMedicale/EditDossierMedicale.fxml"));
            Parent root = loader.load();

            tn.esprit.controllers.DossierMedicale.EditDossierMedicaleController controller = loader.getController();
            controller.setDossierData(dossier);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Modifier le dossier");
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("Press ESC to exit full screen");
            stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
            stage.showAndWait();

            loadDossiers();
        } catch (IOException e) {
            showAlert("Erreur", "Impossible d'ouvrir l'éditeur", Alert.AlertType.ERROR);
        }
    }

    private void handleDelete(DossierMedicale dossier) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le dossier #" + dossier.getId());
        alert.setContentText("Êtes-vous sûr de vouloir supprimer ce dossier?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                dossierService.delete(dossier.getId());
                loadDossiers();
            }
        });
    }

    private void setupSearchListener() {
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            updateFilters();
        });
    }

    private void setupBloodGroupFilterListener() {
        bloodGroupFilter.valueProperty().addListener((obs, oldVal, newVal) -> {
            updateFilters();
        });
    }

    private void updateFilters() {
        Predicate<DossierMedicale> searchPredicate = dossier ->
                searchField.getText() == null || searchField.getText().isEmpty() ||
                        String.valueOf(dossier.getId()).contains(searchField.getText().toLowerCase()) ||
                        dossier.getDatecreation().toString().toLowerCase().contains(searchField.getText().toLowerCase()) ||
                        dossier.getGroupe_sanguin().toLowerCase().contains(searchField.getText().toLowerCase());

        Predicate<DossierMedicale> bloodGroupPredicate = dossier ->
                bloodGroupFilter.getValue() == null ||
                        bloodGroupFilter.getValue().equals("Tous") ||
                        dossier.getGroupe_sanguin().equals(bloodGroupFilter.getValue());

        filteredList.setPredicate(searchPredicate.and(bloodGroupPredicate));
        currentPage = 0;
        pagination.setCurrentPageIndex(0);
        refreshList();
    }

    private void resetFilters() {
        // Clear the search field
        searchField.clear();
        
        // Reset blood group filter to "Tous"
        bloodGroupFilter.setValue("Tous");
        
        // Clear any existing predicates on the filtered list
        filteredList.setPredicate(dossier -> true);
        
        // Reset to first page
        currentPage = 0;
        if (pagination != null) {
            pagination.setCurrentPageIndex(0);
        }
    }

    private void setupPaginationListener() {
        pagination.currentPageIndexProperty().addListener((obs, oldVal, newVal) -> {
            currentPage = newVal.intValue();
            updateDossierList(currentPage);
        });
    }

    @FXML
    private void goToAdd(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/DossierMedicale/AddDossierMedicale.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Nouveau dossier médical");
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("Press ESC to exit full screen");
            stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
            stage.showAndWait();

            loadDossiers();
        } catch (IOException e) {
            showAlert("Erreur", "Impossible d'ouvrir le formulaire d'ajout", Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void goToReclamations(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/Reclamation/indexReclamation.fxml"));
        Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        currentStage.setScene(new Scene(root));
        currentStage.setTitle("Dossiers Médicaux");
    }
    @FXML
    private void goToDossiers(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/DossierMedicale/indexDossierMedicale.fxml"));
        Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        currentStage.setScene(new Scene(root));
        currentStage.setTitle("Dossiers Médicaux");
    }
    @FXML
    void handleHOME(ActionEvent event) throws IOException {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/hello-view.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Dashboard");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de naviguer vers le dashboard: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

}
