package services;

import entities.RendezVous;
import util.DataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RendezVousService {
    private Connection conn;

    public RendezVousService() {
        conn = DataSource.getInstance().getConnection();
    }

    public List<RendezVous> readAll() {
        List<RendezVous> list = new ArrayList<>();
        String query = "SELECT * FROM rendez_vous";

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                list.add(new RendezVous(
                        rs.getInt("id"),
                        rs.getInt("services_id"),
                        rs.getString("nom_client"),
                        rs.getString("title"),
                        rs.getString("lieu"),
                        rs.getString("adresse"),
                        rs.getTimestamp("start"),
                        rs.getTimestamp("end"),
                        rs.getString("telephone")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la lecture: " + e.getMessage());
        }
        return list;
    }

    public boolean delete(RendezVous rv) {
        String query = "DELETE FROM rendez_vous WHERE id = ?";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, rv.getId());
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur suppression: " + e.getMessage());
            return false;
        }
    }

    public boolean add(RendezVous rv) {
        String query = "INSERT INTO rendez_vous (services_id, nom_client, title, lieu, adresse, start, end, telephone) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, rv.getServicesId());
            pst.setString(2, rv.getNomClient());
            pst.setString(3, rv.getTitle());
            pst.setString(4, rv.getLieu());
            pst.setString(5, rv.getAdresse());
            pst.setTimestamp(6, rv.getStart());
            pst.setTimestamp(7, rv.getEnd());
            pst.setString(8, rv.getTelephone());
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur insertion: " + e.getMessage());
            return false;
        }
    }
    public boolean update(RendezVous rv) {
        String query = "UPDATE rendez_vous SET services_id=?, nom_client=?, title=?, lieu=?, adresse=?, start=?, end=?, telephone=? WHERE id=?";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, rv.getServicesId());
            pst.setString(2, rv.getNomClient());
            pst.setString(3, rv.getTitle());
            pst.setString(4, rv.getLieu());
            pst.setString(5, rv.getAdresse());
            pst.setTimestamp(6, rv.getStart());
            pst.setTimestamp(7, rv.getEnd());
            pst.setString(8, rv.getTelephone());
            pst.setInt(9, rv.getId());

            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur update: " + e.getMessage());
            return false;
        }
    }

    public int getLastInsertedId() {
        int id = 0;
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT MAX(id) AS max_id FROM rendez_vous");
            if (rs.next()) {
                id = rs.getInt("max_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return id;
    }

    public RendezVous getById(int id) {
        RendezVous rv = null;
        String query = "SELECT * FROM rendez_vous WHERE id = ?";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                rv = new RendezVous(
                        rs.getInt("id"),
                        rs.getInt("services_id"),
                        rs.getString("nom_client"),
                        rs.getString("title"),
                        rs.getString("lieu"),
                        rs.getString("adresse"),
                        rs.getTimestamp("start"),
                        rs.getTimestamp("end"),
                        rs.getString("telephone")
                );
            }
        } catch (SQLException e) {
            System.err.println("Erreur getById: " + e.getMessage());
        }
        return rv;
    }


}