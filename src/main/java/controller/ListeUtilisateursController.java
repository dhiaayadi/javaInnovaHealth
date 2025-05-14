package controller;

import controller.ModifierUtilisateurController;
import entite.Utilisateur;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
import service.UtilisateurService;
import util.DataSource;
import util.SessionManager;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ListeUtilisateursController {
    @FXML private AnchorPane rootPane;
    @FXML private TableView<Utilisateur> utilisateurTable;
    @FXML private TableColumn<Utilisateur, Integer> idColumn;
    @FXML private TableColumn<Utilisateur, String> emailColumn;
    @FXML private TableColumn<Utilisateur, String> nomColumn;
    @FXML private TableColumn<Utilisateur, String> prenomColumn;
    @FXML private TableColumn<Utilisateur, Integer> ageColumn;
    @FXML private TableColumn<Utilisateur, String> typeColumn;
    @FXML private TableColumn<Utilisateur, String> numeroTelephoneColumn;
    @FXML private TableColumn<Utilisateur, Void> actionColumn;
    @FXML private Button dashboardBtn;
    @FXML private Button utilisateursBtn;
    @FXML private TextField searchField;
    @FXML private VBox navButtonsContainer;
    private boolean navVisible = true;

    private UtilisateurService utilisateurService = new UtilisateurService();
    private ObservableList<Utilisateur> utilisateurList = FXCollections.observableArrayList();
    private FilteredList<Utilisateur> filteredUtilisateurList;
    private final DataSource dataSource = DataSource.getInstance();

    @FXML
    private void initialize() {
        toggleNavigation();
        rootPane.setPrefWidth(Screen.getPrimary().getBounds().getWidth());
        rootPane.setPrefHeight(Screen.getPrimary().getBounds().getHeight());

        // Vérifier que les champs FXML sont bien injectés
        System.out.println("searchField : " + (searchField != null ? "OK" : "NULL"));
        System.out.println("utilisateurTable : " + (utilisateurTable != null ? "OK" : "NULL"));

        // Associer les colonnes du tableau aux propriétés de l'entité Utilisateur
        idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
        emailColumn.setCellValueFactory(cellData -> cellData.getValue().emailProperty());
        nomColumn.setCellValueFactory(cellData -> cellData.getValue().nomProperty());
        prenomColumn.setCellValueFactory(cellData -> cellData.getValue().prenomProperty());
        ageColumn.setCellValueFactory(cellData -> cellData.getValue().ageProperty().asObject());
        typeColumn.setCellValueFactory(cellData -> cellData.getValue().typeProperty());
        numeroTelephoneColumn.setCellValueFactory(cellData -> cellData.getValue().numeroTelephoneProperty());
        actionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button modifierButton = new Button("Modifier");
            private final Button supprimerButton = new Button("Supprimer");
            private final Button toggleBlockButton = new Button(); // Will be either "Bloquer" or "Débloquer"
            private final HBox hbox = new HBox(modifierButton, supprimerButton, toggleBlockButton);

            {
                hbox.setSpacing(5);
                modifierButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 12px; -fx-padding: 2 8 2 8;");
                supprimerButton.setStyle("-fx-background-color: #F44336; -fx-text-fill: white; -fx-font-size: 12px; -fx-padding: 2 8 2 8;");
                toggleBlockButton.setStyle("-fx-font-size: 12px; -fx-padding: 2 8 2 8;");

                modifierButton.setOnAction(event -> {
                    Utilisateur utilisateur = getTableView().getItems().get(getIndex());
                    try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/modifier_utilisateur.fxml"));
                        Parent root = loader.load();
                        ModifierUtilisateurController controller = loader.getController();
                        controller.setUtilisateur(utilisateur);
                        Stage stage = (Stage) modifierButton.getScene().getWindow();
                        stage.setScene(new Scene(root));
                        stage.setTitle("Modifier Utilisateur");
                        stage.show();
                    } catch (IOException e) {
                        e.printStackTrace();
                        showAlert("Erreur", "Impossible d'ouvrir la page de modification.");
                    }
                });

                supprimerButton.setOnAction(event -> {
                    Utilisateur utilisateur = getTableView().getItems().get(getIndex());
                    boolean success = utilisateurService.supprimerUtilisateur(utilisateur.getId());
                    if (success) {
                        utilisateurList.remove(utilisateur);
                        showAlert("Succès", "Utilisateur supprimé avec succès !");
                    } else {
                        showAlert("Erreur", "Échec de la suppression de l'utilisateur.");
                    }
                });

                toggleBlockButton.setOnAction(event -> {
                    Utilisateur utilisateur = getTableView().getItems().get(getIndex());
                    boolean isCurrentlyBlocked = utilisateur.isBlocked();
                    if (isCurrentlyBlocked) {
                        // Débloquer l'utilisateur
                        boolean success = utilisateurService.debloquerUtilisateur(utilisateur.getId());
                        if (success) {
                            utilisateur.setBlocked(false);
                            showAlert("Succès", "Utilisateur débloqué avec succès !");
                            updateButtonState(utilisateur);
                        } else {
                            showAlert("Erreur", "Échec du déblocage de l'utilisateur.");
                        }
                    } else {
                        // Bloquer l'utilisateur
                        boolean success = utilisateurService.bloquerUtilisateur(utilisateur.getId());
                        if (success) {
                            utilisateur.setBlocked(true);
                            showAlert("Succès", "Utilisateur bloqué avec succès !");
                            updateButtonState(utilisateur);
                        } else {
                            showAlert("Erreur", "Échec du blocage de l'utilisateur.");
                        }
                    }
                    utilisateurTable.refresh();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Utilisateur utilisateur = getTableView().getItems().get(getIndex());
                    updateButtonState(utilisateur);
                    setGraphic(hbox);
                }
            }

            private void updateButtonState(Utilisateur utilisateur) {
                if (utilisateur.isBlocked()) {
                    toggleBlockButton.setText("Débloquer");
                    toggleBlockButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;"); // Blue for unblock
                } else {
                    toggleBlockButton.setText("Bloquer");
                    toggleBlockButton.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;"); // Orange for block
                }
            }
        });

        // Désactiver le tri sur la colonne "Actions"
        actionColumn.setSortable(false);

        // Charger la liste des utilisateurs
        chargerUtilisateurs();

        // Initialiser le FilteredList pour la recherche
        filteredUtilisateurList = new FilteredList<>(utilisateurList, p -> true);

        // Envelopper le FilteredList dans un SortedList pour le tri
        SortedList<Utilisateur> sortedUtilisateurList = new SortedList<>(filteredUtilisateurList);

        // Lier le comparateur du SortedList au comparateur du TableView
        sortedUtilisateurList.comparatorProperty().bind(utilisateurTable.comparatorProperty());

        // Définir les éléments du TableView avec le SortedList
        utilisateurTable.setItems(sortedUtilisateurList);

        // Ajouter un écouteur au TextField de recherche
        if (searchField != null) {
            searchField.textProperty().addListener((observable, oldValue, newValue) -> {
                System.out.println("Recherche mise à jour avec : " + newValue);
                filteredUtilisateurList.setPredicate(utilisateur -> {
                    if (newValue == null || newValue.trim().isEmpty()) {
                        return true;
                    }

                    String lowerCaseFilter = newValue.trim().toLowerCase();

                    if (utilisateur.getEmail() != null && utilisateur.getEmail().toLowerCase().contains(lowerCaseFilter)) {
                        return true;
                    }
                    if (utilisateur.getNom() != null && utilisateur.getNom().toLowerCase().contains(lowerCaseFilter)) {
                        return true;
                    }
                    if (utilisateur.getPrenom() != null && utilisateur.getPrenom().toLowerCase().contains(lowerCaseFilter)) {
                        return true;
                    }
                    if (utilisateur.getType() != null && utilisateur.getType().toLowerCase().contains(lowerCaseFilter)) {
                        return true;
                    }
                    if (utilisateur.getNumeroTelephone() != null && utilisateur.getNumeroTelephone().toLowerCase().contains(lowerCaseFilter)) {
                        return true;
                    }
                    if (String.valueOf(utilisateur.getId()).contains(lowerCaseFilter)) {
                        return true;
                    }
                    if (String.valueOf(utilisateur.getAge()).contains(lowerCaseFilter)) {
                        return true;
                    }

                    return false;
                });
                utilisateurTable.refresh();
            });
        } else {
            System.out.println("searchField est null, écouteur non ajouté.");
        }

        // Ajouter un écouteur pour détecter les changements de tri
        utilisateurTable.getSortOrder().addListener((ListChangeListener<TableColumn<Utilisateur, ?>>) change -> {
            while (change.next()) {
                if (change.wasAdded() || change.wasRemoved()) {
                    ObservableList<TableColumn<Utilisateur, ?>> newSortOrder = utilisateurTable.getSortOrder();
                    if (!newSortOrder.isEmpty()) {
                        TableColumn<Utilisateur, ?> sortColumn = newSortOrder.get(0);
                        String columnName = sortColumn.getText();
                        String sortType = sortColumn.getSortType() == TableColumn.SortType.ASCENDING ? "ascendant" : "descendant";
                        System.out.println("Tri appliqué sur la colonne : " + columnName + " (" + sortType + ")");
                    } else {
                        System.out.println("Aucun tri appliqué (sortOrder vide).");
                    }
                }
            }
        });
    }

    @FXML
    private void resetSearch() {
        if (searchField != null) {
            searchField.clear();
            filteredUtilisateurList.setPredicate(p -> true);
            utilisateurTable.refresh();
        }
    }
    @FXML
    private void toggleNavigation() {
        navVisible = !navVisible;

        FadeTransition fade = new FadeTransition(Duration.millis(300), navButtonsContainer);
        fade.setFromValue(navVisible ? 0 : 1);
        fade.setToValue(navVisible ? 1 : 0);

        navButtonsContainer.setDisable(!navVisible);
        fade.play();
    }

    @FXML
    private void returnToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main_dashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) dashboardBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Back-office Administrateur");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de retourner au tableau de bord.");
        }
    }

    @FXML
    private void returnToGestionUtilisateurs() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gestion_utilisateurs.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) utilisateursBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des Utilisateurs");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de retourner à la gestion des utilisateurs.");
        }
    }

    @FXML
    public void handleLogout() {
        SessionManager.clearSession();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) dashboardBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de retourner à la page de connexion.");
        }
    }

    private void chargerUtilisateurs() {
        utilisateurList.clear();
        String query = "SELECT * FROM utilisateur";
        try (Connection conn = dataSource.getCnx();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Utilisateur utilisateur = new Utilisateur(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getInt("age"),
                        rs.getString("type"),
                        rs.getString("numeroTelephone"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getBoolean("is_blocked")
                );
                utilisateurList.add(utilisateur);
            }
            System.out.println("Nombre d'utilisateurs chargés : " + utilisateurList.size());
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la liste des utilisateurs.");
        }
    }

    private void showAlert(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}