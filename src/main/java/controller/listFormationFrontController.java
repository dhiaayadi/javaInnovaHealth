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

import static tn.esprit.utils.NavigationUtil.navigateTo;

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
    @FXML private Button btnRendezVous;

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
        
        // Make grid responsive
        formationsGrid.prefWidthProperty().bind(scrollPane.widthProperty().subtract(40));
        // Add column constraints to ensure uniform width
        for (int i = 0; i < FORMATIONS_PER_ROW; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / FORMATIONS_PER_ROW);
            column.setHgrow(Priority.ALWAYS);
            formationsGrid.getColumnConstraints().add(column);
        }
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
        VBox card = new VBox(15);
        card.setAlignment(Pos.TOP_CENTER);
        card.getStyleClass().add("formation-card");
        card.setPrefWidth(CARD_WIDTH);
        card.setMaxWidth(CARD_WIDTH);
        
        // Apply modern card styling
        card.setStyle("-fx-background-color: " + CARD_BACKGROUND + ";" +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);" +
                     "-fx-background-radius: 12;" +
                     "-fx-padding: 15;" +
                     "-fx-border-radius: 12;");
        
        // Add hover effect
        card.setOnMouseEntered(e -> {
            card.setStyle(card.getStyle() + 
                         "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 0, 5);" +
                         "-fx-translate-y: -2;");
        });
        
        card.setOnMouseExited(e -> {
            card.setStyle("-fx-background-color: " + CARD_BACKGROUND + ";" +
                         "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);" +
                         "-fx-background-radius: 12;" +
                         "-fx-padding: 15;" +
                         "-fx-border-radius: 12;");
        });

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
        
        // Apply rounded corners and other styling
        imageView.setStyle("-fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 1);");
        
        // Add a StackPane to hold the image with rounded corners
        StackPane imageContainer = new StackPane(imageView);
        imageContainer.setStyle("-fx-background-radius: 8; -fx-padding: 0;");
        imageContainer.getStyleClass().add("image-container");
        
        loadFormationImage(formation, imageView);
        return imageView;
    }

    private Label createTitleLabel(Formation formation) {
        Label label = new Label(formation.getTitre() != null ? formation.getTitre().toUpperCase() : "N/A");
        label.getStyleClass().add("formation-title");
        label.setWrapText(true);
        label.setMaxWidth(CARD_WIDTH - 30);
        
        // Apply modern title styling
        label.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + PRIMARY_COLOR + ";");
        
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
        
        // Apply modern button styling
        button.setStyle("-fx-background-color: " + SECONDARY_COLOR + ";" +
                      "-fx-text-fill: white;" +
                      "-fx-font-weight: bold;" +
                      "-fx-padding: 10 20;" +
                      "-fx-background-radius: 50;" +
                      "-fx-cursor: hand;");
        
        // Add hover effect
        button.setOnMouseEntered(e -> 
            button.setStyle(button.getStyle() + "-fx-background-color: #d83c2b;")
        );
        
        button.setOnMouseExited(e -> 
            button.setStyle("-fx-background-color: " + SECONDARY_COLOR + ";" +
                          "-fx-text-fill: white;" +
                          "-fx-font-weight: bold;" +
                          "-fx-padding: 10 20;" +
                          "-fx-background-radius: 50;" +
                          "-fx-cursor: hand;")
        );
        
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
            if (formation.getImage() == null || formation.getImage().isEmpty()) {
                System.out.println("❌ Formation image path is null or empty");
                setPlaceholderImage(imageView);
                return;
            }
            
            // First try direct path from database
            String imagePath = formation.getImage();
            File direct = new File(imagePath);
            
            // Then try from the uploads directory
            File uploadsFolder = new File("src/main/java/uploads");
            System.out.println("📂 Checking uploads folder: " + uploadsFolder.getAbsolutePath());
            
            if (uploadsFolder.exists() && uploadsFolder.isDirectory()) {
                System.out.println("✅ Uploads folder exists");
                
                // Try to load by filename from uploads folder
                String fileName = new File(imagePath).getName();
                File uploadFile = new File(uploadsFolder, fileName);
                
                if (uploadFile.exists()) {
                    System.out.println("✅ Found image in uploads folder: " + uploadFile.getAbsolutePath());
                    imageView.setImage(new Image(uploadFile.toURI().toString()));
                    return;
                }
                
                // If specific file not found, try to load a random image from uploads folder
                File[] files = uploadsFolder.listFiles((dir, name) -> name.toLowerCase().endsWith(".png") || 
                                                       name.toLowerCase().endsWith(".jpg") || 
                                                       name.toLowerCase().endsWith(".jpeg"));
                if (files != null && files.length > 0) {
                    // Get a consistent image based on formation ID to always show the same image for the same formation
                    int index = formation.getId() % files.length;
                    File randomImage = files[index];
                    System.out.println("✅ Using image from uploads: " + randomImage.getName());
                    imageView.setImage(new Image(randomImage.toURI().toString()));
                    return;
                }
            } else {
                System.out.println("❌ Uploads folder not found at: " + uploadsFolder.getAbsolutePath());
            }
            
            // If direct file exists, use it
            if (direct.exists()) {
                System.out.println("✅ Using direct image path: " + direct.getAbsolutePath());
                imageView.setImage(new Image(direct.toURI().toString()));
                return;
            }
            
            // Fallback to placeholder
            System.out.println("⚠️ No suitable image found, using placeholder");
            setPlaceholderImage(imageView);
        } catch (Exception e) {
            System.err.println("❌ Error loading image: " + e.getMessage());
            e.printStackTrace();
            setPlaceholderImage(imageView);
        }
    }

    private void setPlaceholderImage(ImageView imageView) {
        try {
            // Try to load a default image from resources
            String[] defaultImages = {
                "/images/placeholder.png",
                "/default.png",
                "/medical_folder.png",
                "/logo.png"
            };
            
            // Try each default image path
            for (String path : defaultImages) {
                try {
                    Image placeholder = new Image(getClass().getResourceAsStream(path));
                    if (placeholder != null && !placeholder.isError()) {
                        System.out.println("✅ Loaded placeholder image from: " + path);
                        imageView.setImage(placeholder);
                        return;
                    }
                } catch (Exception e) {
                    System.out.println("⚠️ Could not load placeholder from: " + path);
                }
            }
            
            // If all fails, set a colored background
            System.out.println("⚠️ Using colored background as placeholder");
            imageView.setImage(null);
            imageView.setStyle("-fx-background-color: #e0e0e0; -fx-background-radius: 10;");
        } catch (Exception e) {
            System.err.println("❌ Error setting placeholder: " + e.getMessage());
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

    @FXML
    void openRendezVous(ActionEvent event) {
        try {
            Parent fxml = FXMLLoader.load(getClass().getResource("/FrontRendezVousList.fxml"));
            Scene scene = new Scene(fxml);
            Stage stage = (Stage) scrollPane.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Impossible d'ouvrir la page de rendez-vous",
                    "Une erreur est survenue lors du chargement de la page de rendez-vous.");
            e.printStackTrace();
        }
    }
    @FXML
    void openreclamation(ActionEvent event) {
        try {
            Parent fxml = FXMLLoader.load(getClass().getResource("/Reclamation/IndexReclamation.fxml"));
            Scene scene = new Scene(fxml);
            Stage stage = (Stage) scrollPane.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Impossible d'ouvrir la page de rendez-vous",
                    "Une erreur est survenue lors du chargement de la page de rendez-vous.");
            e.printStackTrace();
        }
    }

    @FXML
    void openmedical(ActionEvent event) throws IOException {
        Parent fxml = FXMLLoader.load(getClass().getResource("/DossierMedicale/indexDossierMedicale.fxml"));
        Scene scene = new Scene(fxml);
        Stage stage = (Stage) scrollPane.getScene().getWindow();
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    public void handleHomeAction(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/homepage.fxml"));
            Scene scene = new Scene(root);
            Stage stage = (Stage) scrollPane.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            showAlert("Erreur", "Impossible d'ouvrir la page d'accueil",
                    "Une erreur est survenue lors du chargement de la page d'accueil.");
        }
    }

}