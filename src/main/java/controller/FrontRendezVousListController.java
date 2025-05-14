package controller;

import entities.RendezVous;
import entities.Service;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import services.RendezVousService;
import services.ServiceService;

import java.io.IOException;
import java.util.List;

public class FrontRendezVousListController {

    @FXML private TableView<RendezVous> tableView;
    @FXML private TableColumn<RendezVous, String> nomCol;
    @FXML private TableColumn<RendezVous, String> titreCol;
    @FXML private TableColumn<RendezVous, String> lieuCol;
    @FXML private TableColumn<RendezVous, String> adresseCol;
    @FXML private TableColumn<RendezVous, String> telCol;
    @FXML private TableColumn<RendezVous, Void> editColumn;
    @FXML private TableColumn<RendezVous, Void> deleteColumn;

    private final RendezVousService rendezVousService = new RendezVousService();
    private final ServiceService serviceService = new ServiceService();

    @FXML
    public void initialize() {
        nomCol.setCellValueFactory(new PropertyValueFactory<>("nomClient"));
        titreCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        lieuCol.setCellValueFactory(new PropertyValueFactory<>("lieu"));
        adresseCol.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        telCol.setCellValueFactory(new PropertyValueFactory<>("telephone"));

        addButtonToTable();
        loadRendezVous();
    }

    @FXML
    private void goHome() {
        navigateTo("/homepage.fxml");
    }

    @FXML
    private void goToFormRendezVous() {
        navigateTo("/FormRendezVous.fxml");
    }

    @FXML
    private void handleOffresButtonAction() {
        navigateTo("/ListOffres.fxml");
    }

    @FXML
    private void handleServices() {
        navigateTo("/FrontRendez.fxml");
    }

    @FXML
    private void navigateToFrontRendezVousCombined() {
        navigateTo("/FrontRendezVousCombined.fxml");
    }

    private void navigateTo(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) tableView.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Erreur de navigation: " + e.getMessage());
            alert.showAndWait();
            e.printStackTrace();
        }
    }

    private void loadRendezVous() {
        try {
            List<RendezVous> list = rendezVousService.readAll();
            // Pre-load services for each rendez-vous
            for (RendezVous rv : list) {
                try {
                    Service service = serviceService.readById(rv.getServicesId());
                    rv.setService(service);
                } catch (Exception e) {
                    System.err.println("Warning: Could not load service for rendez-vous ID " + rv.getId());
                }
            }
            ObservableList<RendezVous> observableList = FXCollections.observableArrayList(list);
            tableView.setItems(observableList);
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur lors du chargement des rendez-vous: " + e.getMessage());
        }
    }
    
    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(type == Alert.AlertType.INFORMATION ? "Succès" : "Erreur");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void addButtonToTable() {
        // ✅ Bouton Modifier
        editColumn.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Modifier");

            {
                editBtn.setOnAction(event -> {
                    try {
                        RendezVous rv = getTableView().getItems().get(getIndex());
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/FrontModifierRendezVous.fxml"));
                        Parent root = loader.load();

                        FrontModifierRendezVousController controller = loader.getController();
                        
                        // Ensure service is loaded
                        if (rv.getService() == null) {
                            try {
                                Service service = serviceService.readById(rv.getServicesId());
                                rv.setService(service);
                            } catch (Exception e) {
                                System.err.println("Warning: Could not load service for rendez-vous ID " + rv.getId());
                            }
                        }

                        controller.setRendezVous(rv);

                        Stage stage = new Stage();
                        stage.setScene(new Scene(root));
                        stage.setTitle("Modifier Rendez-vous");
                        stage.setResizable(false);
                        stage.initOwner(getTableView().getScene().getWindow());
                        stage.setOnHidden(e -> loadRendezVous());
                        stage.showAndWait(); // Use showAndWait instead of show
                    } catch (IOException e) {
                        showAlert(Alert.AlertType.ERROR, "Erreur lors de l'ouverture du formulaire de modification: " + e.getMessage());
                        e.printStackTrace();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(editBtn);
                }
            }
        });

        // ✅ Bouton Supprimer
        deleteColumn.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("Supprimer");

            {
                deleteBtn.setOnAction(event -> {
                    RendezVous rv = getTableView().getItems().get(getIndex());
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Voulez-vous vraiment supprimer ce rendez-vous ?", ButtonType.YES, ButtonType.NO);
                    alert.showAndWait();
                    if (alert.getResult() == ButtonType.YES) {
                        rendezVousService.delete(rv);
                        loadRendezVous();  // Recharger après suppression
                    }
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
}
