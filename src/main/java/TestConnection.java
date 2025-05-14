import utils.MyDB;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestConnection {
    public static void main(String[] args) {
        try {
            // Get the connection
            Connection conn = MyDB.getInstance().getConx();
            System.out.println("Connection successful: " + (conn != null && !conn.isClosed()));
            
            // Try to check if database has the reclamation table
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SHOW TABLES LIKE 'reclamation'")) {
                
                if (rs.next()) {
                    System.out.println("Reclamation table exists");
                    
                    // Check if there are any records
                    try (ResultSet countRs = stmt.executeQuery("SELECT COUNT(*) FROM reclamation")) {
                        if (countRs.next()) {
                            System.out.println("Reclamation record count: " + countRs.getInt(1));
                        }
                    }
                } else {
                    System.out.println("Reclamation table does not exist, creating it...");
                    
                    // Create the reclamation table
                    stmt.execute("CREATE TABLE IF NOT EXISTS reclamation (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "date_soumission DATE NOT NULL, " +
                        "date_resolution DATE, " +
                        "commentaire TEXT NOT NULL, " +
                        "type VARCHAR(100) NOT NULL, " +
                        "name VARCHAR(255) NOT NULL, " +
                        "image VARCHAR(255))");
                    
                    System.out.println("Reclamation table created successfully");
                }
                
                // Check for reponse table
                try (ResultSet reponseRs = stmt.executeQuery("SHOW TABLES LIKE 'reponse'")) {
                    if (reponseRs.next()) {
                        System.out.println("Reponse table exists");
                    } else {
                        System.out.println("Reponse table does not exist, creating it...");
                        
                        // Create the reponse table
                        stmt.execute("CREATE TABLE IF NOT EXISTS reponse (" +
                            "id INT AUTO_INCREMENT PRIMARY KEY, " +
                            "reclamations_id INT NOT NULL, " +
                            "date DATE NOT NULL, " +
                            "contenu_reponse TEXT NOT NULL, " +
                            "FOREIGN KEY (reclamations_id) REFERENCES reclamation(id) ON DELETE CASCADE)");
                        
                        System.out.println("Reponse table created successfully");
                    }
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error testing connection: " + e.getMessage());
            e.printStackTrace();
        }
    }
} 