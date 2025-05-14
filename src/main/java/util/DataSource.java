package util;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataSource {

    private final String USER = "root";
    private final String PWD = "";
    private final String URL = "jdbc:mysql://localhost:3306/innovahealthh";

    private static DataSource instance;

    private DataSource() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("Driver MySQL chargé !");
        } catch (ClassNotFoundException e) {
            System.err.println("Erreur de chargement du driver : " + e.getMessage());
        }
    }

    public static DataSource getInstance() {
        if (instance == null) instance = new DataSource();
        return instance;
    }

    public Connection getCnx() throws SQLException {
        return DriverManager.getConnection(URL, USER, PWD);
    }
}
