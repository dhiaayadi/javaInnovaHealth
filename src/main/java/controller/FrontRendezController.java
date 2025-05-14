package controller;

import entities.Service;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;

import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import services.ServiceService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FrontRendezController {

    @FXML
    private Pagination pag;

    @FXML
    private Label noServicesLabel;

    private List<Service> services;
    private static final int ITEMS_PER_PAGE = 3;

    @FXML
    private void initialize() {
        System.out.println("Initializing FrontRendezController...");
        try {
            ServiceService serviceService = new ServiceService();
            
            // Test database connection via a try-catch to see if we can actually get services
            try {
                services = serviceService.readAll();
                System.out.println("Database connection successful");
                
                // Debug output services
                System.out.println("Number of services loaded: " + services.size());
                if (services.isEmpty()) {
                    System.out.println("⚠️ No services found in the database!");
                    // Set a default service to test the UI
                    Service testService = new Service();
                    testService.setId(999);
                    testService.setNom("Service Test");
                    testService.setContent("Contenu de test");
                    testService.setPrix(100);
                    services = new ArrayList<>();
                    services.add(testService);
                    System.out.println("Created test service to verify UI is working");
                } else {
                    for (Service service : services) {
                        System.out.println("Service found: ID=" + service.getId() + ", Name=" + service.getNom() + ", Price=" + service.getPrix());
                    }
                }
            } catch (Exception e) {
                System.err.println("❌ Database error: " + e.getMessage());
                e.printStackTrace();
                services = new ArrayList<>(); // Initialize empty list to avoid NPE
                
                // Create a test service to see if UI works
                Service testService = new Service();
                testService.setId(999);
                testService.setNom("Service Test (DB Error)");
                testService.setContent("Le service est affiché mais la base de données est inaccessible");
                testService.setPrix(100);
                services.add(testService);
            }

            if (noServicesLabel != null) {
                noServicesLabel.setVisible(services.isEmpty());
            }

            int pageCount = (int) Math.ceil((double) services.size() / ITEMS_PER_PAGE);
            pag.setPageCount(Math.max(pageCount, 1));
            pag.setPageFactory(this::createPage);
        } catch (Exception e) {
            System.err.println("❌ Critical controller initialization error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private StackPane createPage(int pageIndex) {
        System.out.println("Creating page " + pageIndex);
        StackPane rootPane = new StackPane();
        HBox hBox = new HBox(20); // 20px spacing
        hBox.setStyle("-fx-alignment: center;");

        if (services == null || services.isEmpty()) {
            Label noDataLabel = new Label("Aucun service trouvé dans la base de données");
            noDataLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #e74c3c; -fx-padding: 20; -fx-font-weight: bold;");
            
            // Add a button to retry loading
            Button retryButton = new Button("Actualiser");
            retryButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 10 20; -fx-cursor: hand;");
            retryButton.setOnAction(e -> {
                System.out.println("Retrying data load...");
                initialize();
            });
            
            VBox errorBox = new VBox(20, noDataLabel, retryButton);
            errorBox.setAlignment(javafx.geometry.Pos.CENTER);
            rootPane.getChildren().add(errorBox);
            return rootPane;
        }

        int start = pageIndex * ITEMS_PER_PAGE;
        int end = Math.min(start + ITEMS_PER_PAGE, services.size());

        System.out.println("Displaying services from index " + start + " to " + end);

        try {
            for (int i = start; i < end; i++) {
                try {
                    Service service = services.get(i);
                    System.out.println("Loading card for service: " + service.getNom());
                    
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/card.fxml"));
                    Parent card = loader.load();
                    CardController controller = loader.getController();
                    controller.setData(service);
                    hBox.getChildren().add(card);
                } catch (IOException e) {
                    System.err.println("Error loading card: " + e.getMessage());
                    e.printStackTrace();
                    // Continue with other cards even if one fails
                }
            }
            
            if (hBox.getChildren().isEmpty()) {
                Label errorLabel = new Label("Erreur de chargement des cartes de service");
                errorLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #e74c3c;");
                rootPane.getChildren().add(errorLabel);
            } else {
                rootPane.getChildren().add(hBox);
            }
        } catch (Exception e) {
            System.err.println("Critical error in page creation: " + e.getMessage());
            e.printStackTrace();
            Label errorLabel = new Label("Erreur critique: " + e.getMessage());
            errorLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #e74c3c;");
            rootPane.getChildren().add(errorLabel);
        }
        
        return rootPane;
    }

    // Navigation boutons (à connecter si besoin)
    @FXML private void goHome() {
        navigateTo("/HomeFront.fxml");
    }

    @FXML private void handleRendezVous() {
        navigateTo("/FormRendezVous.fxml");
    }
    @FXML private void handleformation() {
        navigateTo("/gui/listFormationFront.fxml");
    }
    @FXML private void handlereclamation() {
        navigateTo("/Reclamation/IndexReclamation.fxml");
    }
    
    @FXML private void navigateToFrontRendezVousList() {
        navigateTo("/FrontRendezVousList.fxml");
    }
    
    @FXML private void navigateToFrontRendezVousCombined() {
        navigateTo("/FrontRendezVousCombined.fxml");
    }

    @FXML private void handleOffres() {
        System.out.println("➡️ Redirection vers Offres");
    }


    private void navigateTo(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) pag.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
