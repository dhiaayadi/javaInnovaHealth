package tn.esprit.controllers.reclamation.client;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import tn.esprit.controllers.BaseController;
import tn.esprit.controllers.reclamation.AddReponseController;
import tn.esprit.entities.Reclamation;
import services.ReclamationService;

import java.io.IOException;
import java.util.List;

public class ModernIndexReclamationController extends BaseController {

    private final ReclamationService reclamationService = new ReclamationService();
    private final ObservableList<Reclamation> reclamationList = FXCollections.observableArrayList();
    private int currentPage = 0;
    private static final int ITEMS_PER_PAGE = 6; // 3 items per row (2 rows per page)

    @FXML private GridPane reclamationGridContainer;
    @FXML private Pagination pagination;
    @FXML private TextField searchField;
    @FXML private Button addBtn;

    @FXML
    public void initialize() {
        loadReclamations();
        setupSearchListener();
        setupPaginationListener();
    }

    private void loadReclamations() {
        List<Reclamation> reclamations = reclamationService.getAll();
        reclamationList.clear();
        reclamationList.addAll(reclamations);
        refreshList();
    }

    @FXML
    private void refreshList() {
        List<Reclamation> allReclamations = reclamationList;
        int totalPages = (int) Math.ceil((double) allReclamations.size() / ITEMS_PER_PAGE);
        pagination.setPageCount(totalPages == 0 ? 1 : totalPages);
        updateReclamationList(currentPage);
    }

    private void updateReclamationList(int page) {
        reclamationGridContainer.getChildren().clear();

        List<Reclamation> allReclamations = reclamationList;
        int start = page * ITEMS_PER_PAGE;
        int end = Math.min(start + ITEMS_PER_PAGE, allReclamations.size());
        List<Reclamation> pageReclamations = allReclamations.subList(start, end);

        int row = 0;
        int col = 0;

        for (Reclamation reclamation : pageReclamations) {
            VBox card = createReclamationCard(reclamation);
            reclamationGridContainer.add(card, col, row);

            col++;
            if (col >= 3) { // 3 cards per row
                col = 0;
                row++;
            }
        }
    }

    private VBox createReclamationCard(Reclamation reclamation) {
        VBox card = new VBox();
        card.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-border-radius: 5; -fx-border-color: #ddd; -fx-spacing: 10;");
        card.setPrefWidth(300);
        card.setMaxWidth(300);

        Label nameLabel = new Label(reclamation.getName());
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label typeLabel = new Label("Type: " + reclamation.getType());
        typeLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #555;");

        Label dateLabel = new Label("Submitted: " + reclamation.getDateSoumission());
        dateLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #777;");

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        if (reclamation.getDateResolution() != null) {
            statusLabel.setText("Status: Resolved");
            statusLabel.setStyle("-fx-text-fill: #4CAF50;");
        } else {
            statusLabel.setText("Status: Pending");
            statusLabel.setStyle("-fx-text-fill: #FFA500;");
        }

        // Button container
        HBox buttonBox = new HBox(10);
        buttonBox.setStyle("-fx-alignment: center; -fx-padding: 5;");

        // View Details Button
        Button detailButton = new Button("View");
        detailButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        detailButton.setOnAction(event -> goToDetails(reclamation));

        // Edit Button
        Button editButton = new Button("Edit");
        editButton.setStyle("-fx-background-color: #FFA500; -fx-text-fill: white;");
        editButton.setOnAction(event -> goToEdit(reclamation));

        // Delete Button
        Button deleteButton = new Button("Delete");
        deleteButton.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");
        deleteButton.setOnAction(event -> handleDelete(reclamation));

        buttonBox.getChildren().addAll(detailButton, editButton, deleteButton);
        card.getChildren().addAll(nameLabel, typeLabel, dateLabel, statusLabel, buttonBox);

        return card;
    }

    private void handleDelete(Reclamation reclamation) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Are you sure you want to delete this reclamation?");
        alert.setContentText("This will also delete all associated responses.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                reclamationService.delete(reclamation.getId());
                loadReclamations();
            }
        });
    }

    private void setupSearchListener() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            String query = newValue.trim();
            List<Reclamation> filtered = reclamationService.searchByNameOrType(query);

            reclamationList.clear();
            reclamationList.addAll(filtered);

            currentPage = 0;
            refreshList();
        });
    }

    private void goToDetails(Reclamation reclamation) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Reclamation/client/ShowReclamation.fxml"));
            Parent root = loader.load();

            //declaration of controller show
            ShowReclamationController controller = loader.getController();
            
            // This method exists in ShowReclamationController
            controller.setReclamation(reclamation);

            Stage stage = new Stage();
            stage.setTitle("Reclamation Details");
            stage.setScene(new Scene(root));
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("Press ESC to exit full screen");
            stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
            stage.showAndWait();

            loadReclamations();
        } catch (IOException e) {
            showAlert("Error", "Could not load the details form", Alert.AlertType.ERROR);
        }
    }

    private void goToEdit(Reclamation reclamation) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Reclamation/client/EditReclamation.fxml"));
            Parent root = loader.load();

            EditReclamationController controller = loader.getController();
            // Use setReclamationData instead of setReclamation
            controller.setReclamationData(reclamation);

            Stage stage = new Stage();
            stage.setTitle("Edit Reclamation");
            stage.setScene(new Scene(root));
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("Press ESC to exit full screen");
            stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
            stage.showAndWait();

            loadReclamations();
        } catch (IOException e) {
            showAlert("Error", "Could not load the edit form", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText().trim();
        List<Reclamation> filtered = reclamationService.searchByNameOrType(query);
        reclamationList.clear();
        reclamationList.addAll(filtered);
        currentPage = 0;
        refreshList();
    }

    private void setupPaginationListener() {
        pagination.currentPageIndexProperty().addListener((observable, oldValue, newValue) -> {
            currentPage = newValue.intValue();
            updateReclamationList(currentPage);
        });
    }

    @FXML
    private void goToAdd(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Reclamation/client/AddReclamation.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Add New Reclamation");
            stage.setScene(new Scene(root));
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("Press ESC to exit full screen");
            stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
            stage.showAndWait();

            loadReclamations();
        } catch (IOException e) {
            System.out.println(e);
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
} 