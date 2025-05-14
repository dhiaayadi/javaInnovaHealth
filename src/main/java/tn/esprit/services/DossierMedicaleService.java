package tn.esprit.services;

import tn.esprit.entities.DossierMedicale;
import tn.esprit.entities.RapportMedicale;
import tn.esprit.utils.MyDataBase;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

public class DossierMedicaleService {
    private Connection connection = MyDataBase.getInstance().getCnx();

    // Méthodes existantes pour les rapports médicaux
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

    private RapportMedicale mapResultSetToRapport(ResultSet rs) throws SQLException {
        RapportMedicale rapport = new RapportMedicale();
        rapport.setId(rs.getInt("id"));
        rapport.setDossierMedicaleId(rs.getInt("dossier_medicale_id"));
        rapport.setPrescription(rs.getString("prescription"));
        rapport.setCreated(rs.getTimestamp("created").toLocalDateTime());
        rapport.setDiagnostic(rs.getString("diagnostic"));
        rapport.setNotesMedcin(rs.getString("notes_medcin"));
        rapport.setFichierJoint(rs.getString("fichier_joint"));
        return rapport;
    }

    public Map<String, Long> getBloodGroupStatistics() {
        Map<String, Long> stats = new LinkedHashMap<>();

        // Initialiser tous les groupes sanguins possibles
        String[] bloodGroups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        for (String group : bloodGroups) {
            stats.put(group, 0L);
        }

        // Compter les dossiers par groupe sanguin
        String query = "SELECT groupe_sanguin, COUNT(*) FROM dossier_medicale GROUP BY groupe_sanguin";
        try (
             Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                String group = rs.getString(1);
                long count = rs.getLong(2);
                stats.put(group, count);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return stats;
    }
    // CRUD pour DossierMedicale
    public void add(DossierMedicale dossier) {
        String query = "INSERT INTO dossier_medicale (datecreation, groupe_sanguin, image, allergies, " +
                "antecedents_medecaux, traitements_actuels, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";




        try {
            // Gestion de l'image
            String imagePath = null;
            if (dossier.getImage() != null && !dossier.getImage().isEmpty()) {
                // Chemin complet du fichier source (depuis le répertoire temporaire)
                Path sourcePath = Paths.get("src/main/resources/images/", dossier.getImage());

                // Vérifier que le fichier source existe
                if (Files.exists(sourcePath)) {
                    // Chemin de destination (même répertoire dans ce cas)
                    Path destination = Paths.get("src/main/resources/images/", dossier.getImage());

                    // Si le fichier existe déjà, on le remplace
                    Files.copy(sourcePath, destination, StandardCopyOption.REPLACE_EXISTING);
                    imagePath = dossier.getImage();
                } else {
                    System.err.println("Le fichier image source n'existe pas: " + sourcePath);
                }
            }

        try (PreparedStatement pst = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pst.setDate(1, Date.valueOf(dossier.getDatecreation()));
            pst.setString(2, dossier.getGroupe_sanguin());
            pst.setString(3, dossier.getImage());
            pst.setString(4, dossier.getAllergies());
            pst.setString(5, dossier.getAntecedents_medecaux());
            pst.setString(6, dossier.getTraitements_actuels());
            pst.setString(7, dossier.getNotes());

            pst.executeUpdate();

            try (ResultSet generatedKeys = pst.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    dossier.setId(generatedKeys.getInt(1));
                }
            }
        }
        } catch (IOException | SQLException e) {
            System.err.println("Erreur lors de la création de la réclamation: " + e.getMessage());
            throw new RuntimeException("Erreur lors de la création de la réclamation", e);
        }
    }

    public void update(DossierMedicale dossier) {
        String query = "UPDATE dossier_medicale SET datecreation = ?, groupe_sanguin = ?, image = ?, " +
                "allergies = ?, antecedents_medecaux = ?, traitements_actuels = ?, notes = ? " +
                "WHERE id = ?";

        try {
            // Gestion de l'image
            String imagePath = null;
            if (dossier.getImage() != null && !dossier.getImage().isEmpty()) {
                // Chemin complet du fichier source (depuis le répertoire temporaire)
                Path sourcePath = Paths.get("src/main/resources/images/", dossier.getImage());

                // Vérifier que le fichier source existe
                if (Files.exists(sourcePath)) {
                    // Chemin de destination (même répertoire dans ce cas)
                    Path destination = Paths.get("src/main/resources/images/", dossier.getImage());

                    // Si le fichier existe déjà, on le remplace
                    Files.copy(sourcePath, destination, StandardCopyOption.REPLACE_EXISTING);
                    imagePath = dossier.getImage();
                } else {
                    System.err.println("Le fichier image source n'existe pas: " + sourcePath);
                }
            }

            try (PreparedStatement pst = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
                pst.setDate(1, Date.valueOf(dossier.getDatecreation()));
                pst.setString(2, dossier.getGroupe_sanguin());
                pst.setString(3, imagePath);
                pst.setString(4, dossier.getAllergies());
                pst.setString(5, dossier.getAntecedents_medecaux());
                pst.setString(6, dossier.getTraitements_actuels());
                pst.setString(7, dossier.getNotes());
                pst.setInt(8, dossier.getId());

                pst.executeUpdate();

                try (ResultSet generatedKeys = pst.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        dossier.setId(generatedKeys.getInt(1));
                    }
                }
            }
        } catch (IOException | SQLException e) {
            System.err.println("Erreur lors de la création de la réclamation: " + e.getMessage());
            throw new RuntimeException("Erreur lors de la création de la réclamation", e);
        }
    }

    public void delete(int id) {
        String query = "DELETE FROM dossier_medicale WHERE id = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);
            int affectedRows = pst.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("La suppression du dossier médical a échoué");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression du dossier médical", e);
        }
    }

    public List<DossierMedicale> getAll() {
        List<DossierMedicale> dossiers = new ArrayList<>();
        String query = "SELECT * FROM dossier_medicale";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            while (rs.next()) {
                dossiers.add(mapResultSetToDossier(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des dossiers médicaux", e);
        }
        return dossiers;
    }

    public DossierMedicale getById(int id) {
        String query = "SELECT * FROM dossier_medicale WHERE id = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToDossier(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération du dossier médical", e);
        }
        return null;
    }

    // Méthodes de recherche
    public List<DossierMedicale> search(String query) {
        List<DossierMedicale> result = new ArrayList<>();
        String sql = "SELECT * FROM dossier_medicale WHERE " +
                "CAST(id AS TEXT) LIKE ? OR " +
                "datecreation::TEXT LIKE ? OR " +
                "LOWER(groupe_sanguin) LIKE LOWER(?) OR " +
                "LOWER(allergies) LIKE LOWER(?) OR " +
                "LOWER(antecedents_medecaux) LIKE LOWER(?) OR " +
                "LOWER(notes) LIKE LOWER(?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            String searchParam = "%" + query + "%";
            for (int i = 1; i <= 6; i++) {
                ps.setString(i, searchParam);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapResultSetToDossier(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche", e);
        }
        return result;
    }

    public List<DossierMedicale> searchByBloodGroup(String groupeSanguin) {
        List<DossierMedicale> dossiers = new ArrayList<>();
        String query = "SELECT * FROM dossier_medicale WHERE LOWER(groupe_sanguin) LIKE LOWER(?)";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, "%" + groupeSanguin + "%");
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    dossiers.add(mapResultSetToDossier(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche par groupe sanguin", e);
        }
        return dossiers;
    }

    // Méthode utilitaire
    private DossierMedicale mapResultSetToDossier(ResultSet rs) throws SQLException {
        DossierMedicale dossier = new DossierMedicale();
        dossier.setId(rs.getInt("id"));
        dossier.setDatecreation(rs.getDate("datecreation").toLocalDate());
        dossier.setGroupe_sanguin(rs.getString("groupe_sanguin"));
        dossier.setImage(rs.getString("image"));
        dossier.setAllergies(rs.getString("allergies"));
        dossier.setAntecedents_medecaux(rs.getString("antecedents_medecaux"));
        dossier.setTraitements_actuels(rs.getString("traitements_actuels"));
        dossier.setNotes(rs.getString("notes"));
        return dossier;
    }

    // Statistiques
    public int countByBloodGroup(String bloodGroup) {
        String query = "SELECT COUNT(*) FROM dossier_medicale WHERE groupe_sanguin = ?";
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, bloodGroup);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du comptage par groupe sanguin", e);
        }
        return 0;
    }

    public List<DossierMedicale> getRecentDossiers(int limit) {
        List<DossierMedicale> dossiers = new ArrayList<>();
        String query = "SELECT * FROM dossier_medicale ORDER BY datecreation DESC LIMIT ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, limit);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    dossiers.add(mapResultSetToDossier(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des dossiers récents", e);
        }
        return dossiers;
    }
}