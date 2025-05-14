package service;

import entite.Offre;
import util.DataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OffreService implements IService<Offre> {

    private Connection cnx;
    private PreparedStatement pst;
    private ResultSet rs;

    public OffreService() {
        cnx = DataSource.getInstance().getConnection();
    }

    @Override
    public boolean create(Offre offre) {
        String query = "INSERT INTO offre (titre, description, date_debut, date_fin, remise, image, prix, sponsor_id, active) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            pst = cnx.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            pst.setString(1, offre.getTitre());
            pst.setString(2, offre.getDescription());
            pst.setString(3, offre.getDateDebut());
            pst.setString(4, offre.getDateFin());
            pst.setInt(5, offre.getRemise());
            pst.setString(6, offre.getImage());
            pst.setInt(7, offre.getPrix());
            pst.setInt(8, offre.getSponsorId());
            pst.setBoolean(9, offre.isActive());

            int affectedRows = pst.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Échec de la création de l'offre, aucune ligne affectée.");
            }

            try (ResultSet generatedKeys = pst.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    offre.setId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Échec de la création de l'offre, aucun ID obtenu.");
                }
            }
            return true;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la création de l'offre: " + e.getMessage(), e);
        } finally {
            closeResources();
        }
    }

    @Override
    public boolean update(Offre offre) {
        String query = "UPDATE offre SET titre=?, description=?, date_debut=?, date_fin=?, remise=?, " +
                "image=?, prix=?, sponsor_id=?, active=? WHERE id=?";
        try {
            pst = cnx.prepareStatement(query);
            pst.setString(1, offre.getTitre());
            pst.setString(2, offre.getDescription());
            pst.setString(3, offre.getDateDebut());
            pst.setString(4, offre.getDateFin());
            pst.setInt(5, offre.getRemise());
            pst.setString(6, offre.getImage());
            pst.setInt(7, offre.getPrix());
            pst.setInt(8, offre.getSponsorId());
            pst.setBoolean(9, offre.isActive());
            pst.setInt(10, offre.getId());

            int affectedRows = pst.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Aucune offre trouvée avec l'ID: " + offre.getId());
            }
            return true;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour de l'offre: " + e.getMessage(), e);
        } finally {
            closeResources();
        }
    }

    @Override
    public List<Offre> readAll() {
        List<Offre> offres = new ArrayList<>();
        String query = "SELECT * FROM offre";

        try {
            pst = cnx.prepareStatement(query);
            rs = pst.executeQuery();

            while (rs.next()) {
                Offre offre = mapResultSetToOffre(rs);
                offres.add(offre);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la lecture des offres: " + e.getMessage(), e);
        } finally {
            closeResources();
        }
        return offres;
    }

    @Override
    public Offre readById(int id) {
        String query = "SELECT * FROM offre WHERE id=?";
        try {
            pst = cnx.prepareStatement(query);
            pst.setInt(1, id);
            rs = pst.executeQuery();

            if (rs.next()) {
                return mapResultSetToOffre(rs);
            } else {
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la lecture de l'offre: " + e.getMessage(), e);
        } finally {
            closeResources();
        }
    }

    @Override
    public boolean delete(Offre offre) {
        String query = "DELETE FROM offre WHERE id=?";
        try {
            pst = cnx.prepareStatement(query);
            pst.setInt(1, offre.getId());

            int affectedRows = pst.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            if (e.getSQLState().equals("23000")) { // Violation de contrainte d'intégrité
                return false; // Retourne false pour indiquer que la suppression a échoué
            }
            throw new RuntimeException("Erreur lors de la suppression de l'offre: " + e.getMessage(), e);
        } finally {
            closeResources();
        }
    }

    // Nouvelle méthode pour vérifier si l'offre est référencée
    public boolean isOffreReferenced(int offreId) {
        String query = "SELECT COUNT(*) FROM commande WHERE offre_id = ?";
        try {
            pst = cnx.prepareStatement(query);
            pst.setInt(1, offreId);
            rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0; // Retourne true si des dépendances existent
            }
            return false;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la vérification des dépendances : " + e.getMessage());
            return true; // En cas d'erreur, on assume qu'il y a des dépendances pour éviter une suppression risquée
        } finally {
            closeResources();
        }
    }

    // Nouvelle méthode pour désactiver une offre
    public boolean deactivate(Offre offre) {
        String query = "UPDATE offre SET active = ? WHERE id = ?";
        try {
            pst = cnx.prepareStatement(query);
            pst.setBoolean(1, false);
            pst.setInt(2, offre.getId());

            int affectedRows = pst.executeUpdate();
            if (affectedRows > 0) {
                offre.setActive(false); // Mettre à jour l'objet localement
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la désactivation de l'offre: " + e.getMessage(), e);
        } finally {
            closeResources();
        }
    }

    public List<Offre> readAllWithSponsor() {
        List<Offre> offres = new ArrayList<>();
        String query = "SELECT o.*, s.nom as sponsor_nom FROM offre o LEFT JOIN sponsor s ON o.sponsor_id = s.id";

        try {
            pst = cnx.prepareStatement(query);
            rs = pst.executeQuery();

            while (rs.next()) {
                Offre offre = mapResultSetToOffre(rs);
                offre.setSponsorNom(rs.getString("sponsor_nom"));
                offres.add(offre);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la lecture des offres avec sponsors: " + e.getMessage(), e);
        } finally {
            closeResources();
        }
        return offres;
    }

    public List<Offre> getActiveOffers() {
        List<Offre> offres = new ArrayList<>();
        String query = "SELECT * FROM offre WHERE active = true";

        try {
            pst = cnx.prepareStatement(query);
            rs = pst.executeQuery();

            while (rs.next()) {
                Offre offre = mapResultSetToOffre(rs);
                offres.add(offre);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la lecture des offres actives: " + e.getMessage(), e);
        } finally {
            closeResources();
        }
        return offres;
    }

    private Offre mapResultSetToOffre(ResultSet rs) throws SQLException {
        return new Offre(
                rs.getInt("id"),
                rs.getString("titre"),
                rs.getString("description"),
                rs.getString("date_debut"),
                rs.getString("date_fin"),
                rs.getInt("remise"),
                rs.getString("image"),
                rs.getInt("prix"),
                rs.getInt("sponsor_id"),
                rs.getBoolean("active")
        );
    }

    private void closeResources() {
        try {
            if (rs != null) {
                rs.close();
            }
            if (pst != null) {
                pst.close();
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la fermeture des ressources: " + e.getMessage());
        }
    }
}