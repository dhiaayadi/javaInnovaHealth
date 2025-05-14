package controller;

import entities.Service;
import entities.Rating;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import services.RatingService;
import services.ServiceService;
import component.StarRating;

import java.io.File;

public class CardController {

    @FXML
    private ImageView serviceImage;

    @FXML
    private Label serviceName;

    @FXML
    private Label servicePrice;

    @FXML
    private Button detailsButton;

    @FXML
    private Button bookButton;

    @FXML
    private HBox ratingBox;

    private final RatingService ratingService = new RatingService();
    private final ServiceService serviceService = new ServiceService();
    private Service currentService;

    public void setData(Service service) {
        System.out.println("Setting data for service: " + service.getNom());
        this.currentService = service;

        // Affichage du nom
        serviceName.setText(service.getNom() != null ? service.getNom() : "Nom non défini");

        // Prix
        int prix = service.getPrix() > 0 ? service.getPrix() : 100;
        servicePrice.setText(prix + " TND");

        // Chargement image
        String imagePath = service.getImage();
        System.out.println("Service image path: " + imagePath);
        if (imagePath == null || imagePath.isEmpty()) {
            loadDefaultImage();
        } else {
            try {
                File imageFile = new File(imagePath);
                if (imageFile.exists()) {
                    System.out.println("🖼️ Loading image from: " + imageFile.getAbsolutePath());
                    Image image = new Image(imageFile.toURI().toString());
                    serviceImage.setImage(image);
                } else {
                    System.out.println("⚠️ Image file doesn't exist: " + imagePath);
                    loadDefaultImage();
                }
            } catch (Exception e) {
                System.err.println("❌ Error loading image: " + e.getMessage());
                loadDefaultImage();
            }
        }

        // Étoiles
        float avgRating = service.getRating();
        StarRating starRating = new StarRating(avgRating, true);
        starRating.setOnRatingSelected(note -> {
            try {
                // Try to add the rating
                Rating rating = new Rating(service.getId(), note);
                ratingService.addRating(rating);
                
                // Update the average rating
                float newAvg;
                try {
                    newAvg = ratingService.calculateAverageRating(service.getId());
                } catch (Exception e) {
                    // If calculation fails, use the selected rating
                    System.err.println("⚠️ Error calculating average, using current rating: " + e.getMessage());
                    newAvg = note;
                }
                
                // Update the service object
                service.setRating(newAvg);
                
                // Try to update the database
                try {
                    serviceService.updateRating(service.getId(), newAvg);
                } catch (Exception e) {
                    System.err.println("⚠️ Failed to update rating in database: " + e.getMessage());
                    // Continue anyway - the visual will still update
                }
                
                // Update the star display
                starRating.setRating(newAvg);
                System.out.println("✅ Star rating updated to: " + newAvg);
            } catch (Exception e) {
                System.err.println("❌ Rating system error: " + e.getMessage());
                // At least update the UI
                starRating.setRating(note);
            }
        });

        ratingBox.getChildren().clear();
        ratingBox.getChildren().add(starRating);
    }

    @FXML
    private void onDetailsClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/serviceDetails.fxml"));
            Parent root = loader.load();
            ServiceDetailsController controller = loader.getController();
            controller.setService(currentService);

            Stage stage = new Stage();
            stage.setTitle("Détails du Service");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onReserveClicked() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/FormRendezVous.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Réserver un Rendez-vous");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadDefaultImage() {
        try {
            System.out.println("⚠️ Trying to load default image from resources");
            Image defaultImg = new Image(getClass().getResource("/default.png").toExternalForm());
            serviceImage.setImage(defaultImg);
            System.out.println("✅ Default image loaded successfully from resources");
        } catch (Exception e) {
            System.err.println("❌ Default image not found in resources: " + e.getMessage());
            // Try alternative default images
            try {
                System.out.println("Trying to load alternative image from resources");
                Image altImg = new Image(getClass().getResource("/logo.png").toExternalForm());
                serviceImage.setImage(altImg);
                System.out.println("✅ Alternative image loaded successfully");
            } catch (Exception e2) {
                System.err.println("❌ All default images failed: " + e2.getMessage());
                // Last resort: create a placeholder
                serviceImage.setImage(null);
                serviceImage.setFitHeight(150);
                serviceImage.setFitWidth(150);
                serviceImage.setStyle("-fx-background-color: #f0f0f0; -fx-border-color: #cccccc; -fx-border-width: 1px;");
            }
        }
    }
}
