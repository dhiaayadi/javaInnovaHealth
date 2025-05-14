package controller;
import entities.Categorie;
import entities.Formation;
import entities.Notification;
import javafx.scene.control.Alert;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import services.ServiceCategorie;
import services.ServiceFormation;
import services.NotificationService;
import utils.MyDB;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
public class addFormationController implements Initializable {
    @FXML private TextField txtPrix;
    @FXML private TextField txtTitre;
    @FXML private ComboBox<String> txtCateg;
    @FXML private DatePicker txtDateDebut;
    @FXML private DatePicker txtDateFin;
    @FXML private TextArea txtDescription;
    @FXML private TextField txtLieu;
    @FXML private ImageView imageInput;
    @FXML private Button btnAddFormation;
    @FXML private Button btnClearFormation;
    @FXML private Button btnUpload;
    private final ServiceCategorie sc = new ServiceCategorie();
    private final List<Categorie> categs = sc.Show();
    private int idCateg = -1;
    private File selectedImageFile;
    private String imageName = null;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

// Charger les catégories dans le ComboBox
        Map<String, Integer> valuesMap = new HashMap<>();
        for (Categorie c : categs) {
            txtCateg.getItems().add(c.getNom());
            valuesMap.put(c.getNom(), c.getId());
        }
// Gestion de la sélection de catégorie
        txtCateg.setOnAction(event -> idCateg = valuesMap.get(txtCateg.getValue()));
    }
    @FXML
    void ajouterImage(ActionEvent event) throws IOException {
// Choisir une image à télécharger
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choisir une image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        selectedImageFile = fileChooser.showOpenDialog(imageInput.getScene().getWindow());
        if (selectedImageFile != null) {
// Afficher l'image choisie dans le ImageView
            Image image = new Image(selectedImageFile.toURI().toString());
            imageInput.setImage(image);
// Créer un nom unique pour l'image et l'enregistrer dans le dossier "uploads"
            String uniqueID = UUID.randomUUID().toString();
            String extension = selectedImageFile.getName().substring(selectedImageFile.getName().lastIndexOf("."));
            imageName = uniqueID + extension;
            Path destination = Paths.get(System.getProperty("user.dir"), "src", "main", "java", "uploads", imageName);
            Files.copy(selectedImageFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        }
    }
    @FXML
    void AjoutFormation(ActionEvent event) {
        if (txtTitre.getText().isEmpty() || txtLieu.getText().isEmpty() || txtDescription.getText().isEmpty()
                || txtPrix.getText().isEmpty() || imageName == null || idCateg == -1) {
            showAlert(Alert.AlertType.WARNING, "Information manquante", "Vous devez remplir tous les champs.");
        } else {
            boolean success = ajouterFormation();
            if (success) {
                showAlert(Alert.AlertType.INFORMATION, "Succès", "Votre Formation a été ajoutée avec succès !");
                clearFieldFormation();
            }
        }
    }
    private boolean ajouterFormation() {
        try {
// Extraction des valeurs du formulaire
            String titre = txtTitre.getText();
            String description = txtDescription.getText();
            LocalDate localDateDebut = txtDateDebut.getValue();
            LocalDate localDateFin = txtDateFin.getValue();
            int prix = Integer.parseInt(txtPrix.getText()); // Récupération du prix
            String lieu = txtLieu.getText();
// Validation des données
            if (localDateDebut == null || localDateFin == null) {
                showAlert(Alert.AlertType.ERROR, "Erreur", "Veuillez remplir les deux dates.");
                return false;
            }
            if (localDateDebut.isBefore(LocalDate.now())) {
                showAlert(Alert.AlertType.ERROR, "Erreur", "La date de début ne peut pas être antérieure à aujourd'hui.");
                return false;
            }
            if (!localDateFin.isAfter(localDateDebut)) {
                showAlert(Alert.AlertType.ERROR, "Erreur", "La date de fin doit être postérieure à la date de début.");
                return false;
            }
// Vérification que le prix n'est pas négatif
            if (prix < 0) {
                showAlert(Alert.AlertType.ERROR, "Erreur", "Le prix ne peut pas être négatif.");
                return false;
            }
// Création de l'objet Formation
            Date dateDebut = Date.from(localDateDebut.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Date dateFin = Date.from(localDateFin.atStartOfDay(ZoneId.systemDefault()).toInstant());
            Formation formation = new Formation(idCateg, titre, description, dateDebut, dateFin, lieu, prix, imageName);

            // Ajout de la formation
            ServiceFormation sf = new ServiceFormation();
            try {
                sf.ajouter(formation);  // Method returns void, not boolean

                // Create a more detailed notification message
                String categorieName = txtCateg.getValue(); // Get selected category name
                String message = String.format("🎓 Nouvelle formation: \"%s\" \n📍 Lieu: %s\n💰 Prix: %d DT\n📅 Début: %s", 
                    titre, 
                    lieu, 
                    prix,
                    localDateDebut.toString());

                // Create and add the notification
                NotificationService notificationService = new NotificationService();
                Notification notif = new Notification(
                    message,
                    Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()),
                    false
                );

                try {
                    notificationService.ajouter(notif);
                    System.out.println("✅ Notification créée avec succès pour la formation: " + titre);
                } catch (Exception e) {
                    System.err.println("❌ Erreur lors de la création de la notification: " + e.getMessage());
                    e.printStackTrace();
                    // Don't return false here, as the formation was successfully added
                }

                return true;  // Formation was added successfully
            } catch (Exception e) {
                System.err.println("❌ Erreur lors de l'ajout de la formation: " + e.getMessage());
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Erreur", "Échec de l'ajout de la formation: " + e.getMessage());
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur de saisie", "Veuillez entrer un prix valide.");
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Une erreur est survenue lors de l'ajout.");
            return false;
        }
    }
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    // Méthode pour réinitialiser les champs du formulaire
    @FXML
    public void clearFieldFormation() {
        txtTitre.clear();
        txtDescription.clear();
        txtDateDebut.setValue(null);
        txtDateFin.setValue(null);
        txtPrix.clear();
        txtLieu.clear();
        imageInput.setImage(null);
        idCateg = -1;
        imageName = null;
    }
}