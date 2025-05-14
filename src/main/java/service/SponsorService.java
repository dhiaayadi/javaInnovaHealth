package service;

import entite.Sponsor;
import util.DataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SponsorService implements IService<Sponsor> {

    private Connection cnx;
    private PreparedStatement pst;
    private ResultSet rs;

    public SponsorService() {
        cnx = DataSource.getInstance().getConnection();
    }

    @Override
    public boolean create(Sponsor sponsor) {
        String query = "INSERT INTO sponsor (nom, logo, siteweb, contact) VALUES (?, ?, ?, ?)";
        try {
            pst = cnx.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            pst.setString(1, sponsor.getNom());
            pst.setString(2, sponsor.getLogo());
            pst.setString(3, sponsor.getSiteweb());
            pst.setString(4, sponsor.getContact());

            int affectedRows = pst.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pst.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        sponsor.setId(generatedKeys.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la création du sponsor", e);
        } finally {
            closeResources();
        }
        return false;
    }

    @Override
    public List<Sponsor> readAll() {
        List<Sponsor> sponsors = new ArrayList<>();
        String query = "SELECT * FROM sponsor";
        try {
            pst = cnx.prepareStatement(query);
            rs = pst.executeQuery();

            while (rs.next()) {
                Sponsor s = new Sponsor(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("logo"),
                        rs.getString("siteweb"),
                        rs.getString("contact")
                );
                sponsors.add(s);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la lecture des sponsors", e);
        } finally {
            closeResources();
        }
        return sponsors;
    }

    @Override
    public Sponsor readById(int id) {
        String query = "SELECT * FROM sponsor WHERE id = ?";
        try {
            pst = cnx.prepareStatement(query);
            pst.setInt(1, id);
            rs = pst.executeQuery();

            if (rs.next()) {
                return new Sponsor(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("logo"),
                        rs.getString("siteweb"),
                        rs.getString("contact")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la lecture du sponsor", e);
        } finally {
            closeResources();
        }
        return null;
    }

    public boolean exists(int id) {
        String query = "SELECT COUNT(*) FROM sponsor WHERE id = ?";
        try {
            pst = cnx.prepareStatement(query);
            pst.setInt(1, id);
            rs = pst.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la vérification du sponsor", e);
        } finally {
            closeResources();
        }
        return false;
    }

    @Override
    public boolean update(Sponsor sponsor) {
        String query = "UPDATE sponsor SET nom=?, logo=?, siteweb=?, contact=? WHERE id=?";
        try {
            pst = cnx.prepareStatement(query);
            pst.setString(1, sponsor.getNom());
            pst.setString(2, sponsor.getLogo());
            pst.setString(3, sponsor.getSiteweb());
            pst.setString(4, sponsor.getContact());
            pst.setInt(5, sponsor.getId());

            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour du sponsor", e);
        } finally {
            closeResources();
        }
        return false;
    }

    @Override
    public boolean delete(Sponsor sponsor) {
        if (sponsor == null || sponsor.getId() <= 0) {
            return false;
        }

        String query = "DELETE FROM sponsor WHERE id=?";
        try {
            pst = cnx.prepareStatement(query);
            pst.setInt(1, sponsor.getId());

            int rowsAffected = pst.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            // Gestion plus fine des erreurs SQL
            if (e.getSQLState().equals("23000")) { // Code d'erreur pour violation de contrainte
                throw new RuntimeException("Impossible de supprimer le sponsor car il est référencé dans d'autres données", e);
            }
            throw new RuntimeException("Erreur lors de la suppression du sponsor: " + e.getMessage(), e);
        } finally {
            closeResources();
        }
    }

    private void closeResources() {
        try {
            if (rs != null) rs.close();
            if (pst != null) pst.close();
        } catch (SQLException e) {
            System.err.println("Erreur lors de la fermeture des ressources: " + e.getMessage());
        }
    }
}