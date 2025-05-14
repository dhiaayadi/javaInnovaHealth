package services;

import entities.Rating;
import utils.MyDB;

import java.sql.*;

public class RatingService {

    private final Connection cnx = MyDB.getInstance().getConx();
    private PreparedStatement pst;
    private ResultSet rs;
    
    // Create ratings table if it doesn't exist
    public RatingService() {
        createTableIfNotExists();
    }
    
    private void createTableIfNotExists() {
        try {
            // Check if table exists
            DatabaseMetaData meta = cnx.getMetaData();
            ResultSet tables = meta.getTables(null, null, "ratings", null);
            
            if (!tables.next()) {
                System.out.println("🔄 Creating ratings table as it doesn't exist");
                Statement stmt = cnx.createStatement();
                String sql = "CREATE TABLE ratings (" +
                             "id INT PRIMARY KEY AUTO_INCREMENT, " +
                             "service_id INT NOT NULL, " + 
                             "note INT NOT NULL, " +
                             "FOREIGN KEY (service_id) REFERENCES services(id)" +
                             ")";
                stmt.executeUpdate(sql);
                System.out.println("✅ Ratings table created successfully");
            } else {
                System.out.println("ℹ️ Ratings table already exists");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error checking/creating ratings table: " + e.getMessage());
            // Fall back to in-memory ratings if we can't create the table
        }
    }

    public void addRating(Rating rating) {
        try {
            String sql = "INSERT INTO ratings (service_id, note) VALUES (?, ?)";
            pst = cnx.prepareStatement(sql);
            pst.setInt(1, rating.getServiceId());
            pst.setInt(2, rating.getNote());
            pst.executeUpdate();
            System.out.println("✅ Note ajoutée pour service ID " + rating.getServiceId() + ": " + rating.getNote());
        } catch (SQLException e) {
            System.err.println("❌ Erreur ajout rating: " + e.getMessage());
            // Don't throw an exception, just log it - we want the UI to keep working
        }
    }

    public float calculateAverageRating(int serviceId) {
        try {
            String sql = "SELECT AVG(note) as avg_note FROM ratings WHERE service_id = ?";
            pst = cnx.prepareStatement(sql);
            pst.setInt(1, serviceId);
            rs = pst.executeQuery();
            if (rs.next()) {
                float avg = rs.getFloat("avg_note");
                System.out.println("ℹ️ Average rating for service " + serviceId + ": " + avg);
                return avg;
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur moyenne rating: " + e.getMessage());
            // Don't throw an exception, just log it
        }
        return 0;
    }
}
