package controller;

import entite.commande;
import entite.Offre;
import javafx.animation.FadeTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import service.commandeService;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class ListeCommandeController implements Initializable {

    // Navigation panes
    @FXML private ScrollPane offresPane;
    @FXML private StackPane commandesPane;

    // Navigation buttons and submenu
    @FXML private VBox navButtonsContainer;
    @FXML private Button gestionOffreBtn; // Nouveau bouton
    @FXML private VBox gestionOffreSubMenu; // Conteneur pour le sous-menu
    private Button dashboardBtn; // Bouton déplacé dans le sous-menu

    private Button offresBtn;
    private Button sponsorsBtn;
    private Button commandesBtn;
    private Button statistiquesBtn;

    // TableView and columns
    @FXML private TableView<commande> commandesTable;
    @FXML private TableColumn<commande, Integer> colId;
    @FXML private TableColumn<commande, String> colNom;
    @FXML private TableColumn<commande, String> colPrenom;
    @FXML private TableColumn<commande, String> colEmail;
    @FXML private TableColumn<commande, Double> colMontant;
    @FXML private TableColumn<commande, String> colDate;
    @FXML private TableColumn<commande, String> colAdresse;
    @FXML private TableColumn<commande, String> colOffres;
    @FXML private TableColumn<commande, Void> colActions;

    private boolean navVisible = true;
    private boolean gestionOffreMenuVisible = false; // État du sous-menu
    private Stage primaryStage;
    private commandeService cmdService = new commandeService();
    private ObservableList<commande> commandesList = FXCollections.observableArrayList();

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupNavigation();
        setupCommandesTable();
        loadCommandesData();
        initializeGestionOffreSubMenu(); // Initialiser le sous-menu
        toggleNavigation();
    }

    private void setupNavigation() {
        // Les actions des boutons sont maintenant configurées dans initializeGestionOffreSubMenu
    }

    // Nouvelle méthode pour initialiser le sous-menu
    private void initializeGestionOffreSubMenu() {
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
        offresBtn.setOnAction(this::showOffres);

        sponsorsBtn = new Button("  Sponsors");
        sponsorsBtn.setPrefHeight(53.0);
        sponsorsBtn.setPrefWidth(460.0);
        sponsorsBtn.getStyleClass().add("nav-btn");
        sponsorsBtn.setOnAction(this::showSponsors);

        commandesBtn = new Button("  Commandes");
        commandesBtn.setPrefHeight(53.0);
        commandesBtn.setPrefWidth(460.0);
        commandesBtn.getStyleClass().add("nav-btn");
        commandesBtn.setOnAction(this::showCommandes);

        statistiquesBtn = new Button("  Statistiques");
        statistiquesBtn.setPrefHeight(53.0);
        statistiquesBtn.setPrefWidth(460.0);
        statistiquesBtn.getStyleClass().add("nav-btn");
        statistiquesBtn.setOnAction(this::afficherStatistiques);

        // Ajouter les boutons au sous-menu
        gestionOffreSubMenu.getChildren().addAll(dashboardBtn, offresBtn, sponsorsBtn, commandesBtn, statistiquesBtn);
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

    private void setupCommandesTable() {
        // Configure les colonnes
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("adresseMail"));
        colMontant.setCellValueFactory(new PropertyValueFactory<>("montantTotal"));
        colDate.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getCreatedAt().toString()));
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresseComplete"));

        // Nouvelle colonne pour les offres
        colOffres.setCellValueFactory(cellData -> {
            commande cmd = cellData.getValue();
            String offres = cmd.getOffres().stream()
                    .map(Offre::getTitre)
                    .collect(Collectors.joining(", "));
            return new SimpleStringProperty(offres.isEmpty() ? "Aucune" : offres);
        });

        // Configure la colonne d'actions avec uniquement le bouton Supprimer
        colActions.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("Supprimer");

            {
                deleteBtn.getStyleClass().add("delete-btn");
                deleteBtn.setOnAction(event -> {
                    commande cmd = getTableView().getItems().get(getIndex());
                    deleteCommande(cmd);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteBtn);
                }
            }
        });
    }

    private void loadCommandesData() {
        commandesList.clear();
        commandesList.addAll(cmdService.getAllCommandes());
        commandesTable.setItems(commandesList);
    }

    private void deleteCommande(commande cmd) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText("Supprimer la commande #" + cmd.getId());
        alert.setContentText("Êtes-vous sûr de vouloir supprimer cette commande ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean success = cmdService.deleteCommande(cmd.getId());
                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "Succès", "Commande supprimée avec succès");
                    loadCommandesData();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Échec de la suppression de la commande");
                }
            }
        });
    }

    @FXML
    public void showSponsors(ActionEvent event) {
        loadFXMLView(event, "/ajouter_sponsor.fxml", "sponsor", controller -> {
            if (controller instanceof AjouterSponsorController) {
                ((AjouterSponsorController) controller).setStage(primaryStage);
            }
        });
    }

    @FXML
    public void showOffres(ActionEvent event) {
        loadFXMLView(event, "/offre_ajout.fxml", "offres", controller -> {
            if (controller instanceof OffreController) {
                ((OffreController) controller).setPrimaryStage(primaryStage);
            }
        });
    }

    @FXML
    public void afficherStatistiques(ActionEvent event) {
        loadFXMLView(event, "/statistique.fxml", "statistiques", controller -> {
            if (controller instanceof StatistiqueController) {
                ((StatistiqueController) controller).setPrimaryStage(primaryStage);
            }
        });
    }

    private void loadFXMLView(ActionEvent event, String fxmlPath, String viewName, java.util.function.Consumer<Object> controllerSetup) {
        try {
            if (primaryStage == null && event.getSource() instanceof Node) {
                primaryStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Object controller = loader.getController();

            if (controller != null) {
                controllerSetup.accept(controller);
            }

            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root, 1315, 810);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            primaryStage.setTitle("Innova Health - " + viewName);
            primaryStage.show();
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors du chargement de la vue " + viewName);
            e.printStackTrace();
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
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de revenir à la page des offres: " + e.getMessage());
        }
    }


    private void showCommandes(ActionEvent event) {
        if (offresPane != null && commandesPane != null) {
            offresPane.setVisible(false);
            commandesPane.setVisible(true);
        }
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

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}