package controller;

import entities.Formation;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.AnchorPane;
import services.ServiceFormation;
import services.ServiceInscriptionFormation;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class statistiquesController implements Initializable {
    @FXML
    private LineChart<String, Integer> lineChartFormations;

    @FXML
    private AnchorPane statPane;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        try {
            statistique();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void statistique() throws SQLException {
        ServiceFormation sf = new ServiceFormation();
        ServiceInscriptionFormation sif = new ServiceInscriptionFormation();

        List<Formation> formationList = sf.Show();

        // Créer les axes pour le graphique
        final NumberAxis yAxis = new NumberAxis();
        final CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Formation");
        yAxis.setLabel("Nombre des inscriptions");

        // Créer la série de données à afficher
        XYChart.Series series = new XYChart.Series();
        series.setName("Statistiques des formations selon les nombres d'inscriptions");
        for (Formation f : formationList) {
            series.getData().add(new XYChart.Data<>(f.getTitre(), sif.getNbInscriptionByIdFormation(f.getId())));
        }

        // Créer le graphique et ajouter la série de données
        LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Statistiques des Formations");
        lineChart.getData().add(series);

        // Afficher le graphique dans votre scène
        lineChartFormations.setCreateSymbols(false);
        lineChartFormations.getData().add(series);
    }
}
