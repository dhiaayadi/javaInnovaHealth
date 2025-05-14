package tn.esprit.controllers.reclamation;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

public class AddReponseController {

    @FXML private TextArea reponseText;
    @FXML private Button cancelBtn;
    @FXML private Button submitBtn;
    
    private int reclamationId;
    
    @FXML
    public void initialize() {
        // Set up event handlers
        cancelBtn.setOnAction(event -> closeWindow());
        submitBtn.setOnAction(event -> submitReponse());
    }
    
    public void setReclamationId(int id) {
        this.reclamationId = id;
    }
    
    private void submitReponse() {
        // Get the response text
        String response = reponseText.getText().trim();
        
        if (response.isEmpty()) {
            // Show error that response can't be empty
            System.out.println("Response cannot be empty");
            return;
        }
        
        // In a real app, you'd save the response to a database
        System.out.println("Saving response for reclamation ID " + reclamationId + ": " + response);
        
        // Close the window after saving
        closeWindow();
    }
    
    private void closeWindow() {
        Stage stage = (Stage) cancelBtn.getScene().getWindow();
        stage.close();
    }
} 