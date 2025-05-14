package tn.esprit.services;

import tn.esprit.entities.RapportMedicale;
 import tn.esprit.utils.MyDataBase;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RapportMedicaleService {
    private Connection connection = MyDataBase.getInstance().getCnx();

    public List<RapportMedicale> getByDossierId(int dossierId) {
        List<RapportMedicale> rapports = new ArrayList<>();
        String query = "SELECT * FROM rapport_medicale WHERE dossier_medicale_id = ? ORDER BY created DESC";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, dossierId);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    rapports.add(mapResultSetToRapport(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch medical reports", e);
        }

        return rapports;
    }

    // Ajouter un rapport médical
    public void add(RapportMedicale rapport) {
        String query = "INSERT INTO rapport_medicale (dossier_medicale_id, prescription, created, " +
                "diagnostic, notes_medcin, fichier_joint) " +
                "VALUES (?, ?, ?, ?, ?, ?)";


        try (PreparedStatement pst = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pst.setInt(1, rapport.getDossierMedicaleId());
            pst.setString(2, rapport.getPrescription());
            pst.setTimestamp(3, Timestamp.valueOf(rapport.getCreated() != null ? rapport.getCreated() : LocalDateTime.now()));
            pst.setString(4, rapport.getDiagnostic());
            pst.setString(5, rapport.getNotesMedcin());
            pst.setString(6, rapport.getFichierJoint());

            pst.executeUpdate();

            // Récupérer l'ID généré
            try (ResultSet generatedKeys = pst.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    rapport.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout du rapport médical: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    // Mettre à jour un rapport médical
    public void update(RapportMedicale rapport) {
        String query = "UPDATE rapport_medicale SET dossier_medicale_id = ?, prescription = ?, " +
                "created = ?, diagnostic = ?, notes_medcin = ?, fichier_joint = ? " +
                "WHERE id = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, rapport.getDossierMedicaleId());
            pst.setString(2, rapport.getPrescription());
            pst.setTimestamp(3, Timestamp.valueOf(rapport.getCreated()));
            pst.setString(4, rapport.getDiagnostic());
            pst.setString(5, rapport.getNotesMedcin());
            pst.setString(6, rapport.getFichierJoint());
            pst.setInt(7, rapport.getId());

            int affectedRows = pst.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("La mise à jour du rapport médical a échoué, aucun enregistrement modifié.");
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour du rapport médical: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    // Supprimer un rapport médical
    public void delete(int id) {
        String query = "DELETE FROM rapport_medicale WHERE id = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);

            int affectedRows = pst.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("La suppression du rapport médical a échoué, aucun enregistrement supprimé.");
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression du rapport médical: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    // Récupérer tous les rapports médicaux
    public List<RapportMedicale> getAll() {
        List<RapportMedicale> rapports = new ArrayList<>();
        String query = "SELECT * FROM rapport_medicale";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                RapportMedicale rapport = mapResultSetToRapport(rs);
                rapports.add(rapport);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des rapports médicaux: " + e.getMessage());
            throw new RuntimeException(e);
        }

        return rapports;
    }

    // Récupérer un rapport médical par son ID
    public RapportMedicale getById(int id) {
        String query = "SELECT * FROM rapport_medicale WHERE id = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRapport(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération du rapport médical: " + e.getMessage());
            throw new RuntimeException(e);
        }

        return null;
    }

    // Récupérer les rapports d'un dossier médical spécifique
    public List<RapportMedicale> getByDossierMedicaleId(int dossierId) {
        List<RapportMedicale> rapports = new ArrayList<>();
        String query = "SELECT * FROM rapport_medicale WHERE dossier_medicale_id = ? ORDER BY created DESC";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, dossierId);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    RapportMedicale rapport = mapResultSetToRapport(rs);
                    rapports.add(rapport);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des rapports par dossier: " + e.getMessage());
            throw new RuntimeException(e);
        }

        return rapports;
    }

    // Méthode utilitaire pour mapper un ResultSet vers un RapportMedicale
    private RapportMedicale mapResultSetToRapport(ResultSet rs) throws SQLException {
        RapportMedicale rapport = new RapportMedicale();
        rapport.setId(rs.getInt("id"));
        rapport.setDossierMedicaleId(rs.getInt("dossier_medicale_id"));
        rapport.setPrescription(rs.getString("prescription"));

        Timestamp timestamp = rs.getTimestamp("created");
        rapport.setCreated(timestamp != null ? timestamp.toLocalDateTime() : null);

        rapport.setDiagnostic(rs.getString("diagnostic"));
        rapport.setNotesMedcin(rs.getString("notes_medcin"));
        rapport.setFichierJoint(rs.getString("fichier_joint"));
        return rapport;
    }
}