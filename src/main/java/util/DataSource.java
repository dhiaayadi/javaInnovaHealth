package util;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataSource {

    private final String USER = "root";
    private final String PWD = "";

    private final String URL = "jdbc:mysql://localhost:3306/offre";
    private  Connection connection;

    private static DataSource instance;

    // Private constructor to prevent instantiation
    private DataSource() {
        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("Driver MySQL chargé !");
            // Initialize connection
            connection = DriverManager.getConnection(URL, USER, PWD);
            System.out.println("Database connection established.");
        } catch (ClassNotFoundException e) {
            System.err.println("Erreur de chargement du driver : " + e.getMessage());
            throw new RuntimeException("Failed to load MySQL JDBC driver", e);
        } catch (SQLException e) {
            System.err.println("Erreur de connexion à la base de données : " + e.getMessage());
            throw new RuntimeException("Failed to connect to database", e);
        }
    }

    public static DataSource getInstance() {
        if (instance == null) instance = new DataSource();
        return instance;
    }

    public Connection getCnx() throws SQLException {
        return DriverManager.getConnection(URL, USER, PWD);
    }
    public Connection getConnection(){
        return connection;
    }

}
