package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MyDB {

    String url = "jdbc:mysql://localhost:3306/Formation?useSSL=false&serverTimezone=UTC";
    String username = "root";      // Default XAMPP MySQL user
    String pwd = "";           // Default XAMPP MySQL password is empty
    private Connection conx;

    public static MyDB instance;


    public static MyDB getInstance(){
        if (instance == null)
            instance = new MyDB();
        return instance;

    }
    private MyDB(){

        try {
            conx = DriverManager.getConnection(url, username, pwd);
            System.out.println("Connexion établie");
        } catch (SQLException ex) {
            System.out.println(ex.getMessage());
        }



    }

    public Connection getConx() {
        return conx;
    }
}
