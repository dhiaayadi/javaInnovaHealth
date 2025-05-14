package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataSource {
    private static final String URL = "jdbc:mysql://localhost:3306/offre"; // Vérifie bien que la BDD 'offre' existe
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    private Connection connection;
    private static DataSource instance;

    private DataSource() {
        try {
            // Chargement explicite du driver MySQL (utile selon la version de Java)
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connexion à la base de données
            connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("✅ Connexion réussie à la base de données !");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Erreur : Driver JDBC MySQL non trouvé !");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("❌ Erreur SQL : Impossible de se connecter à la base de données !");
            e.printStackTrace();
        }
    }

    public static DataSource getInstance() {
        if (instance == null) {
            instance = new DataSource();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }
}
