package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MyDB {

    String url = "jdbc:mysql://localhost:3306/offre?useSSL=false&serverTimezone=UTC";
    String username = "root";      // Default XAMPP MySQL user
    String pwd = "";           // Default XAMPP MySQL password is empty
    private Connection conx;

    public static MyDB instance;

    public static MyDB getInstance(){
        if (instance == null) {
            System.out.println("⚠️ Creating new database instance");
            instance = new MyDB();
        } else {
            System.out.println("ℹ️ Using existing database instance");
        }
        return instance;
    }
    
    private MyDB(){
        try {
            // Explicitly load the MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ MySQL JDBC Driver loaded successfully");
            
            System.out.println("🔄 Attempting to connect to database: " + url);
            conx = DriverManager.getConnection(url, username, pwd);
            System.out.println("✅ Database connection established successfully");
        } catch (SQLException ex) {
            System.err.println("❌ Database connection error: " + ex.getMessage());
            ex.printStackTrace();
        } catch (ClassNotFoundException ex) {
            System.err.println("❌ JDBC Driver not found: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public Connection getConx() {
        try {
            // Check if connection is valid and reconnect if necessary
            if (conx == null || conx.isClosed()) {
                System.out.println("⚠️ Connection is closed, reconnecting...");
                // Explicitly load the MySQL JDBC driver
                Class.forName("com.mysql.cj.jdbc.Driver");
                conx = DriverManager.getConnection(url, username, pwd);
                System.out.println("✅ Database reconnection successful");
            } else {
                System.out.println("ℹ️ Using existing valid database connection");
            }
        } catch (SQLException | ClassNotFoundException ex) {
            System.err.println("❌ Error reconnecting to database: " + ex.getMessage());
            ex.printStackTrace();
        }
        
        if (conx == null) {
            System.err.println("❌ CRITICAL: Database connection is null after reconnection attempts");
        }
        
        return conx;
    }
}
