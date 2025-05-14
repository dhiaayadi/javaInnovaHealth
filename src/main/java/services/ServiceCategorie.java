package services;

import entities.Categorie;
import entities.CrudCategorie;
import utils.MyDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceCategorie implements CrudCategorie<Categorie> {

    public Connection conx;
    public Statement stm;


    public ServiceCategorie() {
        conx = MyDB.getInstance().getConx();
    }


    @Override
    public void ajouter(Categorie c) {
        String req =
                "INSERT INTO categorie"
                        + "(nom,description)"
                        + "VALUES(?,?)";
        try {
            PreparedStatement ps = conx.prepareStatement(req);
            ps.setString(1, c.getNom());
            ps.setString(2, c.getDescription());
            ps.executeUpdate();
            System.out.println("Categorie Ajoutée !!");
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    public void modifier(Categorie c) {
        try {
            String req = "UPDATE categorie SET nom=?, description=? WHERE id=?";
            PreparedStatement pst = conx.prepareStatement(req);
            pst.setInt(3, c.getId());
            pst.setString(1, c.getNom());
            pst.setString(2, c.getDescription());

            pst.executeUpdate();
            System.out.println("Categorie Modifiée !");
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {
        String req = "DELETE FROM categorie WHERE id=?";
        try {
            PreparedStatement pst = conx.prepareStatement(req);
            pst.setInt(1, id);
            pst.executeUpdate();
            System.out.println("Categorie suprimée !");

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    public List<Categorie> Show() {
        List<Categorie> list = new ArrayList<>();

        try {
            String req = "SELECT * from categorie";
            Statement st = conx.createStatement();
            ResultSet rs = st.executeQuery(req);
            while (rs.next()) {
                list.add(new Categorie(rs.getInt("id"), rs.getString("nom"),
                        rs.getString("description")));
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return list;
    }

    public Categorie getById(int id) throws SQLException {
        Categorie voi = null;
        String sql = "SELECT * FROM categorie WHERE id = ?";
        try {
            PreparedStatement pst = conx.prepareStatement(sql);
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                voi=new Categorie(rs.getInt("id"), rs.getString("nom"),
                        rs.getString("description"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return voi;
    }
}
