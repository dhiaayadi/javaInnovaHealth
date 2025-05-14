package controller;

import entities.Formation;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import services.ServiceFormation;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class listFormationFrontController {

    // Constantes de style
    private static final String PRIMARY_COLOR = "#1d255c";
    private static final String SECONDARY_COLOR = "#f04e3c";
    private static final String CARD_BACKGROUND = "#ffffff";
    private static final int CARD_WIDTH = 350;
    private static final int IMAGE_HEIGHT = 180;
    private static final int FORMATIONS_PER_ROW = 3;

    @FXML private ScrollPane scrollPane;
    @FXML private GridPane formationsGrid;
    @FXML private HBox navBar;
    @FXML private Button userButton;
    @FXML private VBox userMenu;
    @FXML private Button btnInscription;

    private final ServiceFormation formationService = new ServiceFormation();

    @FXML
    public void initialize() {
        configureStyles();
        setupScrollPane();
        loadFormations();
        userMenu.setVisible(false);
    }

    private void configureStyles() {
        navBar.getStyleClass().add("nav-bar-container");
        for (javafx.scene.Node node : navBar.getChildren()) {
            if (node instanceof Button && !node.equals(userButton)) {
                Button btn = (Button) node;
                btn.getStyleClass().add("nav-button");
                if (btn.getText().equals("Formations")) {
                    btn.getStyleClass().add("active-nav");
                }
            }
        }
    }

    private void setupScrollPane() {
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        formationsGrid.setHgap(20);
        formationsGrid.setVgap(30);
        formationsGrid.setStyle("-fx-padding: 20;");
    }

    private void loadFormations() {
        List<Formation> allFormations = formationService.Show();
        if (allFormations == null || allFormations.isEmpty()) {
            showNoFormationsMessage();
            return;
        }
        displayFormationsInGrid(allFormations);
    }

    private void showNoFormationsMessage() {
        Label message = new Label("Aucune formation disponible pour le moment");
        message.setStyle("-fx-text-fill: " + PRIMARY_COLOR + "; -fx-font-size: 16px; -fx-font-weight: bold;");
        formationsGrid.add(message, 0, 0);
    }

    private void displayFormationsInGrid(List<Formation> formations) {
        int row = 0;
        int col = 0;
        for (Formation formation : formations) {
            VBox card = createFormationCard(formation);
            formationsGrid.add(card, col, row);
            col = (col + 1) % FORMATIONS_PER_ROW;
            if (col == 0) row++;
        }
    }

    private VBox createFormationCard(Formation formation) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.TOP_CENTER);
        card.getStyleClass().add("formation-card");
        card.setPrefWidth(CARD_WIDTH);
        card.setMaxWidth(CARD_WIDTH);

        ImageView formationImage = createImageView(formation);
        Label titleLabel = createTitleLabel(formation);
        VBox detailsBox = createDetailsBox(formation);
        Button inscriptionButton = createInscriptionButton(formation);

        card.getChildren().addAll(formationImage, titleLabel, detailsBox, inscriptionButton);
        return card;
    }

    private ImageView createImageView(Formation formation) {
        ImageView imageView = new ImageView();
        imageView.setFitWidth(CARD_WIDTH - 30);
        imageView.setFitHeight(IMAGE_HEIGHT);
        imageView.setPreserveRatio(false);
        imageView.getStyleClass().add("formation-image");
        loadFormationImage(formation, imageView);
        return imageView;
    }

    private Label createTitleLabel(Formation formation) {
        Label label = new Label(formation.getTitre() != null ? formation.getTitre().toUpperCase() : "N/A");
        label.getStyleClass().add("formation-title");
        label.setWrapText(true);
        label.setMaxWidth(CARD_WIDTH - 30);
        return label;
    }

    private VBox createDetailsBox(Formation formation) {
        VBox detailsBox = new VBox(8);
        detailsBox.setAlignment(Pos.TOP_LEFT);
        addDetailRow(detailsBox, "Date:", formation.getDate_debut());
        addDetailRow(detailsBox, "Lieu:", formation.getLieu());
        addDetailRow(detailsBox, "Prix:", formation.getPrix() + " TND");
        return detailsBox;
    }

    private Button createInscriptionButton(Formation formation) {
        Button button = new Button("S'inscrire");
        button.getStyleClass().add("inscription-button");
        button.setOnAction(e -> openInscriptionForm(formation));
        return button;
    }

    private void addDetailRow(VBox container, String label, Object value) {
        HBox row = new HBox(5);
        row.setAlignment(Pos.CENTER_LEFT);
        Label nameLabel = new Label(label);
        nameLabel.getStyleClass().add("detail-label");
        Label valueLabel = new Label(value != null ? value.toString() : "N/A");
        valueLabel.getStyleClass().add("detail-value");
        row.getChildren().addAll(nameLabel, valueLabel);
        container.getChildren().add(row);
    }

    private void loadFormationImage(Formation formation, ImageView imageView) {
        try {
            String imagePath = "/Users/elatebourbi/Desktop/projetpi_gestionformation 2/src/main/java/uploads/"+formation.getImage();
            File file = new File(imagePath);
            if (file.exists()) {
                imageView.setImage(new Image(file.toURI().toString()));
                return;
            }
            setPlaceholderImage(imageView);
        } catch (Exception e) {
            setPlaceholderImage(imageView);
        }
    }

    private void setPlaceholderImage(ImageView imageView) {
        try {
            Image placeholder = new Image(getClass().getResourceAsStream("/images/placeholder.png"));
            imageView.setImage(placeholder);
        } catch (Exception e) {
            imageView.setStyle("-fx-background-color: #e0e0e0; -fx-background-radius: 10;");
        }
    }

    private void openInscriptionForm(Formation formation) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/inscription.fxml"));
            Parent root = loader.load();

            inscriptionController controller = loader.getController();
            controller.setIdFor(formation.getId());

            Stage stage = new Stage();
            stage.setTitle("Inscription - " + formation.getTitre());
            stage.setScene(new Scene(root));

            Stage mainStage = (Stage) scrollPane.getScene().getWindow();
            stage.initOwner(mainStage);
            stage.initModality(Modality.WINDOW_MODAL);

            stage.showAndWait();

        } catch (IOException e) {
            showAlert("Erreur", "Impossible d'ouvrir le formulaire",
                    "Une erreur est survenue lors du chargement du formulaire d'inscription.");
        }
    }

    @FXML
    void open_ListInscriptions(ActionEvent event) throws IOException {
        Parent fxml = FXMLLoader.load(getClass().getResource("/gui/listFormationInscritFront.fxml"));
        Stage stage = new Stage();
        stage.setTitle("Liste des inscriptions");
        stage.setScene(new Scene(fxml));
        stage.showAndWait();
    }

    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    private void handleUserButtonAction() {
        userMenu.setVisible(!userMenu.isVisible());
    }

    public void handleEditProfileAction(ActionEvent actionEvent) {
        // Implémentation de la modification du profil
    }

    public void handleLogoutAction(ActionEvent actionEvent) {
        // Implémentation de la déconnexion
    }
}