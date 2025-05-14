package controller;

import entities.User;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

/**
 * Controller for the admin menu component.
 * This controller handles navigation between different admin sections of the application.
 */
public class AdminMenuController {

    @FXML
    private VBox navButtonsContainer;
    
    @FXML
    private Button dashboardBtn;
    
    @FXML
    private Button homeBtn;
    
    @FXML
    private Button servicesBtn;
    
    @FXML
    private Button rendezVousBtn;
    
    @FXML
    private Button btnStatistiques;
    
    private boolean isNavExpanded = true;

    @FXML
    public void initialize() {
        // Set up any initialization logic
        highlightCurrentButton();
    }
    
    /**
     * Highlights the current active button based on the current scene
     */
    private void highlightCurrentButton() {
        // Get the current FXML file name
        String currentScene = getCurrentSceneName();
        
        // Reset all buttons
        dashboardBtn.getStyleClass().remove("active-nav-btn");
        homeBtn.getStyleClass().remove("active-nav-btn");
        servicesBtn.getStyleClass().remove("active-nav-btn");
        rendezVousBtn.getStyleClass().remove("active-nav-btn");
        btnStatistiques.getStyleClass().remove("active-nav-btn");
        
        // Highlight the appropriate button
        if (currentScene.contains("dashboard")) {
            dashboardBtn.getStyleClass().add("active-nav-btn");
        } else if (currentScene.contains("home")) {
            homeBtn.getStyleClass().add("active-nav-btn");
        } else if (currentScene.contains("Service")) {
            servicesBtn.getStyleClass().add("active-nav-btn");
        } else if (currentScene.contains("RendezVous")) {
            rendezVousBtn.getStyleClass().add("active-nav-btn");
        } else if (currentScene.contains("statistiques")) {
            btnStatistiques.getStyleClass().add("active-nav-btn");
        }
    }
    
    /**
     * Gets the current scene name
     */
    private String getCurrentSceneName() {
        if (dashboardBtn.getScene() != null && dashboardBtn.getScene().getWindow() != null) {
            Scene currentScene = dashboardBtn.getScene();
            if (currentScene.getUserData() != null) {
                return currentScene.getUserData().toString();
            }
        }
        return "";
    }

    /**
     * Toggles the navigation menu expansion
     */
    @FXML
    public void toggleNavigation() {
        if (isNavExpanded) {
            collapseNav();
        } else {
            expandNav();
        }
        isNavExpanded = !isNavExpanded;
    }
    
    private void collapseNav() {
        TranslateTransition slideOut = new TranslateTransition(Duration.seconds(0.3), navButtonsContainer);
        slideOut.setToX(-200);
        slideOut.play();
    }
    
    private void expandNav() {
        TranslateTransition slideIn = new TranslateTransition(Duration.seconds(0.3), navButtonsContainer);
        slideIn.setToX(0);
        slideIn.play();
    }

    /**
     * Navigation handler for Services button
     */
    @FXML
    public void handleServicesButton(ActionEvent event) {
        loadPage("/Service.fxml");
    }

    /**
     * Navigation handler for RendezVous button
     */
    @FXML
    public void handleRendezVousButton(ActionEvent event) {
        loadPage("/RendezVousList.fxml");
    }

    /**
     * Navigation handler for Statistics button
     */
    @FXML
    public void handleStatistiques(ActionEvent event) {
        loadPage("/statistiques.fxml");
    }
    
    /**
     * Navigation handler for Dashboard button
     */
    @FXML
    public void handleDashboard(ActionEvent event) {
        loadPage("/gui/hello-view.fxml");
    }
    
    /**
     * Navigation handler for Home button
     */
    @FXML
    public void handleHome(ActionEvent event) {
        loadPage("/home.fxml");
    }
    
    /**
     * Handler for logout
     */
    @FXML
    public void handleLogout(ActionEvent event) {
        try {
            // Load login screen
            Parent loginRoot = FXMLLoader.load(getClass().getResource("/gui/homepage.fxml"));
            Scene loginScene = new Scene(loginRoot);
            
            // Get current stage
            Stage stage = (Stage) dashboardBtn.getScene().getWindow();
            
            // Set new scene
            stage.setScene(loginScene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Error loading login screen: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Helper method to load a page
     */
    private void loadPage(String fxmlPath) {
        try {
            // Load the FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            
            // Set user data to identify current scene
            Scene scene = new Scene(root);
            scene.setUserData(fxmlPath);
            
            // Get the stage and set the scene
            Stage stage = (Stage) dashboardBtn.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            System.err.println("Error loading page: " + e.getMessage());
            e.printStackTrace();
        }
    }


}