package controller;

import entite.Offre;
import entite.Sponsor;
import javafx.animation.FadeTransition;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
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
import javafx.util.StringConverter;
import service.OffreService;
import service.SponsorService;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public class OffreController {

    @FXML private TextField titreField;
    @FXML private Label errorTitreLabel;
    @FXML private TextField descriptionField;
    @FXML private Label errorDescriptionLabel;
    @FXML private DatePicker dateDebutField;
    @FXML private Label errorDateDebutLabel;
    @FXML private DatePicker dateFinField;
    @FXML private Label errorDateFinLabel;
    @FXML private TextField remiseField;
    @FXML private Label errorRemiseLabel;
    @FXML private TextField prixField;
    @FXML private Label errorPrixLabel;
    @FXML private TextField imageField;
    @FXML private Label errorImageLabel;
    @FXML private ComboBox<Sponsor> sponsorCombo;
    @FXML private Label errorSponsorLabel;
    @FXML private TableView<Offre> offreTable;
    @FXML private TextField searchField;
    @FXML private Button ajouterBtn;
    @FXML private Button modifierBtn;
    @FXML private Button annulerBtn;
    @FXML private Button parcourirBtn;
    @FXML private Button analyseMLBtn;
    @FXML private Label formTitle;
    @FXML private Label predictionLabel;
    @FXML private VBox navButtonsContainer;
    @FXML private Button gestionOffreBtn;
    @FXML private VBox gestionOffreSubMenu;
    private Button dashboardBtn;

    private Button offresBtn;
    private Button sponsorsBtn;
    private Button commandesBtn;
    private Button statistiquesBtn;

    private final OffreService offreService = new OffreService();
    private final SponsorService sponsorService = new SponsorService();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private Stage primaryStage;
    private boolean navVisible = true;
    private boolean gestionOffreMenuVisible = false;
    private ObservableList<Offre> offresList;
    private FilteredList<Offre> filteredOffres;
    private Offre offreEnCoursDeModification;

    // Validation flags
    private final BooleanProperty titreValid = new SimpleBooleanProperty(false);
    private final BooleanProperty descriptionValid = new SimpleBooleanProperty(false);
    private final BooleanProperty dateDebutValid = new SimpleBooleanProperty(false);
    private final BooleanProperty dateFinValid = new SimpleBooleanProperty(false);
    private final BooleanProperty remiseValid = new SimpleBooleanProperty(false);
    private final BooleanProperty prixValid = new SimpleBooleanProperty(false);
    private final BooleanProperty imageValid = new SimpleBooleanProperty(false);
    private final BooleanProperty sponsorValid = new SimpleBooleanProperty(false);

    // Regex for alphabetic characters (including accented characters and spaces)
    private final Pattern alphabeticPattern = Pattern.compile("^[\\p{L}\\s]*$");

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    @FXML
    public void initialize() {
        chargerSponsors();
        configurerTableOffres();
        chargerOffres();
        toggleNavigation();

        modifierBtn.setVisible(false);
        annulerBtn.setVisible(false);

        parcourirBtn.setOnAction(event -> parcourirImage());
        if (analyseMLBtn != null) {
            analyseMLBtn.setOnAction(event -> runMLAnalysis());
        } else {
            System.err.println("Warning: analyseMLBtn is null. Check FXML file for fx:id='analyseMLBtn'.");
        }

        setupsValidation();
        setupSearch();
        initializeGestionOffreSubMenu();
    }

    private void initializeGestionOffreSubMenu() {
        if (gestionOffreSubMenu == null) {
            System.err.println("Warning: gestionOffreSubMenu is null. Check FXML file for fx:id='gestionOffreSubMenu'.");
            return;
        }

        // Créer les boutons du sous-menu
        dashboardBtn = new Button("  Dashboard");
        dashboardBtn.setPrefHeight(53.0);
        dashboardBtn.setPrefWidth(460.0);
        dashboardBtn.getStyleClass().add("nav-btn");
        dashboardBtn.setOnAction(this::afficherDashboard);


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

        statistiquesBtn = new Button("  Statistiques");
        statistiquesBtn.setPrefHeight(53.0);
        statistiquesBtn.setPrefWidth(460.0);
        statistiquesBtn.getStyleClass().add("nav-btn");
        statistiquesBtn.setOnAction(this::afficherStatistiques);

        // Ajouter les boutons au sous-menu
        gestionOffreSubMenu.getChildren().addAll(dashboardBtn, offresBtn, sponsorsBtn, commandesBtn, statistiquesBtn);
    }

    @FXML
    private void toggleGestionOffreMenu() {
        if (gestionOffreSubMenu == null) {
            System.err.println("Erreur: Impossible de basculer le menu - gestionOffreSubMenu est null");
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Le sous-menu n'est pas disponible. Vérifiez la configuration FXML.");
            return;
        }

        gestionOffreMenuVisible = !gestionOffreMenuVisible;
        gestionOffreSubMenu.setVisible(gestionOffreMenuVisible);
        gestionOffreSubMenu.setManaged(gestionOffreMenuVisible);

        // Animation de fondu
        FadeTransition fade = new FadeTransition(Duration.millis(300), gestionOffreSubMenu);
        fade.setFromValue(gestionOffreMenuVisible ? 0 : 1);
        fade.setToValue(gestionOffreMenuVisible ? 1 : 0);
        fade.play();
    }

    private void setupSearch() {
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldValue, newValue) -> {
                filteredOffres.setPredicate(offre -> {
                    if (newValue == null || newValue.trim().isEmpty()) {
                        return true;
                    }
                    String lowerCaseFilter = newValue.trim().toLowerCase();
                    return (offre.getTitre() != null && offre.getTitre().toLowerCase().contains(lowerCaseFilter)) ||
                            (offre.getDescription() != null && offre.getDescription().toLowerCase().contains(lowerCaseFilter)) ||
                            (offre.getSponsorNom() != null && offre.getSponsorNom().toLowerCase().contains(lowerCaseFilter));
                });
            });
        } else {
            System.err.println("Warning: searchField is null. Check FXML file for fx:id='searchField'.");
        }
    }

    private void setupsValidation() {
        titreField.textProperty().addListener((obs, oldValue, newValue) -> {
            String titre = newValue == null ? "" : newValue.trim();
            if (titre.isEmpty()) {
                errorTitreLabel.setText("Le titre est obligatoire");
                titreValid.set(false);
            } else if (titre.length() > 100) {
                errorTitreLabel.setText("Maximum 100 caractères");
                titreValid.set(false);
            } else if (!alphabeticPattern.matcher(titre).matches()) {
                errorTitreLabel.setText("Caractères alphabétiques uniquement");
                titreValid.set(false);
            } else {
                errorTitreLabel.setText("");
                titreValid.set(true);
            }
            validateAllFields();
        });

        descriptionField.textProperty().addListener((obs, oldValue, newValue) -> {
            String description = newValue == null ? "" : newValue.trim();
            if (description.isEmpty()) {
                errorDescriptionLabel.setText("La description est obligatoire");
                descriptionValid.set(false);
            } else if (description.length() > 500) {
                errorDescriptionLabel.setText("Maximum 500 caractères");
                descriptionValid.set(false);
            } else if (!alphabeticPattern.matcher(description).matches()) {
                errorDescriptionLabel.setText("Caractères alphabétiques uniquement");
                descriptionValid.set(false);
            } else {
                errorDescriptionLabel.setText("");
                descriptionValid.set(true);
            }
            validateAllFields();
        });

        dateDebutField.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null) {
                errorDateDebutLabel.setText("Date de début obligatoire");
                dateDebutValid.set(false);
            } else {
                errorDateDebutLabel.setText("");
                dateDebutValid.set(true);
            }
            validateDateFin();
            validateAllFields();
        });

        dateFinField.valueProperty().addListener((obs, oldValue, newValue) -> {
            validateDateFin();
            validateAllFields();
        });

        remiseField.textProperty().addListener((obs, oldValue, newValue) -> {
            String remiseText = newValue == null ? "" : newValue.trim();
            if (remiseText.isEmpty()) {
                errorRemiseLabel.setText("Remise obligatoire");
                remiseValid.set(false);
            } else {
                try {
                    int remise = Integer.parseInt(remiseText);
                    if (remise < 0 || remise > 100) {
                        errorRemiseLabel.setText("Entre 0 et 100");
                        remiseValid.set(false);
                    } else {
                        errorRemiseLabel.setText("");
                        remiseValid.set(true);
                    }
                } catch (NumberFormatException e) {
                    errorRemiseLabel.setText("Nombre invalide");
                    remiseValid.set(false);
                }
            }
            validateAllFields();
        });

        prixField.textProperty().addListener((obs, oldValue, newValue) -> {
            String prixText = newValue == null ? "" : newValue.trim();
            if (prixText.isEmpty()) {
                errorPrixLabel.setText("Prix obligatoire");
                prixValid.set(false);
            } else {
                try {
                    int prix = Integer.parseInt(prixText);
                    if (prix < 0) {
                        errorPrixLabel.setText("Prix doit être positif");
                        prixValid.set(false);
                    } else {
                        errorPrixLabel.setText("");
                        prixValid.set(true);
                    }
                } catch (NumberFormatException e) {
                    errorPrixLabel.setText("Nombre invalide");
                    prixValid.set(false);
                }
            }
            validateAllFields();
        });

        imageField.textProperty().addListener((obs, oldValue, newValue) -> {
            String imagePath = newValue == null ? "" : newValue.trim();
            if (imagePath.isEmpty()) {
                errorImageLabel.setText("Image obligatoire");
                imageValid.set(false);
            } else {
                File imageFile = new File(imagePath);
                if (!imageFile.exists() || !imageFile.isFile()) {
                    errorImageLabel.setText("Chemin invalide");
                    imageValid.set(false);
                } else {
                    String lowerCasePath = imagePath.toLowerCase();
                    if (!lowerCasePath.endsWith(".png") && !lowerCasePath.endsWith(".jpg") && !lowerCasePath.endsWith(".jpeg")) {
                        errorImageLabel.setText("Format PNG, JPG ou JPEG requis");
                        imageValid.set(false);
                    } else {
                        errorImageLabel.setText("");
                        imageValid.set(true);
                    }
                }
            }
            validateAllFields();
        });

        sponsorCombo.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null) {
                errorSponsorLabel.setText("Sponsor obligatoire");
                sponsorValid.set(false);
            } else {
                errorSponsorLabel.setText("");
                sponsorValid.set(true);
            }
            validateAllFields();
        });

        BooleanBinding allFieldsValid = titreValid.and(descriptionValid).and(dateDebutValid)
                .and(dateFinValid).and(remiseValid).and(prixValid).and(imageValid).and(sponsorValid);
        ajouterBtn.disableProperty().bind(allFieldsValid.not());
        modifierBtn.disableProperty().bind(allFieldsValid.not());
    }

    private void validateDateFin() {
        LocalDate dateFin = dateFinField.getValue();
        LocalDate dateDebut = dateDebutField.getValue();
        if (dateFin == null) {
            errorDateFinLabel.setText("Date de fin obligatoire");
            dateFinValid.set(false);
        } else if (dateDebut != null && dateFin.isBefore(dateDebut)) {
            errorDateFinLabel.setText("Doit être après date de début");
            dateFinValid.set(false);
        } else {
            errorDateFinLabel.setText("");
            dateFinValid.set(true);
        }
    }

    private void validateAllFields() {
        String titre = titreField.getText();
        titreField.setText(titre);
        String description = descriptionField.getText();
        descriptionField.setText(description);
        String remise = remiseField.getText();
        remiseField.setText(remise);
        String prix = prixField.getText();
        prixField.setText(prix);
        String image = imageField.getText();
        imageField.setText(image);
    }

    @FXML
    private void parcourirImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir une image");
        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter(
                "Images (*.png, *.jpg, *.jpeg)", "*.png", "*.jpg", "*.jpeg");
        fileChooser.getExtensionFilters().add(extFilter);

        File file = fileChooser.showOpenDialog(primaryStage);
        if (file != null) {
            imageField.setText(file.getAbsolutePath());
        }
    }

    private void chargerSponsors() {
        sponsorCombo.setItems(FXCollections.observableArrayList(sponsorService.readAll()));
        sponsorCombo.setConverter(new StringConverter<Sponsor>() {
            @Override
            public String toString(Sponsor sponsor) {
                return sponsor != null ? sponsor.getNom() : "";
            }

            @Override
            public Sponsor fromString(String string) {
                return sponsorCombo.getItems().stream()
                        .filter(sponsor -> sponsor.getNom().equals(string))
                        .findFirst().orElse(null);
            }
        });
    }

    private void chargerOffres() {
        try {
            offresList = FXCollections.observableArrayList(offreService.readAllWithSponsor());
            filteredOffres = new FilteredList<>(offresList, p -> true);
            offreTable.setItems(filteredOffres);
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de charger les offres: " + e.getMessage());
        }
    }

    private void configurerTableOffres() {
        offreTable.getColumns().clear();

        TableColumn<Offre, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Offre, String> titreCol = new TableColumn<>("Titre");
        titreCol.setCellValueFactory(new PropertyValueFactory<>("titre"));

        TableColumn<Offre, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));

        TableColumn<Offre, String> dateDebutCol = new TableColumn<>("Date Début");
        dateDebutCol.setCellValueFactory(new PropertyValueFactory<>("dateDebut"));
        dateDebutCol.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    try {
                        LocalDateTime dateTime = LocalDateTime.parse(item, dateFormatter);
                        setText(dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                    } catch (Exception e) {
                        setText(item);
                    }
                }
            }
        });

        TableColumn<Offre, String> dateFinCol = new TableColumn<>("Date Fin");
        dateFinCol.setCellValueFactory(new PropertyValueFactory<>("dateFin"));
        dateFinCol.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    try {
                        LocalDateTime dateTime = LocalDateTime.parse(item, dateFormatter);
                        setText(dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                    } catch (Exception e) {
                        setText(item);
                    }
                }
            }
        });

        TableColumn<Offre, Integer> remiseCol = new TableColumn<>("Remise");
        remiseCol.setCellValueFactory(new PropertyValueFactory<>("remise"));

        TableColumn<Offre, Integer> prixCol = new TableColumn<>("Prix");
        prixCol.setCellValueFactory(new PropertyValueFactory<>("prix"));

        TableColumn<Offre, String> imageCol = new TableColumn<>("Image");
        imageCol.setCellValueFactory(new PropertyValueFactory<>("image"));
        imageCol.setCellFactory(param -> new TableCell<>() {
            private final ImageView imageView = new ImageView();
            {
                imageView.setFitHeight(50);
                imageView.setFitWidth(50);
                imageView.setPreserveRatio(true);
            }

            @Override
            protected void updateItem(String imagePath, boolean empty) {
                super.updateItem(imagePath, empty);
                if (empty || imagePath == null || imagePath.isEmpty()) {
                    setGraphic(null);
                } else {
                    try {
                        File file = new File(imagePath);
                        if (file.exists()) {
                            Image image = new Image(file.toURI().toString());
                            imageView.setImage(image);
                            setGraphic(imageView);
                        } else {
                            setGraphic(null);
                        }
                    } catch (Exception e) {
                        setGraphic(null);
                    }
                }
            }
        });

        TableColumn<Offre, String> sponsorCol = new TableColumn<>("Sponsor");
        sponsorCol.setCellValueFactory(new PropertyValueFactory<>("sponsorNom"));

        TableColumn<Offre, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Modifier");
            private final Button deleteBtn = new Button("Supprimer");
            private final HBox container = new HBox(5, editBtn, deleteBtn);

            {
                editBtn.getStyleClass().add("button-modifier");
                deleteBtn.getStyleClass().add("button-supprimer");

                editBtn.setOnAction(event -> {
                    Offre offre = getTableView().getItems().get(getIndex());
                    modifierOffre(offre);
                });

                deleteBtn.setOnAction(event -> {
                    Offre offre = getTableView().getItems().get(getIndex());
                    supprimerOffre(offre);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : container);
            }
        });

        offreTable.getColumns().addAll(idCol, titreCol, descCol, dateDebutCol,
                dateFinCol, remiseCol, prixCol, imageCol, sponsorCol, actionsCol);
    }

    private void modifierOffre(Offre offre) {
        this.offreEnCoursDeModification = offre;

        titreField.setText(offre.getTitre() != null ? offre.getTitre() : "");
        descriptionField.setText(offre.getDescription() != null ? offre.getDescription() : "");
        remiseField.setText(offre.getRemise() >= 0 ? String.valueOf(offre.getRemise()) : "");
        prixField.setText(offre.getPrix() >= 0 ? String.valueOf(offre.getPrix()) : "");
        imageField.setText(offre.getImage() != null ? offre.getImage() : "");

        try {
            if (offre.getDateDebut() != null && !offre.getDateDebut().isEmpty()) {
                LocalDateTime dateDebut = LocalDateTime.parse(offre.getDateDebut(), dateFormatter);
                dateDebutField.setValue(dateDebut.toLocalDate());
            } else {
                dateDebutField.setValue(null);
            }
        } catch (Exception e) {
            dateDebutField.setValue(null);
            afficherAlerte(Alert.AlertType.WARNING, "Avertissement", "Format de date de début invalide pour l'offre.");
        }

        try {
            if (offre.getDateFin() != null && !offre.getDateFin().isEmpty()) {
                LocalDateTime dateFin = LocalDateTime.parse(offre.getDateFin(), dateFormatter);
                dateFinField.setValue(dateFin.toLocalDate());
            } else {
                dateFinField.setValue(null);
            }
        } catch (Exception e) {
            dateFinField.setValue(null);
            afficherAlerte(Alert.AlertType.WARNING, "Avertissement", "Format de date de fin invalide pour l'offre.");
        }

        sponsorCombo.getSelectionModel().clearSelection();
        if (offre.getSponsorId() > 0) {
            Optional<Sponsor> sponsorOpt = sponsorCombo.getItems().stream()
                    .filter(s -> s.getId() == offre.getSponsorId())
                    .findFirst();
            if (sponsorOpt.isPresent()) {
                sponsorCombo.setValue(sponsorOpt.get());
            } else {
                afficherAlerte(Alert.AlertType.WARNING, "Avertissement", "Le sponsor associé à l'offre n'a pas été trouvé.");
            }
        }

        formTitle.setText("MODIFIER L'OFFRE");
        ajouterBtn.setVisible(false);
        modifierBtn.setVisible(true);
        annulerBtn.setVisible(true);

        validateAllFields();
    }

    private void supprimerOffre(Offre offre) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText(null);
        alert.setContentText("Êtes-vous sûr de vouloir supprimer l'offre : " + offre.getTitre() + " ?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                if (offreService.isOffreReferenced(offre.getId())) {
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                    confirm.setTitle("Dépendances détectées");
                    confirm.setHeaderText(null);
                    confirm.setContentText("L'offre est associée à des commandes. Voulez-vous la désactiver à la place ?");
                    Optional<ButtonType> resultDesactiver = confirm.showAndWait();
                    if (resultDesactiver.isPresent() && resultDesactiver.get() == ButtonType.OK) {
                        desactiverOffre(offre);
                    }
                    return;
                }

                boolean success = offreService.delete(offre);
                if (success) {
                    offresList.remove(offre);
                    afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Offre supprimée avec succès");
                } else {
                    afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Échec de la suppression de l'offre.");
                }
            } catch (Exception e) {
                System.err.println("Erreur lors de la suppression de l'offre : " + e.getMessage());
                afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Erreur inattendue lors de la suppression : " + e.getMessage());
                chargerOffres();
            }
        }
    }

    private void desactiverOffre(Offre offre) {
        try {
            boolean success = offreService.deactivate(offre);
            if (success) {
                offresList.remove(offre);
                afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Offre désactivée avec succès");
            } else {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Échec de la désactivation de l'offre.");
            }
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la désactivation : " + e.getMessage());
            chargerOffres();
        }
    }

    @FXML
    private void enregistrerOffre() {
        try {
            Offre offre = offreEnCoursDeModification != null ? offreEnCoursDeModification : new Offre();

            offre.setTitre(titreField.getText().trim());
            offre.setDescription(descriptionField.getText().trim());

            LocalDate dateDebut = dateDebutField.getValue();
            LocalDateTime dateDebutWithTime = dateDebut.atStartOfDay();
            offre.setDateDebut(dateDebutWithTime.format(dateFormatter));

            LocalDate dateFin = dateFinField.getValue();
            LocalDateTime dateFinWithTime = dateFin.atTime(23, 59, 59);
            offre.setDateFin(dateFinWithTime.format(dateFormatter));

            offre.setRemise(Integer.parseInt(remiseField.getText().trim()));
            offre.setPrix(Integer.parseInt(prixField.getText().trim()));
            offre.setImage(imageField.getText().trim());
            offre.setSponsorId(sponsorCombo.getValue().getId());
            offre.setActive(true);

            if (offreEnCoursDeModification == null) {
                boolean success = offreService.create(offre);
                if (success) {
                    afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Offre ajoutée avec succès !");
                } else {
                    afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Échec de l'ajout de l'offre.");
                }
            } else {
                boolean success = offreService.update(offre);
                if (success) {
                    afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Offre modifiée avec succès !");
                } else {
                    afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Échec de la modification de l'offre.");
                }
            }

            reinitialiserInterface();
            chargerOffres();

        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", e.getMessage());
        }
    }

    @FXML
    private void annulerModification() {
        reinitialiserInterface();
    }

    private void reinitialiserInterface() {
        titreField.clear();
        descriptionField.clear();
        dateDebutField.setValue(null);
        dateFinField.setValue(null);
        remiseField.clear();
        prixField.clear();
        imageField.clear();
        sponsorCombo.getSelectionModel().clearSelection();

        errorTitreLabel.setText("");
        errorDescriptionLabel.setText("");
        errorDateDebutLabel.setText("");
        errorDateFinLabel.setText("");
        errorRemiseLabel.setText("");
        errorPrixLabel.setText("");
        errorImageLabel.setText("");
        errorSponsorLabel.setText("");

        offreEnCoursDeModification = null;
        formTitle.setText("AJOUTER UNE OFFRE");
        ajouterBtn.setVisible(true);
        modifierBtn.setVisible(false);
        annulerBtn.setVisible(false);

        validateAllFields();
    }

    @FXML
    private void toggleNavigation() {
        if (navButtonsContainer == null) {
            System.err.println("Erreur: Impossible de basculer la navigation - navButtonsContainer est null");
            return;
        }

        navVisible = !navVisible;
        FadeTransition fade = new FadeTransition(Duration.millis(300), navButtonsContainer);
        fade.setFromValue(navVisible ? 0 : 1);
        fade.setToValue(navVisible ? 1 : 0);
        navButtonsContainer.setDisable(!navVisible);
        fade.play();
    }

    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    public void afficherSponsors(ActionEvent event) {
        try {
            if (primaryStage == null && event.getSource() instanceof Node) {
                Node node = (Node) event.getSource();
                primaryStage = (Stage) node.getScene().getWindow();
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ajouter_sponsor.fxml"));
            Parent root = loader.load();

            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            primaryStage.show();
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir la page des sponsors: " + e.getMessage());
        }
    }

    @FXML
    public void afficherOffres(ActionEvent actionEvent) {
        try {
            if (primaryStage == null && actionEvent.getSource() instanceof Node) {
                Node node = (Node) actionEvent.getSource();
                primaryStage = (Stage) node.getScene().getWindow();
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/offre_ajout.fxml"));
            Parent root = loader.load();

            OffreController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            primaryStage.show();
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des offres: " + e.getMessage());
        }
    }

    @FXML
    public void afficherCommandes(ActionEvent actionEvent) {
        try {
            if (primaryStage == null && actionEvent.getSource() instanceof Node) {
                Node node = (Node) actionEvent.getSource();
                primaryStage = (Stage) node.getScene().getWindow();
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ListeCommande.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des commandes: " + e.getMessage());
        }
    }

    @FXML
    public void afficherStatistiques(ActionEvent actionEvent) {
        try {
            if (primaryStage == null && actionEvent.getSource() instanceof Node) {
                Node node = (Node) actionEvent.getSource();
                primaryStage = (Stage) node.getScene().getWindow();
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/statistique.fxml"));
            Parent root = loader.load();

            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            primaryStage.show();
        } catch (Exception e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page des statistiques: " + e.getMessage());
        }
    }

    public void setSponsorComboValue(Sponsor sponsor) {
        if (sponsor != null) {
            sponsorCombo.getSelectionModel().select(sponsor);
        }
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
    private void runMLAnalysis() {
        try {
            File scriptFile = new File("atendu_offre/predict_offers.py");
            if (!scriptFile.exists()) {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Script ML introuvable à l'emplacement: " + scriptFile.getAbsolutePath());
                return;
            }

            ProcessBuilder pb = new ProcessBuilder("python", scriptFile.getAbsolutePath());
            pb.redirectErrorStream(true);
            Process process = pb.start();

            BufferedReader reader = new BufferedReader(new java.io.InputStreamReader(process.getInputStream()));
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Erreur lors de l'exécution du script ML: " + output.toString());
                return;
            }

            File jsonFile = new File("predictions.json");
            if (!jsonFile.exists()) {
                afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Fichier de prédictions non trouvé.");
                return;
            }

            Gson gson = new Gson();
            try (FileReader fileReader = new FileReader(jsonFile)) {
                List<Prediction> predictions = gson.fromJson(fileReader, new TypeToken<List<Prediction>>(){}.getType());
                StringBuilder predictionText = new StringBuilder("Prédictions des offres populaires :\n");
                for (Prediction pred : predictions) {
                    Offre offre = offreService.readById(pred.offre_predite);
                    String offreTitre = offre != null ? offre.getTitre() : "Offre ID " + pred.offre_predite;
                    predictionText.append("Projet: ").append(pred.projet)
                            .append(" -> Offre prédite: ").append(offreTitre).append("\n");
                }
                predictionLabel.setText(predictionText.toString());
            }
        } catch (IOException | InterruptedException e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Erreur lors de l'analyse ML: " + e.getMessage());
        }
    }

    private static class Prediction {
        String projet;
        int offre_predite;
    }
}