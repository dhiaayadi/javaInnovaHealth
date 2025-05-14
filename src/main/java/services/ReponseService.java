package services;

import tn.esprit.entities.Reponse;
import utils.MyDB;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReponseService {
    private Connection connection;

    public ReponseService() {
        connection = MyDB.getInstance().getConx();
    }

    // Ajouter une réponse
    public void add(Reponse reponse) {
        String query = "INSERT INTO reponse(reclamations_id, date, contenu_reponse) VALUES (?, ?, ?)";

        try (PreparedStatement pst = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pst.setInt(1, reponse.getReclamationId());
            pst.setDate(2, Date.valueOf(reponse.getDate() != null ? reponse.getDate() : LocalDate.now()));
            pst.setString(3, reponse.getContenuReponse());

            pst.executeUpdate();

            // Récupérer l'ID auto-généré
            try (ResultSet generatedKeys = pst.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    reponse.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout de la réponse: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    // Mettre à jour une réponse
    public void update(Reponse reponse) {
        String query = "UPDATE reponse SET reclamations_id = ?, date = ?, contenu_reponse = ? WHERE id = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, reponse.getReclamationId());
            pst.setDate(2, Date.valueOf(reponse.getDate()));
            pst.setString(3, reponse.getContenuReponse());
            pst.setInt(4, reponse.getId());

            int affectedRows = pst.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("La mise à jour de la réponse a échoué.");
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour de la réponse: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    // Supprimer une réponse
    public void delete(int id) {
        String query = "DELETE FROM reponse WHERE id = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);
            pst.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression de la réponse: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    // Récupérer toutes les réponses
    public List<Reponse> getAll() {
        List<Reponse> reponses = new ArrayList<>();
        String query = "SELECT * FROM reponse";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                Reponse reponse = mapResultSetToReponse(rs);
                reponses.add(reponse);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des réponses: " + e.getMessage());
            throw new RuntimeException(e);
        }

        return reponses;
    }

    // Récupérer une réponse par son ID
    public Reponse getById(int id) {
        String query = "SELECT * FROM reponse WHERE id = ?";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToReponse(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération de la réponse: " + e.getMessage());
            throw new RuntimeException(e);
        }

        return null;
    }

    // Récupérer les réponses d'une réclamation spécifique
    public List<Reponse> getByReclamationId(int reclamationId) {
        List<Reponse> reponses = new ArrayList<>();
        String query = "SELECT * FROM reponse WHERE reclamations_id = ? ORDER BY date DESC";

        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, reclamationId);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Reponse reponse = mapResultSetToReponse(rs);
                    reponses.add(reponse);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des réponses: " + e.getMessage());
            throw new RuntimeException(e);
        }

        return reponses;
    }

    // Méthode utilitaire pour mapper ResultSet à Reponse
    private Reponse mapResultSetToReponse(ResultSet rs) throws SQLException {
        Reponse reponse = new Reponse();
        reponse.setId(rs.getInt("id"));
        reponse.setReclamationId(rs.getInt("reclamations_id"));
        reponse.setDate(rs.getDate("date").toLocalDate());
        reponse.setContenuReponse(rs.getString("contenu_reponse"));
        return reponse;
    }
}