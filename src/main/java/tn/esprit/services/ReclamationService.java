package tn.esprit.services;

import tn.esprit.entities.Reclamation;
import tn.esprit.utils.MyDataBase;

import java.io.IOException;
import java.nio.file.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReclamationService {

    private Connection connection = MyDataBase.getInstance().getCnx();

    // Ajouter une réclamation avec gestion d'image
// Ajouter une réclamation avec gestion d'image
    public void create(Reclamation reclamation) {
        String query = "INSERT INTO reclamation(date_soumission, date_resolution, commentaire, type, name, image) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try {
            // Gestion de l'image
            String imagePath = null;
            if (reclamation.getImage() != null && !reclamation.getImage().isEmpty()) {
                // Chemin complet du fichier source (depuis le répertoire temporaire)
                Path sourcePath = Paths.get("src/main/resources/images/", reclamation.getImage());

                // Vérifier que le fichier source existe
                if (Files.exists(sourcePath)) {
                    // Chemin de destination (même répertoire dans ce cas)
                    Path destination = Paths.get("src/main/resources/images/", reclamation.getImage());

                    // Si le fichier existe déjà, on le remplace
                    Files.copy(sourcePath, destination, StandardCopyOption.REPLACE_EXISTING);
                    imagePath = reclamation.getImage();
                } else {
                    System.err.println("Le fichier image source n'existe pas: " + sourcePath);
                }
            }

            try (PreparedStatement pst = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
                pst.setDate(1, Date.valueOf(reclamation.getDateSoumission()));
                pst.setDate(2, reclamation.getDateResolution() != null ? Date.valueOf(reclamation.getDateResolution()) : null);
                pst.setString(3, reclamation.getCommentaire());
                pst.setString(4, reclamation.getType());
                pst.setString(5, reclamation.getName());
                pst.setString(6, imagePath);

                pst.executeUpdate();

                try (ResultSet generatedKeys = pst.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        reclamation.setId(generatedKeys.getInt(1));
                    }
                }
            }
        } catch (IOException | SQLException e) {
            System.err.println("Erreur lors de la création de la réclamation: " + e.getMessage());
            throw new RuntimeException("Erreur lors de la création de la réclamation", e);
        }
    }
    // Mettre à jour une réclamation
    public void update(Reclamation reclamation) {
        String query = "UPDATE reclamation SET date_soumission = ?, date_resolution = ?, " +
                "commentaire = ?, type = ?, name = ?, image = ? WHERE id = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setDate(1, Date.valueOf(reclamation.getDateSoumission()));
            pst.setDate(2, reclamation.getDateResolution() != null ?
                    Date.valueOf(reclamation.getDateResolution()) : null);
            pst.setString(3, reclamation.getCommentaire());
            pst.setString(4, reclamation.getType());
            pst.setString(5, reclamation.getName());
            pst.setString(6, reclamation.getImage());
            pst.setInt(7, reclamation.getId());

            int affectedRows = pst.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("La mise à jour de la réclamation a échoué.");
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour de la réclamation: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    // Supprimer une réclamation
    public void delete(int id) {
        String query = "DELETE FROM reclamation WHERE id = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);
            pst.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression de la réclamation: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    // Récupérer toutes les réclamations
    public List<Reclamation> getAll() {
        List<Reclamation> reclamations = new ArrayList<>();
        String query = "SELECT * FROM reclamation";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                Reclamation reclamation = mapResultSetToReclamation(rs);
                reclamations.add(reclamation);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des réclamations: " + e.getMessage());
            throw new RuntimeException(e);
        }

        return reclamations;
    }

    // Récupérer une réclamation par son ID
    public Reclamation getById(int id) {
        String query = "SELECT * FROM reclamation WHERE id = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToReclamation(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération de la réclamation: " + e.getMessage());
            throw new RuntimeException(e);
        }

        return null;
    }

    // Méthode utilitaire pour mapper ResultSet à Reclamation
    private Reclamation mapResultSetToReclamation(ResultSet rs) throws SQLException {
        Reclamation reclamation = new Reclamation();
        reclamation.setId(rs.getInt("id"));
        reclamation.setDateSoumission(rs.getDate("date_soumission").toLocalDate());

        Date resolutionDate = rs.getDate("date_resolution");
        reclamation.setDateResolution(resolutionDate != null ? resolutionDate.toLocalDate() : null);

        reclamation.setCommentaire(rs.getString("commentaire"));
        reclamation.setType(rs.getString("type"));
        reclamation.setName(rs.getString("name"));
        reclamation.setImage(rs.getString("image"));
        return reclamation;
    }


    public List<Reclamation> searchByNameOrType(String query) {
        List<Reclamation> reclamations = new ArrayList<>();
        String searchQuery = "SELECT * FROM reclamation WHERE name LIKE ? OR type LIKE ?";

        try (PreparedStatement pst = connection.prepareStatement(searchQuery)) {
            pst.setString(1, "%" + query + "%");
            pst.setString(2, "%" + query + "%");

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Reclamation reclamation = mapResultSetToReclamation(rs);
                    reclamations.add(reclamation);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching reclamations: " + e.getMessage());
            throw new RuntimeException(e);
        }

        return reclamations;
    }
}