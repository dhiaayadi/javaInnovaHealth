package tn.esprit.controllers.reclamation;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import tn.esprit.entities.Reclamation;
import services.ReclamationService;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class IndexReclamationController {

    @FXML private GridPane reclamationGridContainer;
    @FXML private TextField searchField;
    @FXML private Pagination pagination;
    @FXML private Button addBtn;

    private ReclamationService reclamationService;
    private List<Reclamation> reclamations;
    private List<Reclamation> filteredReclamations;

    private static final int ITEMS_PER_PAGE = 6;
    private static final int CARDS_PER_ROW = 3;

    @FXML
    public void initialize() {
        // Initialize services
        reclamationService = new ReclamationService();

        // Load reclamations
        loadReclamations();

        // Setup search functionality
        searchField.textProperty().addListener((observable, oldValue, newValue) -> handleSearch());
    }

    private void loadReclamations() {
        try {
            // Get all reclamations from service
            reclamations = reclamationService.getAll();
            filteredReclamations = reclamations;

            // Configure pagination
            int pageCount = (reclamations.size() + ITEMS_PER_PAGE - 1) / ITEMS_PER_PAGE;
            pagination.setPageCount(Math.max(1, pageCount));
            pagination.setCurrentPageIndex(0);
            pagination.setPageFactory(this::createPage);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(AlertType.ERROR, "Erreur", "Impossible de charger les réclamations: " + e.getMessage());
        }
    }

    private VBox createPage(int pageIndex) {
        reclamationGridContainer.getChildren().clear();

        int startIndex = pageIndex * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, filteredReclamations.size());

        int rowIndex = 0;
        int colIndex = 0;

        for (int i = startIndex; i < endIndex; i++) {
            Reclamation reclamation = filteredReclamations.get(i);
            VBox reclamationCard = createReclamationCard(reclamation);

            reclamationGridContainer.add(reclamationCard, colIndex, rowIndex);

            colIndex++;
            if (colIndex >= CARDS_PER_ROW) {
                colIndex = 0;
                rowIndex++;
            }
        }

        VBox pageContent = new VBox(10);
        pageContent.getChildren().add(reclamationGridContainer);
        return pageContent;
    }

    private VBox createReclamationCard(Reclamation reclamation) {
        VBox card = new VBox(10);
        card.getStyleClass().add("reclamation-card");
        card.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; " +
                      "-fx-border-radius: 5px; -fx-background-radius: 5px; " +
                      "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2); " +
                      "-fx-padding: 15px; -fx-spacing: 10px;");
        card.setPrefWidth(300);
        card.setPadding(new Insets(15));

        // Title with type badge
        HBox titleContainer = new HBox(10);
        titleContainer.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(5);
        Label titleLabel = new Label(reclamation.getName());
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

        Label typeLabel = new Label(reclamation.getType());
        typeLabel.setStyle("-fx-background-color: #4a6baf; -fx-text-fill: white; " +
                           "-fx-padding: 2px 8px; -fx-background-radius: 4px;");

        titleBox.getChildren().addAll(titleLabel, typeLabel);
        HBox.setHgrow(titleBox, Priority.ALWAYS);

        titleContainer.getChildren().add(titleBox);

        // Add image if available
        if (reclamation.getImage() != null && !reclamation.getImage().isEmpty()) {
            try {
                File imageFile = new File("src/main/resources/images/" + reclamation.getImage());
                if (imageFile.exists()) {
                    Image image = new Image(imageFile.toURI().toString(), 60, 60, true, true);
                    ImageView imageView = new ImageView(image);
                    imageView.setFitHeight(60);
                    imageView.setFitWidth(60);
                    imageView.setPreserveRatio(true);
                    titleContainer.getChildren().add(imageView);
                }
            } catch (Exception e) {
                System.err.println("Error loading image: " + e.getMessage());
            }
        }

        // Date and status
        Label dateLabel = new Label("Soumis le: " + reclamation.getDateSoumission().toString());
        dateLabel.setStyle("-fx-text-fill: #666;");

        String statusText = (reclamation.getDateResolution() != null) ?
                           "Résolu le " + reclamation.getDateResolution().toString() :
                           "En attente";
        String statusColor = (reclamation.getDateResolution() != null) ? "#4CAF50" : "#FFA500";

        Label statusLabel = new Label(statusText);
        statusLabel.setStyle("-fx-text-fill: " + statusColor + "; -fx-font-weight: bold;");

        // Comment preview
        String commentPreview = reclamation.getCommentaire();
        if (commentPreview.length() > 100) {
            commentPreview = commentPreview.substring(0, 97) + "...";
        }
        Label commentLabel = new Label(commentPreview);
        commentLabel.setStyle("-fx-text-fill: #333; -fx-wrap-text: true;");
        commentLabel.setWrapText(true);

        // Action buttons
        HBox actionButtons = new HBox(10);
        actionButtons.setAlignment(Pos.CENTER_RIGHT);

        Button viewBtn = new Button("Voir");
        viewBtn.setStyle("-fx-background-color: #4a6baf; -fx-text-fill: white;");
        viewBtn.setOnAction(e -> goToShow(reclamation.getId()));

        Button editBtn = new Button("Modifier");
        editBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        editBtn.setOnAction(e -> goToEdit(reclamation.getId()));

        actionButtons.getChildren().addAll(viewBtn, editBtn);

        // Add all components to card
        card.getChildren().addAll(
            titleContainer,
            dateLabel,
            statusLabel,
            commentLabel,
            actionButtons
        );

        return card;
    }

    @FXML
    public void handleSearch() {
        String query = searchField.getText().trim().toLowerCase();

        if (query.isEmpty()) {
            filteredReclamations = reclamations;
        } else {
            filteredReclamations = reclamationService.searchByNameOrType(query);
        }

        // Update pagination and current page
        int pageCount = (filteredReclamations.size() + ITEMS_PER_PAGE - 1) / ITEMS_PER_PAGE;
        pagination.setPageCount(Math.max(1, pageCount));
        pagination.setCurrentPageIndex(0);
    }

    @FXML
    public void goToAdd() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Reclamation/AddReclamation.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) addBtn.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading AddReclamation.fxml: " + e.getMessage());
        }
    }

    @FXML
    public void goToEdit(int reclamationId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Reclamation/EditReclamation.fxml"));
            Parent root = loader.load();

            EditReclamationController controller = loader.getController();
            controller.loadReclamation(reclamationId);

            Stage stage = (Stage) addBtn.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading EditReclamation.fxml: " + e.getMessage());
        }
    }

    @FXML
    public void goToShow(int reclamationId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Reclamation/ShowReclamation.fxml"));
            Parent root = loader.load();

            ShowReclamationController controller = loader.getController();
            controller.loadReclamation(reclamationId);

            Stage stage = (Stage) addBtn.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading ShowReclamation.fxml: " + e.getMessage());
        }
    }

    @FXML
    public void goToReclamations() {
        // Already on reclamations page
        System.out.println("Already on reclamations page");
    }

    @FXML
    public void goToDossiers() {
        // Navigate to dossier medicale page
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/DossierMedicale/IndexDossierMedicale.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) addBtn.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(AlertType.ERROR, "Erreur", "Impossible de naviguer vers les dossiers médicaux: " + e.getMessage());
        }
    }

    @FXML
    public void goToHome() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/HomeFront.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) addBtn.getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading homepage.fxml: " + e.getMessage());

            // Try alternate path as fallback
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/HomeFront.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) addBtn.getScene().getWindow();
                Scene scene = new Scene(root);
                stage.setScene(scene);
                stage.show();
            } catch (IOException ex) {
                ex.printStackTrace();
                System.err.println("Error navigating to alternate homepage: " + ex.getMessage());
            }
        }
    }

    private void showAlert(AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}