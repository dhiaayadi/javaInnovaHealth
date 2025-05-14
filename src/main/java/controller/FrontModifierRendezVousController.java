package controller;

import entities.RendezVous;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import services.RendezVousService;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class FrontModifierRendezVousController {

    @FXML private TextField nomClientField, titleField, lieuField, adresseField, telephoneField;
    @FXML private DatePicker startDatePicker, endDatePicker;
    @FXML private TextField startHourField, endHourField;
    @FXML private Button btnModifier;

    private RendezVous rendezVous;
    private final RendezVousService rendezVousService = new RendezVousService();

    public void setRendezVous(RendezVous rv) {
        this.rendezVous = rv;

        // Initialiser les champs
        nomClientField.setText(rv.getNomClient());
        titleField.setText(rv.getTitle());
        lieuField.setText(rv.getLieu());
        adresseField.setText(rv.getAdresse());
        telephoneField.setText(rv.getTelephone());

        LocalDateTime start = rv.getStart().toLocalDateTime();
        LocalDateTime end = rv.getEnd().toLocalDateTime();

        startDatePicker.setValue(start.toLocalDate());
        startHourField.setText(start.toLocalTime().toString());

        endDatePicker.setValue(end.toLocalDate());
        endHourField.setText(end.toLocalTime().toString());
    }

    @FXML
    private void handleUpdate() {
        try {
            rendezVous.setNomClient(nomClientField.getText());
            rendezVous.setTitle(titleField.getText());
            rendezVous.setLieu(lieuField.getText());
            rendezVous.setAdresse(adresseField.getText());
            rendezVous.setTelephone(telephoneField.getText());

            LocalDateTime start = LocalDateTime.of(startDatePicker.getValue(), LocalTime.parse(startHourField.getText()));
            LocalDateTime end = LocalDateTime.of(endDatePicker.getValue(), LocalTime.parse(endHourField.getText()));

            if (end.isBefore(start)) {
                showAlert("❌ La date de fin doit être après la date de début.");
                return;
            }

            rendezVous.setStart(Timestamp.valueOf(start));
            rendezVous.setEnd(Timestamp.valueOf(end));

            rendezVousService.update(rendezVous);
            showAlert("✅ Rendez-vous modifié avec succès !");

            // Fermer la fenêtre
            ((Stage) btnModifier.getScene().getWindow()).close();

        } catch (Exception e) {
            showAlert("Erreur lors de la modification : " + e.getMessage());
        }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}