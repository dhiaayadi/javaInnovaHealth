package controller;

import entities.Service;
import javafx.animation.FadeTransition;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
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
import models.GrammarCheckResponse;
import services.GrammarCheckService;
import services.ServiceService;
import com.google.gson.Gson;

import java.io.File;
import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public class ServiceController {

    @FXML private TextField nomField;
    @FXML private TextArea contentArea;
    @FXML private DatePicker createdPicker;
    @FXML private ComboBox<String> categorieCombo;
    @FXML private CheckBox dispoDomicileCheck;
    @FXML private Spinner<Integer> dureeSpinner;
    @FXML private TextField prixField;
    @FXML private TextField imageField;
    @FXML private Label errorLabel;
    @FXML private Label nomErrorLabel;
    @FXML private Label contentErrorLabel;
    @FXML private Label categorieErrorLabel;
    @FXML private Label prixErrorLabel;
    @FXML private Label imageErrorLabel;
    @FXML private TableView<Service> serviceTable;
    @FXML private TableColumn<Service, String> imageColumn;
    @FXML private TableColumn<Service, Void> actionColumn;
    @FXML private TextField searchField;

    @FXML private Button dashboardBtn;
    @FXML private Button utilisateursBtn;
    @FXML private Button gestionOffreBtn;
    @FXML private Button gestionRendezVousBtn;
    @FXML private Button gestionFormationBtn;
    @FXML private Button gestionReclamationBtn;
    @FXML private Button statistiquesBtn;
    @FXML private Button logoutBtn;
    @FXML private Button servicesBtn;

    @FXML private VBox navButtonsContainer;
    @FXML private VBox dashboardSubMenu;
    @FXML private VBox utilisateursSubMenu;
    @FXML private VBox gestionOffreSubMenu;
    @FXML private VBox gestionRendezVousSubMenu;
    @FXML private VBox gestionFormationSubMenu;
    @FXML private VBox gestionReclamationSubMenu;
    @FXML private VBox statistiquesSubMenu;
    @FXML private VBox servicesSubMenu;

    @FXML private Button enregistrerBtn;
    @FXML private Button annulerBtn;
    @FXML private Label formTitle;

    private final ServiceService serviceService = new ServiceService();
    private final GrammarCheckService grammarCheckService = new GrammarCheckService();
    private ObservableList<Service> serviceList;
    private Stage stage;
    private Service selectedService;

    private final BooleanProperty nomValid = new SimpleBooleanProperty(false);
    private final BooleanProperty contentValid = new SimpleBooleanProperty(false);
    private final BooleanProperty categorieValid = new SimpleBooleanProperty(false);
    private final BooleanProperty prixValid = new SimpleBooleanProperty(false);
    private final BooleanProperty imageValid = new SimpleBooleanProperty(false);

    private final Pattern alphabeticPattern = Pattern.compile("^[\\p{L}\\s]*$");
    private boolean navVisible = true;
    private boolean dashboardMenuVisible = false;
    private boolean utilisateursMenuVisible = false;
    private boolean gestionOffreMenuVisible = false;
    private boolean gestionRendezVousMenuVisible = false;
    private boolean gestionFormationMenuVisible = false;
    private boolean gestionReclamationMenuVisible = false;
    private boolean statistiquesMenuVisible = false;
    private boolean servicesMenuVisible = false;

    @FXML
    public void initialize() {
        try {
            setupUIComponents();
            chargerCategories();
            chargerServices();
            setupButtonActions();
            setupRealTimeValidation();
            setupSearchField();
            initializeSubMenus();
            navVisible = true;
            navButtonsContainer.setOpacity(1.0);
            navButtonsContainer.setDisable(false);
        } catch (Exception e) {
            showError("Erreur d'initialisation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void initializeSubMenus() {
        initializeDashboardSubMenu();
        initializeUtilisateursSubMenu();
        initializeGestionOffreSubMenu();
        initializeGestionRendezVousSubMenu();
        initializeGestionFormationSubMenu();
        initializeGestionReclamationSubMenu();
        initializeStatistiquesSubMenu();
        initializeServicesSubMenu();
    }

    private void initializeDashboardSubMenu() {
        Button adminDashboardBtn = new Button("  Admin Dashboard");
        adminDashboardBtn.setPrefHeight(53.0);
        adminDashboardBtn.setPrefWidth(460.0);
        adminDashboardBtn.getStyleClass().add("nav-btn");
        adminDashboardBtn.setOnAction(this::afficherAdminDashboard);
        dashboardSubMenu.getChildren().add(adminDashboardBtn);
    }

    private void initializeUtilisateursSubMenu() {
        Button gestionUtilisateursBtn = new Button("  Gestion Utilisateurs");
        gestionUtilisateursBtn.setPrefHeight(53.0);
        gestionUtilisateursBtn.setPrefWidth(460.0);
        gestionUtilisateursBtn.getStyleClass().add("nav-btn");
        gestionUtilisateursBtn.setOnAction(this::openGestionUtilisateurs);
        utilisateursSubMenu.getChildren().add(gestionUtilisateursBtn);
    }

    private void initializeGestionOffreSubMenu() {
        Button offresBtn = new Button("  Offres");
        offresBtn.setPrefHeight(53.0);
        offresBtn.setPrefWidth(460.0);
        offresBtn.getStyleClass().add("nav-btn");
        offresBtn.setOnAction(this::showOffres);

        Button sponsorsBtn = new Button("  Sponsors");
        sponsorsBtn.setPrefHeight(53.0);
        sponsorsBtn.setPrefWidth(460.0);
        sponsorsBtn.getStyleClass().add("nav-btn");
        sponsorsBtn.setOnAction(this::showSponsors);

        Button commandesBtn = new Button("  Commandes");
        commandesBtn.setPrefHeight(53.0);
        commandesBtn.setPrefWidth(460.0);
        commandesBtn.getStyleClass().add("nav-btn");
        commandesBtn.setOnAction(this::showCommandes);

        gestionOffreSubMenu.getChildren().addAll(offresBtn, sponsorsBtn, commandesBtn);
    }

    private void initializeGestionRendezVousSubMenu() {
        Button serviceBtn = new Button("  Service");
        serviceBtn.setPrefHeight(53.0);
        serviceBtn.setPrefWidth(460.0);
        serviceBtn.getStyleClass().add("nav-btn");
        serviceBtn.setOnAction(this::handleServicesButton);

        Button rendezVousBtn = new Button("  RendezVous");
        rendezVousBtn.setPrefHeight(53.0);
        rendezVousBtn.setPrefWidth(460.0);
        rendezVousBtn.getStyleClass().add("nav-btn");
        rendezVousBtn.setOnAction(this::showRendezVousList);

        Button statistiqueBtn = new Button("  Statistique");
        statistiqueBtn.setPrefHeight(53.0);
        statistiqueBtn.setPrefWidth(460.0);
        statistiqueBtn.getStyleClass().add("nav-btn");
        statistiqueBtn.setOnAction(this::handleStatistiques);

        gestionRendezVousSubMenu.getChildren().addAll(serviceBtn, rendezVousBtn, statistiqueBtn);
    }

    private void initializeGestionFormationSubMenu() {
        Button formationBtn = new Button("  Formation");
        formationBtn.setPrefHeight(53.0);
        formationBtn.setPrefWidth(460.0);
        formationBtn.getStyleClass().add("nav-btn");
        formationBtn.setOnAction(this::showFormation);

        Button categorieBtn = new Button("  Categorie");
        categorieBtn.setPrefHeight(53.0);
        categorieBtn.setPrefWidth(460.0);
        categorieBtn.getStyleClass().add("nav-btn");
        categorieBtn.setOnAction(this::showCategorie);

        Button inscriptionBtn = new Button("  Inscription");
        inscriptionBtn.setPrefHeight(53.0);
        inscriptionBtn.setPrefWidth(460.0);
        inscriptionBtn.getStyleClass().add("nav-btn");
        inscriptionBtn.setOnAction(this::showInscription);

        gestionFormationSubMenu.getChildren().addAll(formationBtn, categorieBtn, inscriptionBtn);
    }

    private void initializeGestionReclamationSubMenu() {
        Button reclamationBtn = new Button("  Reclamation");
        reclamationBtn.setPrefHeight(53.0);
        reclamationBtn.setPrefWidth(460.0);
        reclamationBtn.getStyleClass().add("nav-btn");
        reclamationBtn.setOnAction(this::handleReclamations);
        gestionReclamationSubMenu.getChildren().add(reclamationBtn);
    }

    private void initializeStatistiquesSubMenu() {
        Button afficherStatistiquesBtn = new Button("  Afficher Statistiques");
        afficherStatistiquesBtn.setPrefHeight(53.0);
        afficherStatistiquesBtn.setPrefWidth(460.0);
        afficherStatistiquesBtn.getStyleClass().add("nav-btn");
        afficherStatistiquesBtn.setOnAction(this::handleStatistiques);
        statistiquesSubMenu.getChildren().add(afficherStatistiquesBtn);
    }

    private void initializeServicesSubMenu() {
        Button servicesBtn = new Button("  Services");
        servicesBtn.setPrefHeight(53.0);
        servicesBtn.setPrefWidth(460.0);
        servicesBtn.getStyleClass().add("nav-btn");
        servicesBtn.setOnAction(this::handleServicesButton);
        servicesSubMenu.getChildren().add(servicesBtn);
    }

    private void setupUIComponents() {
        try {
            // Initialize spinner
            if (dureeSpinner != null) {
                dureeSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(15, 240, 60, 15));
            }

            // Initialize combo box
            if (categorieCombo != null) {
                categorieCombo.setEditable(true);
            }

            // Initialize date picker
            if (createdPicker != null) {
                createdPicker.setValue(LocalDate.now());
            }

            // Setup columns
            setupImageColumn();
            setupActionColumn();

            // Initialize error labels
            initializeErrorLabels();

            // Initialize form title and buttons
            if (formTitle != null) {
                formTitle.setText("AJOUTER UN SERVICE");
            }
            if (enregistrerBtn != null) enregistrerBtn.setVisible(true);
            if (annulerBtn != null) annulerBtn.setVisible(false);
        } catch (Exception e) {
            showError("Erreur d'initialisation des composants UI: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void initializeErrorLabels() {
        if (nomErrorLabel != null) nomErrorLabel.setStyle("-fx-text-fill: red;");
        if (contentErrorLabel != null) contentErrorLabel.setStyle("-fx-text-fill: red;");
        if (categorieErrorLabel != null) categorieErrorLabel.setStyle("-fx-text-fill: red;");
        if (prixErrorLabel != null) prixErrorLabel.setStyle("-fx-text-fill: red;");
        if (imageErrorLabel != null) imageErrorLabel.setStyle("-fx-text-fill: red;");
        clearErrorLabels();
    }

    private void setupButtonActions() {
        if (dashboardBtn != null) dashboardBtn.setOnAction(this::toggleDashboardMenu);
        if (utilisateursBtn != null) utilisateursBtn.setOnAction(this::toggleUtilisateursMenu);
        if (gestionOffreBtn != null) gestionOffreBtn.setOnAction(this::toggleGestionOffreMenu);
        if (gestionRendezVousBtn != null) gestionRendezVousBtn.setOnAction(this::toggleGestionRendezVousMenu);
        if (gestionFormationBtn != null) gestionFormationBtn.setOnAction(this::toggleGestionFormationMenu);
        if (gestionReclamationBtn != null) gestionReclamationBtn.setOnAction(this::toggleGestionReclamationMenu);
        if (statistiquesBtn != null) statistiquesBtn.setOnAction(this::toggleStatistiquesMenu);
        if (logoutBtn != null) logoutBtn.setOnAction(this::handleLogout);
        if (servicesBtn != null) servicesBtn.setOnAction(this::toggleServicesMenu);
    }

    private void setupImageColumn() {
        if (imageColumn != null) {
            imageColumn.setCellFactory(column -> new TableCell<>() {
                private final ImageView imageView = new ImageView();
                @Override
                protected void updateItem(String imagePath, boolean empty) {
                    super.updateItem(imagePath, empty);
                    if (empty || imagePath == null || imagePath.isEmpty()) {
                        setGraphic(null);
                    } else {
                        try {
                            Image image = new Image(new File(imagePath).toURI().toString(), 50, 50, true, true);
                            imageView.setImage(image);
                            setGraphic(imageView);
                        } catch (Exception e) {
                            setGraphic(new Label("Image introuvable"));
                        }
                    }
                }
            });
        }
    }

    private void setupActionColumn() {
        if (actionColumn != null) {
            actionColumn.setCellFactory(column -> new TableCell<>() {
                private final Button modifyButton = new Button("Modifier");
                private final Button deleteButton = new Button("Supprimer");

                {
                    modifyButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
                    deleteButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
                    modifyButton.setOnAction(event -> handleModify(getTableView().getItems().get(getIndex())));
                    deleteButton.setOnAction(event -> handleDelete(getTableView().getItems().get(getIndex())));
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        HBox buttons = new HBox(10, modifyButton, deleteButton);
                        setGraphic(buttons);
                    }
                }
            });
        }
    }

    private void setupSearchField() {
        if (searchField != null) {
            searchField.textProperty().addListener((observable, oldValue, newValue) -> {
                filterServices(newValue);
            });
        }
    }

    private void filterServices(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            serviceTable.setItems(serviceList);
        } else {
            ObservableList<Service> filteredList = FXCollections.observableArrayList();
            String lowerCaseFilter = searchText.toLowerCase();

            for (Service service : serviceList) {
                if ((service.getNom() != null && service.getNom().toLowerCase().contains(lowerCaseFilter)) ||
                        (service.getContent() != null && service.getContent().toLowerCase().contains(lowerCaseFilter)) ||
                        (service.getCategorie() != null && service.getCategorie().toLowerCase().contains(lowerCaseFilter))) {
                    filteredList.add(service);
                }
            }
            serviceTable.setItems(filteredList);
        }
    }

    private void setupRealTimeValidation() {
        // Nom
        nomField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.trim().isEmpty()) {
                nomErrorLabel.setText("Le nom est obligatoire.");
                nomValid.set(false);
            } else if (newVal.trim().length() > 100) {
                nomErrorLabel.setText("Maximum 100 caractères.");
                nomValid.set(false);
            } else if (!alphabeticPattern.matcher(newVal.trim()).matches()) {
                nomErrorLabel.setText("Caractères alphabétiques uniquement.");
                nomValid.set(false);
            } else {
                nomErrorLabel.setText("");
                nomValid.set(true);
            }
        });

        // Content
        contentArea.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.trim().isEmpty()) {
                contentErrorLabel.setText("Le contenu est obligatoire.");
                contentValid.set(false);
            } else if (newVal.trim().length() > 500) {
                contentErrorLabel.setText("Maximum 500 caractères.");
                contentValid.set(false);
            } else {
                contentErrorLabel.setText("");
                contentValid.set(true);
            }
        });

        // Catégorie
        categorieCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.trim().isEmpty()) {
                categorieErrorLabel.setText("La catégorie est obligatoire.");
                categorieValid.set(false);
            } else {
                categorieErrorLabel.setText("");
                categorieValid.set(true);
            }
        });

        // Prix
        prixField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.trim().isEmpty()) {
                prixErrorLabel.setText("Le prix est obligatoire.");
                prixValid.set(false);
                return;
            }

            try {
                int val = Integer.parseInt(newVal.trim());
                if (val > 0) {
                    prixErrorLabel.setText("");
                    prixValid.set(true);
                } else {
                    prixErrorLabel.setText("Le prix doit être positif.");
                    prixValid.set(false);
                }
            } catch (NumberFormatException e) {
                prixErrorLabel.setText("Valeur numérique requise.");
                prixValid.set(false);
            }
        });

        // Image - make optional
        imageField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.trim().isEmpty()) {
                // Image is optional, still valid
                imageErrorLabel.setText("");
                imageValid.set(true);
            } else {
                File f = new File(newVal.trim());
                if (!f.exists()) {
                    imageErrorLabel.setText("Image introuvable.");
                    imageValid.set(false);
                } else {
                    imageErrorLabel.setText("");
                    imageValid.set(true);
                }
            }
        });

        // Activer/Désactiver bouton enregistrer
        BooleanBinding allValid = nomValid.and(contentValid).and(categorieValid).and(prixValid).and(imageValid);
        if (enregistrerBtn != null) {
            enregistrerBtn.disableProperty().bind(allValid.not());
        }
    }

    private void chargerCategories() {
        try {
            List<Service> services = serviceService.readAll();
            if (services == null) {
                showError("Erreur: Aucun service récupéré de la base de données");
                return;
            }

            Set<String> categoriesUniques = new HashSet<>();
            for (Service service : services) {
                if (service.getCategorie() != null && !service.getCategorie().isEmpty()) {
                    categoriesUniques.add(service.getCategorie());
                }
            }

            if (categorieCombo != null) {
                categorieCombo.getItems().clear();
                categorieCombo.getItems().addAll(categoriesUniques);
            }
        } catch (Exception e) {
            showError("Erreur lors du chargement des catégories: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void chargerServices() {
        try {
            List<Service> services = serviceService.readAll();
            if (services == null) {
                showError("Erreur: Aucun service récupéré de la base de données");
                return;
            }

            serviceList = FXCollections.observableArrayList(services);
            if (serviceTable != null) {
                serviceTable.setItems(serviceList);
                serviceTable.refresh();
            }
        } catch (Exception e) {
            showError("Erreur lors du chargement des services: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSave(ActionEvent event) {
        try {
            if (!validateForm()) {
                showError("Veuillez corriger les erreurs dans le formulaire");
                return;
            }

            // Correction grammaticale du contenu
            String originalContent = contentArea.getText().trim();
            if (!originalContent.isEmpty()) {
                String correctedContent = checkGrammarAndCorrect(originalContent);
                contentArea.setText(correctedContent);
            }

            Service service = selectedService == null ? new Service() : selectedService;
            populateServiceData(service);

            boolean success = false;
            if (selectedService == null) {
                success = serviceService.createWithStatus(service);
                if (success) {
                    showSuccess("Service ajouté avec succès !");
                } else {
                    showError("Échec de l'ajout du service");
                    return;
                }
            } else {
                success = serviceService.updateWithStatus(service);
                if (success) {
                    showSuccess("Service modifié avec succès !");
                } else {
                    showError("Échec de la modification du service");
                    return;
                }
            }

            updateCategories(service.getCategorie());
            reinitialiserInterface();
            chargerServices();
        } catch (Exception e) {
            showError("Erreur lors de l'opération: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean validateForm() {
        boolean isValid = true;

        // Validate nom
        if (nomField.getText().trim().isEmpty()) {
            nomErrorLabel.setText("Le nom est obligatoire.");
            isValid = false;
        }

        // Validate content
        if (contentArea.getText().trim().isEmpty()) {
            contentErrorLabel.setText("Le contenu est obligatoire.");
            isValid = false;
        }

        // Validate categorie
        if (categorieCombo.getValue() == null || categorieCombo.getValue().trim().isEmpty()) {
            categorieErrorLabel.setText("La catégorie est obligatoire.");
            isValid = false;
        }

        // Validate prix
        try {
            int prix = Integer.parseInt(prixField.getText().trim());
            if (prix <= 0) {
                prixErrorLabel.setText("Le prix doit être positif.");
                isValid = false;
            }
        } catch (NumberFormatException e) {
            prixErrorLabel.setText("Valeur numérique requise.");
            isValid = false;
        }

        // Make image field optional - just validate it exists if provided
        if (!imageField.getText().trim().isEmpty()) {
            File f = new File(imageField.getText().trim());
            if (!f.exists()) {
                imageErrorLabel.setText("Image introuvable.");
                isValid = false;
            }
        }

        return isValid;
    }

    @FXML
    private void handleAnnuler(ActionEvent event) {
        reinitialiserInterface();
    }

    private void populateServiceData(Service service) {
        service.setNom(nomField.getText().trim());
        service.setContent(contentArea.getText().trim());
        service.setCreated(Date.valueOf(createdPicker.getValue()));
        service.setCategorie(categorieCombo.getValue());
        service.setDispoDomicile(dispoDomicileCheck.isSelected());
        service.setDuree(dureeSpinner.getValue());

        try {
            service.setPrix(Integer.parseInt(prixField.getText().trim()));
        } catch (NumberFormatException e) {
            service.setPrix(0);
        }

        service.setImage(imageField.getText().trim());
        service.setUpdated(new Date(System.currentTimeMillis()));
    }

    private String checkGrammarAndCorrect(String text) {
        try {
            String jsonResponse = grammarCheckService.checkGrammar(text);
            if (jsonResponse == null || jsonResponse.isEmpty()) {
                return text;
            }

            Gson gson = new Gson();
            GrammarCheckResponse response = gson.fromJson(jsonResponse, GrammarCheckResponse.class);

            if (response != null && response.getErrors() != null) {
                String corrected = response.getErrors().getCorrection();
                String errorMsg = response.getErrors().getError();

                if (errorMsg != null && !errorMsg.isEmpty()) {
                    showGrammarSuggestions(errorMsg);
                }
                if (corrected != null && !corrected.isEmpty()) {
                    return corrected;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return text;
    }

    private void showGrammarSuggestions(String suggestions) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Suggestions de correction");
        alert.setHeaderText("Correction grammaticale détectée");
        alert.setContentText(suggestions);
        alert.showAndWait();
    }

    private void updateCategories(String newCategory) {
        if (newCategory != null && !newCategory.isEmpty() && !categorieCombo.getItems().contains(newCategory)) {
            categorieCombo.getItems().add(newCategory);
        }
    }

    private void handleModify(Service service) {
        selectedService = service;
        nomField.setText(service.getNom());
        contentArea.setText(service.getContent());
        createdPicker.setValue(service.getCreated().toLocalDate());
        categorieCombo.setValue(service.getCategorie());
        dispoDomicileCheck.setSelected(service.isDispoDomicile());
        dureeSpinner.getValueFactory().setValue(service.getDuree());
        prixField.setText(String.valueOf(service.getPrix()));
        imageField.setText(service.getImage());

        if (formTitle != null) formTitle.setText("MODIFIER LE SERVICE");
        if (enregistrerBtn != null) enregistrerBtn.setVisible(true);
        if (annulerBtn != null) annulerBtn.setVisible(true);
    }

    private void handleDelete(Service service) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation de suppression");
        confirm.setHeaderText("Supprimer le service");
        confirm.setContentText("Êtes-vous sûr de vouloir supprimer le service " + service.getNom() + " ?");
        if (confirm.showAndWait().get() == ButtonType.OK) {
            try {
                boolean success = serviceService.deleteWithStatus(service);
                if (success) {
                    showSuccess("Service supprimé avec succès !");
                    chargerServices();
                } else {
                    showError("Échec de la suppression du service");
                }
            } catch (Exception e) {
                showError("Erreur lors de la suppression: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleChooseImage(ActionEvent event) {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Choisir une image");
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg")
            );

            Stage currentStage = (Stage) ((Button) event.getSource()).getScene().getWindow();
            File selectedFile = fileChooser.showOpenDialog(currentStage);

            if (selectedFile != null) {
                imageField.setText(selectedFile.getAbsolutePath());
                File f = new File(imageField.getText().trim());
                if (f.exists()) {
                    imageErrorLabel.setText("");
                    imageValid.set(true);
                } else {
                    imageErrorLabel.setText("Image introuvable.");
                    imageValid.set(false);
                }
            }
        } catch (Exception e) {
            showError("Erreur lors de la sélection d'image: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void reinitialiserInterface() {
        nomField.clear();
        contentArea.clear();
        createdPicker.setValue(LocalDate.now());
        categorieCombo.setValue(null);
        dispoDomicileCheck.setSelected(false);
        dureeSpinner.getValueFactory().setValue(60);
        prixField.clear();
        imageField.clear();
        selectedService = null;
        if (formTitle != null) formTitle.setText("AJOUTER UN SERVICE");
        if (enregistrerBtn != null) enregistrerBtn.setVisible(true);
        if (annulerBtn != null) annulerBtn.setVisible(false);
        clearErrorLabels();
    }

    private void clearErrorLabels() {
        if (nomErrorLabel != null) nomErrorLabel.setText("");
        if (contentErrorLabel != null) contentErrorLabel.setText("");
        if (categorieErrorLabel != null) categorieErrorLabel.setText("");
        if (prixErrorLabel != null) prixErrorLabel.setText("");
        if (imageErrorLabel != null) imageErrorLabel.setText("");
        if (errorLabel != null) errorLabel.setText("");
    }

    private void showError(String message) {
        if (errorLabel != null) {
            errorLabel.setStyle("-fx-text-fill: red;");
            errorLabel.setText(message);

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        }
    }

    private void showSuccess(String message) {
        if (errorLabel != null) {
            errorLabel.setStyle("-fx-text-fill: green;");
            errorLabel.setText(message);
        }
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.stage = primaryStage;
    }

    @FXML
    private void toggleNavigation() {
        navVisible = !navVisible;
        if (navButtonsContainer != null) {
            FadeTransition fade = new FadeTransition(Duration.millis(300), navButtonsContainer);
            fade.setFromValue(navVisible ? 0 : 1);
            fade.setToValue(navVisible ? 1 : 0);
            navButtonsContainer.setDisable(!navVisible);
            fade.play();
        }
    }

    @FXML
    private void toggleDashboardMenu(ActionEvent event) {
        dashboardMenuVisible = !dashboardMenuVisible;
        dashboardSubMenu.setVisible(dashboardMenuVisible);
        dashboardSubMenu.setManaged(dashboardMenuVisible);
        closeOtherMenus("dashboard");
        FadeTransition fade = new FadeTransition(Duration.millis(300), dashboardSubMenu);
        fade.setFromValue(dashboardMenuVisible ? 0 : 1);
        fade.setToValue(dashboardMenuVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    private void afficherAdminDashboard(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main_dashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) dashboardBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("main Dashboard");
            stage.show();
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture de main dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void toggleUtilisateursMenu(ActionEvent event) {
        utilisateursMenuVisible = !utilisateursMenuVisible;
        utilisateursSubMenu.setVisible(utilisateursMenuVisible);
        utilisateursSubMenu.setManaged(utilisateursMenuVisible);
        closeOtherMenus("utilisateurs");
        FadeTransition fade = new FadeTransition(Duration.millis(300), utilisateursSubMenu);
        fade.setFromValue(utilisateursMenuVisible ? 0 : 1);
        fade.setToValue(utilisateursMenuVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    private void openGestionUtilisateurs(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gestion_utilisateurs.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) utilisateursBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Utilisateurs");
            stage.show();
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture de la gestion des utilisateurs: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void toggleGestionOffreMenu(ActionEvent event) {
        gestionOffreMenuVisible = !gestionOffreMenuVisible;
        gestionOffreSubMenu.setVisible(gestionOffreMenuVisible);
        gestionOffreSubMenu.setManaged(gestionOffreMenuVisible);
        closeOtherMenus("gestionOffre");
        FadeTransition fade = new FadeTransition(Duration.millis(300), gestionOffreSubMenu);
        fade.setFromValue(gestionOffreMenuVisible ? 0 : 1);
        fade.setToValue(gestionOffreMenuVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    private void showOffres(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/offre_ajout.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionOffreBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Offres");
            stage.show();
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des offres: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void showSponsors(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ajouter_sponsor.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionOffreBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Sponsors");
            stage.show();
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des sponsors: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void showCommandes(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ListeCommande.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionOffreBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Commandes");
            stage.show();
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des commandes: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void toggleGestionRendezVousMenu(ActionEvent event) {
        gestionRendezVousMenuVisible = !gestionRendezVousMenuVisible;
        gestionRendezVousSubMenu.setVisible(gestionRendezVousMenuVisible);
        gestionRendezVousSubMenu.setManaged(gestionRendezVousMenuVisible);
        closeOtherMenus("gestionRendezVous");
        FadeTransition fade = new FadeTransition(Duration.millis(300), gestionRendezVousSubMenu);
        fade.setFromValue(gestionRendezVousMenuVisible ? 0 : 1);
        fade.setToValue(gestionRendezVousMenuVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    private void showRendezVousList(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/RendezVousList.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionRendezVousBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Liste des Rendez-Vous");
            stage.show();
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture de la liste des rendez-vous: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void toggleGestionFormationMenu(ActionEvent event) {
        gestionFormationMenuVisible = !gestionFormationMenuVisible;
        gestionFormationSubMenu.setVisible(gestionFormationMenuVisible);
        gestionFormationSubMenu.setManaged(gestionFormationMenuVisible);
        closeOtherMenus("gestionFormation");
        FadeTransition fade = new FadeTransition(Duration.millis(300), gestionFormationSubMenu);
        fade.setFromValue(gestionFormationMenuVisible ? 0 : 1);
        fade.setToValue(gestionFormationMenuVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    private void showFormation(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/FormationManagement.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionFormationBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Formations");
            stage.show();
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des formations: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void showCategorie(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/categorieManagement.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionFormationBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Catégories");
            stage.show();
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des catégories: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void showInscription(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gui/listFormationInscritBack.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionFormationBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Inscriptions");
            stage.show();
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des inscriptions: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void toggleGestionReclamationMenu(ActionEvent event) {
        gestionReclamationMenuVisible = !gestionReclamationMenuVisible;
        gestionReclamationSubMenu.setVisible(gestionReclamationMenuVisible);
        gestionReclamationSubMenu.setManaged(gestionReclamationMenuVisible);
        closeOtherMenus("gestionReclamation");
        FadeTransition fade = new FadeTransition(Duration.millis(300), gestionReclamationSubMenu);
        fade.setFromValue(gestionReclamationMenuVisible ? 0 : 1);
        fade.setToValue(gestionReclamationMenuVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    private void handleReclamations(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Reclamation/IndexReclamation.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) gestionReclamationBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Réclamations");
            stage.show();
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des réclamations: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void toggleStatistiquesMenu(ActionEvent event) {
        statistiquesMenuVisible = !statistiquesMenuVisible;
        statistiquesSubMenu.setVisible(statistiquesMenuVisible);
        statistiquesSubMenu.setManaged(statistiquesMenuVisible);
        closeOtherMenus("statistiques");
        FadeTransition fade = new FadeTransition(Duration.millis(300), statistiquesSubMenu);
        fade.setFromValue(statistiquesMenuVisible ? 0 : 1);
        fade.setToValue(statistiquesMenuVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    private void handleStatistiques(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/statistiques.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) statistiquesBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Statistiques");
            stage.show();
        } catch (IOException e) {
            showError("Erreur lors de l'ouverture des statistiques: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void toggleServicesMenu(ActionEvent event) {
        servicesMenuVisible = !servicesMenuVisible;
        servicesSubMenu.setVisible(servicesMenuVisible);
        servicesSubMenu.setManaged(servicesMenuVisible);
        closeOtherMenus("services");
        FadeTransition fade = new FadeTransition(Duration.millis(300), servicesSubMenu);
        fade.setFromValue(servicesMenuVisible ? 0 : 1);
        fade.setToValue(servicesMenuVisible ? 1 : 0);
        fade.play();
    }

    @FXML
    private void handleServicesButton(ActionEvent event) {
        System.out.println("Vue des services déjà active.");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) logoutBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Login");
            stage.show();
        } catch (IOException e) {
            showError("Erreur lors de la déconnexion: " + e.getMessage());
            e.printStackTrace();
        }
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
        if (!currentMenu.equals("services")) {
            servicesMenuVisible = false;
            servicesSubMenu.setVisible(false);
            servicesSubMenu.setManaged(false);
        }
    }
}