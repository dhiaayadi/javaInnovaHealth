package controller;

import entities.RendezVous;
import entities.Service;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import services.RendezVousService;
import services.ServiceService;
import services.SmsService;
import util.PdfGenerator;

import java.io.IOException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class FormRendezVousController {

    @FXML private TextField nomClientField, titleField, lieuField, adresseField, telephoneField;
    @FXML private DatePicker startDatePicker, endDatePicker;
    @FXML private TextField startHourField, endHourField;
    @FXML private ComboBox<Service> serviceComboBox;
    @FXML private Button ajouterButton;

    @FXML private Label nomError, titleError, lieuError, adresseError, telephoneError;
    @FXML private Label serviceError, startDateError, startHourError, endDateError, endHourError;

    @FXML private Button homeButton;

    private final RendezVousService rendezVousService = new RendezVousService();
    private final ServiceService serviceService = new ServiceService();

    private RendezVous selectedRendezVous = null;
    private Runnable onFormSubmittedCallback;

    @FXML
    public void initialize() {
        serviceComboBox.getItems().addAll(serviceService.readAll());

        serviceComboBox.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Service item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom());
            }
        });

        serviceComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Service item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom());
            }
        });
    }

    @FXML
    private void handleAddRendezVous() {
        resetFieldStyles();
        boolean isValid = true;

        String nom = nomClientField.getText().trim();
        String titre = titleField.getText().trim();
        String lieu = lieuField.getText().trim();
        String adresse = adresseField.getText().trim();
        String telephone = telephoneField.getText().trim();
        Service selectedService = serviceComboBox.getValue();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        LocalTime startTime = null;
        LocalTime endTime = null;

        if (nom.isEmpty()) {
            showError(nomClientField, nomError, "Le nom du client est requis.");
            isValid = false;
        } else if (!nom.matches("[a-zA-Zàâçéèêëîïôûùüÿñæœ\\s]+")) {
            showError(nomClientField, nomError, "Seules les lettres sont autorisées.");
            isValid = false;
        }

        if (titre.isEmpty()) {
            showError(titleField, titleError, "Le titre est requis.");
            isValid = false;
        }

        if (lieu.isEmpty()) {
            showError(lieuField, lieuError, "Le lieu est requis.");
            isValid = false;
        }

        if (adresse.isEmpty()) {
            showError(adresseField, adresseError, "L'adresse est requise.");
            isValid = false;
        }

        if (telephone.isEmpty()) {
            showError(telephoneField, telephoneError, "Le téléphone est requis.");
            isValid = false;
        } else if (!telephone.matches("[+]?\\d+")) {
            showError(telephoneField, telephoneError, "Uniquement des chiffres (avec ou sans +).");
            isValid = false;
        }

        if (selectedService == null) {
            serviceComboBox.setStyle("-fx-border-color: red;");
            serviceError.setText("Veuillez sélectionner un service.");
            isValid = false;
        }

        if (startDate == null) {
            showError(null, startDateError, "La date de début est requise.");
            isValid = false;
        }

        if (endDate == null) {
            showError(null, endDateError, "La date de fin est requise.");
            isValid = false;
        }

        try {
            startTime = LocalTime.parse(startHourField.getText());
        } catch (Exception e) {
            showError(startHourField, startHourError, "Heure de début invalide (HH:mm).");
            isValid = false;
        }

        try {
            endTime = LocalTime.parse(endHourField.getText());
        } catch (Exception e) {
            showError(endHourField, endHourError, "Heure de fin invalide (HH:mm).");
            isValid = false;
        }

        if (isValid && startDate != null && endDate != null && startTime != null && endTime != null) {
            LocalDateTime debut = LocalDateTime.of(startDate, startTime);
            LocalDateTime fin = LocalDateTime.of(endDate, endTime);
            if (!fin.isAfter(debut)) {
                showError(endDatePicker, endDateError, "La fin doit être après le début.");
                isValid = false;
            }
        }

        if (!isValid) return;

        Timestamp startTs = Timestamp.valueOf(LocalDateTime.of(startDate, startTime));
        Timestamp endTs = Timestamp.valueOf(LocalDateTime.of(endDate, endTime));

        if (selectedRendezVous == null) {
            RendezVous rv = new RendezVous(selectedService.getId(), nom, titre, lieu, adresse, startTs, endTs, telephone);
            rendezVousService.add(rv);

            // 🔁 Récupération ID + génération PDF
            rv.setId(rendezVousService.getLastInsertedId());
            PdfGenerator.generateRecuPdf(rv);

            // ✅ Envoi SMS
            String message = String.format(
                    "Bonjour %s,\nVotre rendez-vous pour %s est confirmé.\nDate: %s\nHeure: %s\nLieu: %s\nAdresse: %s",
                    nom, titre,
                    startDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    startTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                    lieu, adresse
            );
            //  SmsService.sendSms(telephone, message);

            showAlert("✅ Rendez-vous ajouté ! Reçu généré et SMS envoyé.");
        } else {
            selectedRendezVous.setNomClient(nom);
            selectedRendezVous.setTitle(titre);
            selectedRendezVous.setLieu(lieu);
            selectedRendezVous.setAdresse(adresse);
            selectedRendezVous.setTelephone(telephone);
            selectedRendezVous.setStart(startTs);
            selectedRendezVous.setEnd(endTs);
            selectedRendezVous.setService(selectedService);

            rendezVousService.update(selectedRendezVous);
            showAlert("✏️ Rendez-vous modifié !");
            selectedRendezVous = null;
            ajouterButton.setText("Ajouter");
        }

        clearForm();
        if (onFormSubmittedCallback != null) onFormSubmittedCallback.run();
    }

    private void showError(Control field, Label errorLabel, String message) {
        if (field != null) field.setStyle("-fx-border-color: red;");
        errorLabel.setText(message);
    }

    private void resetFieldStyles() {
        TextField[] fields = { nomClientField, titleField, lieuField, adresseField, telephoneField, startHourField, endHourField };
        for (TextField field : fields) field.setStyle(null);
        serviceComboBox.setStyle(null);
        startDatePicker.setStyle(null);
        endDatePicker.setStyle(null);

        nomError.setText(""); titleError.setText(""); lieuError.setText(""); adresseError.setText("");
        telephoneError.setText(""); serviceError.setText(""); startDateError.setText("");
        endDateError.setText(""); startHourError.setText(""); endHourError.setText("");
    }

    private void clearForm() {
        nomClientField.clear(); titleField.clear(); lieuField.clear(); adresseField.clear();
        telephoneField.clear(); startHourField.clear(); endHourField.clear();
        startDatePicker.setValue(null); endDatePicker.setValue(null);
        serviceComboBox.getSelectionModel().clearSelection();
        ajouterButton.setText("Ajouter");
        resetFieldStyles();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    public void setOnFormSubmitted(Runnable callback) {
        this.onFormSubmittedCallback = callback;
    }

    @FXML
    private void handleClearForm() {
        clearForm();
    }

    @FXML
    private void handleHomeButtonAction() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/HomeFront.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) homeButton.getScene().getWindow();
            Scene scene = new Scene(root, 1233, 760);
            stage.setScene(scene);
            stage.setTitle("Home");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page d'accueil.");
        }
    }

    @FXML
    private void handleRetour(javafx.event.ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Home.fxml"));
            Parent homePage = loader.load();

            Button retourBtn = (Button) event.getSource();
            Scene scene = retourBtn.getScene();
            scene.setRoot(homePage);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadRendezVousForEdit(RendezVous rv) {
        selectedRendezVous = rv;
        nomClientField.setText(rv.getNomClient());
        titleField.setText(rv.getTitle());
        lieuField.setText(rv.getLieu());
        adresseField.setText(rv.getAdresse());
        telephoneField.setText(rv.getTelephone());
        startDatePicker.setValue(rv.getStart().toLocalDateTime().toLocalDate());
        endDatePicker.setValue(rv.getEnd().toLocalDateTime().toLocalDate());
        startHourField.setText(rv.getStart().toLocalDateTime().toLocalTime().toString());
        endHourField.setText(rv.getEnd().toLocalDateTime().toLocalTime().toString());

        for (Service s : serviceComboBox.getItems()) {
            if (s.getId() == rv.getServicesId()) {
                serviceComboBox.setValue(s);
                break;
            }
        }

        ajouterButton.setText("Modifier");
    }
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}