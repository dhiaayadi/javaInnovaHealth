package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Label;

import java.io.IOException;

/**
 * Controller for the admin menu template.
 * This controller handles loading content into the content area.
 */
public class AdminMenuTemplateController {

    @FXML
    private StackPane contentArea;
    
    @FXML
    private AdminMenuController adminMenuController;

    @FXML
    public void initialize() {
        // Initial content can be loaded here if needed
    }
    
    /**
     * Loads the specified FXML into the content area
     * @param fxmlPath The path to the FXML file to load
     */
    public void loadContent(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent content = loader.load();
            
            // Clear existing content and add the new one
            contentArea.getChildren().clear();
            contentArea.getChildren().add(content);
            
        } catch (IOException e) {
            System.err.println("Error loading content: " + e.getMessage());
            e.printStackTrace();
            
            // Display error message in the content area
            contentArea.getChildren().clear();
            Label errorLabel = new Label("Error loading content: " + e.getMessage());
            errorLabel.getStyleClass().add("error-message");
            contentArea.getChildren().add(errorLabel);
        }
    }
    
    /**
     * Gets the admin menu controller
     * @return The AdminMenuController instance
     */
    public AdminMenuController getAdminMenuController() {
        return adminMenuController;
    }
} 