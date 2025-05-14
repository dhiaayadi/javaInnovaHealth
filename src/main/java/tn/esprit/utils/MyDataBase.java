package tn.esprit.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MyDataBase {
    private static final String URL = "jdbc:mysql://localhost:3306/offre?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PWD = "";
    
    private Connection cnx;
    private static MyDataBase instance;
    
    private MyDataBase() {
        try {
            // Load the JDBC driver before making the connection
            Class.forName("com.mysql.cj.jdbc.Driver");
            cnx = DriverManager.getConnection(URL, USER, PWD);
            System.out.println("Connected to database successfully");
        } catch (SQLException ex) {
            System.err.println("Error connecting to database: " + ex.getMessage());
            ex.printStackTrace();
        } catch (ClassNotFoundException ex) {
            System.err.println("MySQL JDBC Driver not found: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    public static MyDataBase getInstance() {
        if (instance == null) {
            instance = new MyDataBase();
        }
        return instance;
    }
    
    public Connection getCnx() {
        try {
            // Check connection validity and reconnect if needed
            if (cnx == null || cnx.isClosed()) {
                System.out.println("Reconnecting to database...");
                instance = new MyDataBase();
                return instance.cnx;
            }
        } catch (SQLException ex) {
            System.err.println("Error checking connection: " + ex.getMessage());
            instance = new MyDataBase();
            return instance.cnx;
        }
        return cnx;
    }
} 