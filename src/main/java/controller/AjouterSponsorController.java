package controller;

import entite.Sponsor;
import javafx.animation.FadeTransition;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import service.SponsorService;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.regex.Pattern;

public class AjouterSponsorController {

    @FXML private TextField nomField;
    @FXML private Label nomLabel;
    @FXML private Label errorNomLabel;
    @FXML private TextField siteWebField;
    @FXML private Label siteWebLabel;
    @FXML private Label errorSiteWebLabel;
    @FXML private TextField contactField;
    @FXML private Label contactLabel;
    @FXML private Label errorContactLabel;
    @FXML private TextField logoField;
    @FXML private Label logoLabel;
    @FXML private Label errorLogoLabel;
    @FXML private ImageView logoImageView;
    @FXML private TextField searchField;

    @FXML private TableView<Sponsor> sponsorTable;
    @FXML private TableColumn<Sponsor, Integer> idColumn;
    @FXML private TableColumn<Sponsor, String> nomColumn;
    @FXML private TableColumn<Sponsor, String> siteWebColumn;
    @FXML private TableColumn<Sponsor, String> contactColumn;
    @FXML private TableColumn<Sponsor, String> logoColumn;
    @FXML private TableColumn<Sponsor, Void> actionColumn;

    @FXML private Button enregistrerBtn;
    @FXML private VBox navButtonsContainer;
    @FXML private Button gestionOffreBtn;
    @FXML private VBox gestionOffreSubMenu;
    private Button dashboardBtn;

    private Button offresBtn;
    private Button sponsorsBtn;
    private Button commandesSubBtn;
    private Button statistiquesBtn;

    private Stage stage;
    private OffreController offreController;
    private final SponsorService sponsorService = new SponsorService();
    private ObservableList<Sponsor> sponsorsData = FXCollections.observableArrayList();
    private FilteredList<Sponsor> filteredSponsors;
    private Sponsor sponsorEnCoursDeModification = null;
    private boolean gestionOffreMenuVisible = false;

    private static final String LOGO_DIRECTORY = "src/main/resources/logos/";

    private final BooleanProperty nomValid = new SimpleBooleanProperty(false);
    private final BooleanProperty siteWebValid = new SimpleBooleanProperty(false);
    private final BooleanProperty contactValid = new SimpleBooleanProperty(false);
    private final BooleanProperty logoValid = new SimpleBooleanProperty(false);

    private final Pattern alphabeticPattern = Pattern.compile("^[\\p{L}\\s]*$");
    private final Pattern urlPattern = Pattern.compile("^(https?://)?([\\w-]+\\.)+[\\w-]+(/[\\w-./?%&=]*)?$");
    private final Pattern emailPattern = Pattern.compile("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$");

    @FXML
    private void initialize() {
        configurerTableSponsors();
        chargerSponsors();
        setupRechercheDynamique();
        creerDossierLogos();
        setupValidation();
        initializeGestionOffreSubMenu();
    }

    private void configurerTableSponsors() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nomColumn.setCellValueFactory(new PropertyValueFactory<>("nom"));
        siteWebColumn.setCellValueFactory(new PropertyValueFactory<>("siteweb"));
        contactColumn.setCellValueFactory(new PropertyValueFactory<>("contact"));

        logoColumn.setCellFactory(param -> new TableCell<>() {
            private final ImageView imageView = new ImageView();

            {
                imageView.setFitHeight(50.0);
                imageView.setFitWidth(50.0);
                imageView.setPreserveRatio(true);
                setGraphic(imageView);
                setAlignment(javafx.geometry.Pos.CENTER);
            }

            @Override
            protected void updateItem(String logoPath, boolean empty) {
                super.updateItem(logoPath, empty);
                if (empty || logoPath == null || logoPath.trim().isEmpty()) {
                    imageView.setImage(null);
                } else {
                    File logoFile = new File(logoPath);
                    if (logoFile.exists() && logoFile.isFile()) {
                        try {
                            imageView.setImage(new Image(logoFile.toURI().toString()));
                        } catch (Exception e) {
                            imageView.setImage(null);
                        }
                    } else {
                        imageView.setImage(null);
                    }
                }
            }
        });
        logoColumn.setCellValueFactory(new PropertyValueFactory<>("logo"));

        configurerColonneActions();
    }

    private void setupRechercheDynamique() {
        filteredSponsors = new FilteredList<>(sponsorsData, p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredSponsors.setPredicate(sponsor -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                if (sponsor.getNom().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (sponsor.getSiteweb().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (sponsor.getContact().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                return false;
            });
        });

        SortedList<Sponsor> sortedSponsors = new SortedList<>(filteredSponsors);
        sortedSponsors.comparatorProperty().bind(sponsorTable.comparatorProperty());
        sponsorTable.setItems(sortedSponsors);
    }

    @FXML
    private void rechercherSponsors() {
        String recherche = searchField.getText();
        if (recherche != null && !recherche.isEmpty()) {
            afficherAlerte(Alert.AlertType.INFORMATION, "Résultats de recherche",
                    filteredSponsors.size() + " sponsors trouvés pour : " + recherche);
        }
    }

    private void configurerColonneActions() {
        actionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button modifierBtn = new Button("Modifier");
            private final Button supprimerBtn = new Button("Supprimer");
            private final HBox pane = new HBox(5, modifierBtn, supprimerBtn);

            {
                modifierBtn.getStyleClass().add("button-modifier");
                supprimerBtn.getStyleClass().add("button-supprimer");

                modifierBtn.setOnAction(event -> modifierSponsor(getTableView().getItems().get(getIndex())));
                supprimerBtn.setOnAction(event -> supprimerSponsor(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
    }

    private void chargerSponsors() {
        sponsorsData.clear();
        sponsorsData.addAll(sponsorService.readAll());
    }

    private void creerDossierLogos() {
        File logoDir = new File(LOGO_DIRECTORY);
        if (!logoDir.exists()) {
            logoDir.mkdirs();
        }
    }

    private void setupValidation() {
        nomField.textProperty().addListener((obs, oldValue, newValue) -> {
            String nom = newValue == null ? "" : newValue.trim();
            if (nom.isEmpty()) {
                errorNomLabel.setText("Le nom est obligatoire");
                nomLabel.setStyle("-fx-text-fill: #e74c3c;");
                nomValid.set(false);
            } else if (nom.length() > 100) {
                errorNomLabel.setText("Maximum 100 caractères");
                nomLabel.setStyle("-fx-text-fill: #e74c3c;");
                nomValid.set(false);
            } else if (!alphabeticPattern.matcher(nom).matches()) {
                errorNomLabel.setText("Caractères alphabétiques uniquement");
                nomLabel.setStyle("-fx-text-fill: #e74c3c;");
                nomValid.set(false);
            } else {
                errorNomLabel.setText("");
                nomLabel.setStyle("-fx-text-fill: #2c3e50;");
                nomValid.set(true);
            }
            validateAllFields();
        });

        siteWebField.textProperty().addListener((obs, oldValue, newValue) -> {
            String siteWeb = newValue == null ? "" : newValue.trim();
            if (siteWeb.isEmpty()) {
                errorSiteWebLabel.setText("Le site web est obligatoire");
                siteWebLabel.setStyle("-fx-text-fill: #e74c3c;");
                siteWebValid.set(false);
            } else if (siteWeb.length() > 200) {
                errorSiteWebLabel.setText("Maximum 200 caractères");
                siteWebLabel.setStyle("-fx-text-fill: #e74c3c;");
                siteWebValid.set(false);
            } else if (!urlPattern.matcher(siteWeb).matches()) {
                errorSiteWebLabel.setText("URL invalide (ex: https://example.com)");
                siteWebLabel.setStyle("-fx-text-fill: #e74c3c;");
                siteWebValid.set(false);
            } else {
                errorSiteWebLabel.setText("");
                siteWebLabel.setStyle("-fx-text-fill: #2c3e50;");
                siteWebValid.set(true);
            }
            validateAllFields();
        });

        contactField.textProperty().addListener((obs, oldValue, newValue) -> {
            String contact = newValue == null ? "" : newValue.trim();
            if (contact.isEmpty()) {
                errorContactLabel.setText("Le contact est obligatoire");
                contactLabel.setStyle("-fx-text-fill: #e74c3c;");
                contactValid.set(false);
            } else if (contact.length() > 100) {
                errorContactLabel.setText("Maximum 100 caractères");
                contactLabel.setStyle("-fx-text-fill: #e74c3c;");
                contactValid.set(false);
            } else if (!emailPattern.matcher(contact).matches()) {
                errorContactLabel.setText("Email invalide (ex: nom@domaine.com)");
                contactLabel.setStyle("-fx-text-fill: #e74c3c;");
                contactValid.set(false);
            } else {
                errorContactLabel.setText("");
                contactLabel.setStyle("-fx-text-fill: #2c3e50;");
                contactValid.set(true);
            }
            validateAllFields();
        });

        logoField.textProperty().addListener((obs, oldValue, newValue) -> {
            String logoPath = newValue == null ? "" : newValue.trim();
            if (logoPath.isEmpty()) {
                errorLogoLabel.setText("Le logo est obligatoire");
                logoLabel.setStyle("-fx-text-fill: #e74c3c;");
                logoValid.set(false);
                logoImageView.setImage(null);
            } else {
                File logoFile = new File(logoPath);
                if (!logoFile.exists() || !logoFile.isFile()) {
                    errorLogoLabel.setText("Chemin invalide");
                    logoLabel.setStyle("-fx-text-fill: #e74c3c;");
                    logoValid.set(false);
                    logoImageView.setImage(null);
                } else {
                    String lowerCasePath = logoPath.toLowerCase();
                    if (!lowerCasePath.endsWith(".png") && !lowerCasePath.endsWith(".jpg") && !lowerCasePath.endsWith(".jpeg")) {
                        errorLogoLabel.setText("Format PNG, JPG ou JPEG requis");
                        logoLabel.setStyle("-fx-text-fill: #e74c3c;");
                        logoValid.set(false);
                        logoImageView.setImage(null);
                    } else {
                        errorLogoLabel.setText("");
                        logoLabel.setStyle("-fx-text-fill: #2c3e50;");
                        logoValid.set(true);
                        try {
                            logoImageView.setImage(new Image(logoFile.toURI().toString()));
                        } catch (Exception e) {
                            logoImageView.setImage(null);
                        }
                    }
                }
            }
            validateAllFields();
        });

        BooleanBinding allFieldsValid = nomValid.and(siteWebValid).and(contactValid).and(logoValid);
        enregistrerBtn.disableProperty().bind(allFieldsValid.not());
    }

    private void validateAllFields() {
        String nom = nomField.getText();
        nomField.setText(nom);
        String siteWeb = siteWebField.getText();
        siteWebField.setText(siteWeb);
        String contact = contactField.getText();
        contactField.setText(contact);
        String logo = logoField.getText();
        logoField.setText(logo);
    }

    private void initializeGestionOffreSubMenu() {
        dashboardBtn = new Button("  Dashboard");
        dashboardBtn.setPrefHeight(53.0);
        dashboardBtn.setPrefWidth(460.0);
        dashboardBtn.getStyleClass().add("nav-btn");
        dashboardBtn.setOnAction(this::afficherDashboard);



        offresBtn = new Button("  Offres");
        offresBtn.setPrefHeight(53.0);
        offresBtn.setPrefWidth(460.0);
        offresBtn.getStyleClass().add("nav-btn");
        offresBtn.setOnAction(this::naviguerVersOffres);

        sponsorsBtn = new Button("  Sponsors");
        sponsorsBtn.setPrefHeight(53.0);
        sponsorsBtn.setPrefWidth(460.0);
        sponsorsBtn.getStyleClass().add("nav-btn");

        commandesSubBtn = new Button("  Commandes");
        commandesSubBtn.setPrefHeight(53.0);
        commandesSubBtn.setPrefWidth(460.0);
        commandesSubBtn.getStyleClass().add("nav-btn");
        commandesSubBtn.setOnAction(this::naviguerVersCommandes);

        statistiquesBtn = new Button("  Statistiques");
        statistiquesBtn.setPrefHeight(53.0);
        statistiquesBtn.setPrefWidth(460.0);
        statistiquesBtn.getStyleClass().add("nav-btn");
        statistiquesBtn.setOnAction(this::afficherStatistiques);

        gestionOffreSubMenu.getChildren().addAll(dashboardBtn, offresBtn, sponsorsBtn, commandesSubBtn, statistiquesBtn);
    }
    @FXML
    public void afficherDashboard(ActionEvent event) {
        try {
            Node source = (Node) event.getSource();
            Stage stage = (Stage) source.getScene().getWindow();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main_dashboard.fxml"));
            Parent root = loader.load();

            Scene scene = stage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                stage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            stage.show();
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de revenir à la page des offres: " + e.getMessage());
        }
    }

    @FXML
    private void toggleGestionOffreMenu() {
        gestionOffreMenuVisible = !gestionOffreMenuVisible;
        gestionOffreSubMenu.setVisible(gestionOffreMenuVisible);
        gestionOffreSubMenu.setManaged(gestionOffreMenuVisible);

        FadeTransition fade = new FadeTransition(Duration.millis(300), gestionOffreSubMenu);
        fade.setFromValue(gestionOffreMenuVisible ? 0 : 1);
        fade.setToValue(gestionOffreMenuVisible ? 1 : 0);
        fade.play();
    }

    private void modifierSponsor(Sponsor sponsor) {
        sponsorEnCoursDeModification = sponsor;
        nomField.setText(sponsor.getNom());
        siteWebField.setText(sponsor.getSiteweb());
        contactField.setText(sponsor.getContact());
        logoField.setText(sponsor.getLogo());

        String logoPath = sponsor.getLogo();
        if (logoPath != null && !logoPath.trim().isEmpty()) {
            File logoFile = new File(logoPath);
            if (logoFile.exists() && logoFile.isFile()) {
                try {
                    logoImageView.setImage(new Image(logoFile.toURI().toString()));
                } catch (Exception e) {
                    logoImageView.setImage(null);
                }
            } else {
                logoImageView.setImage(null);
            }
        } else {
            logoImageView.setImage(null);
        }
        validateAllFields();
    }

    private void supprimerSponsor(Sponsor sponsor) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText(null);
        alert.setContentText("Êtes-vous sûr de vouloir supprimer le sponsor " + sponsor.getNom() + " ?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                boolean suppressionReussie = sponsorService.delete(sponsor);
                if (suppressionReussie) {
                    afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Sponsor supprimé avec succès !");
                    chargerSponsors();
                } else {
                    afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Échec de la suppression du sponsor");
                }
            } catch (Exception e) {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur", e.getMessage());
            }
        }
    }

    @FXML
    private void enregistrerSponsor() {
        try {
            Sponsor sponsor = sponsorEnCoursDeModification != null ?
                    sponsorEnCoursDeModification : new Sponsor();

            sponsor.setNom(nomField.getText().trim());
            sponsor.setSiteweb(siteWebField.getText().trim());
            sponsor.setContact(contactField.getText().trim());
            sponsor.setLogo(logoField.getText().trim());

            if (sponsorEnCoursDeModification == null) {
                sponsorService.create(sponsor);
                afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Sponsor ajouté avec succès !");
            } else {
                sponsorService.update(sponsor);
                afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Sponsor modifié avec succès !");
            }

            sponsorEnCoursDeModification = null;
            viderChamps();
            chargerSponsors();

        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", e.getMessage());
        }
    }

    @FXML
    private void parcourirLogo() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sélectionner un logo");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg")
        );

        File selectedFile = fileChooser.showOpenDialog(stage);
        if (selectedFile != null) {
            try {
                String fileName = System.currentTimeMillis() + "_" + selectedFile.getName();
                Path destinationPath = Paths.get(LOGO_DIRECTORY, fileName);
                Files.copy(selectedFile.toPath(), destinationPath);
                logoField.setText(destinationPath.toString());
                logoImageView.setImage(new Image(destinationPath.toUri().toString()));
            } catch (IOException e) {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de copier le fichier : " + e.getMessage());
                logoImageView.setImage(null);
            }
        }
    }

    private void viderChamps() {
        nomField.clear();
        siteWebField.clear();
        contactField.clear();
        logoField.clear();

        errorNomLabel.setText("");
        errorSiteWebLabel.setText("");
        errorContactLabel.setText("");
        errorLogoLabel.setText("");

        nomLabel.setStyle("-fx-text-fill: #2c3e50;");
        siteWebLabel.setStyle("-fx-text-fill: #2c3e50;");
        contactLabel.setStyle("-fx-text-fill: #2c3e50;");
        logoLabel.setStyle("-fx-text-fill: #2c3e50;");

        logoImageView.setImage(null);
        validateAllFields();
    }

    @FXML
    private void fermerFenetre(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/offre_ajout.fxml"));
            Parent root = loader.load();
            OffreController controller = loader.getController();
            controller.setPrimaryStage(stage);
            Scene scene = ((Node) event.getSource()).getScene();
            scene.setRoot(root);
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de retourner à la page des offres: " + e.getMessage());
        }
    }

    @FXML
    private void naviguerVersOffres(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/offre_ajout.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 1315, 810);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Gestion des Offres");
            stage.show();
        } catch (IOException e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des offres: " + e.getMessage());
        }
    }

    @FXML
    private void naviguerVersCommandes(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ListeCommande.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root, 1315, 810);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Liste des Commandes");
            stage.show();
        } catch (IOException e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des commandes: " + e.getMessage());
        }
    }

    @FXML
    private void afficherStatistiques(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/statistique.fxml"));
            Parent root = loader.load();
            StatistiqueController controller = loader.getController();
            controller.setPrimaryStage(stage);
            Scene scene = new Scene(root, 1315, 810);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Statistiques");
            stage.show();
        } catch (IOException e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des statistiques: " + e.getMessage());
        }
    }

    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void setOffreController(OffreController offreController) {
        this.offreController = offreController;
    }
}