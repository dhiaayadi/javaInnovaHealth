package services;

import entities.Categorie;
import entities.CrudFormation;
import entities.Formation;
import utils.MyDB;

import java.sql.*;
import java.text.Format;
import java.util.ArrayList;
import java.util.List;

public class ServiceFormation implements CrudFormation<Formation> {

    public Connection conx;
    public Statement stm;


    public ServiceFormation() {
        conx = MyDB.getInstance().getConx();
    }


    @Override
    public void ajouter(Formation f) {
        String req =
                "INSERT INTO formation"
                        + "(categorie_id,titre,description,date_debut,date_fin,lieu,prix,image)"
                        + "VALUES(?,?,?,?,?,?,?,?)";
        try {
            PreparedStatement ps = conx.prepareStatement(req);
            ps.setInt(1, f.getCategorie_id());
            ps.setString(2, f.getTitre());
            ps.setString(3, f.getDescription());
            ps.setDate(4, new java.sql.Date(f.getDate_debut().getTime()));
            ps.setDate(5, new java.sql.Date(f.getDate_fin().getTime()));
            ps.setString(6, f.getLieu());
            ps.setInt(7, f.getPrix());
            ps.setString(8, f.getImage());
            ps.executeUpdate();
            System.out.println("Formation Ajoutée !!");
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    public void modifier(Formation f) {
        try {
            String req = "UPDATE formation SET categorie_id=?, titre=?, description=?, date_debut=?," +
                    "date_fin=?, lieu=?, prix=?, image=? WHERE id=?";
            PreparedStatement pst = conx.prepareStatement(req);
            pst.setInt(9, f.getId());
            pst.setInt(1, f.getCategorie_id());
            pst.setString(2, f.getTitre());
            pst.setString(3, f.getDescription());
            pst.setDate(4, new java.sql.Date(f.getDate_debut().getTime()));
            pst.setDate(5, new java.sql.Date(f.getDate_fin().getTime()));
            pst.setString(6, f.getLieu());
            pst.setInt(7, f.getPrix());
            pst.setString(8, f.getImage());

            pst.executeUpdate();
            System.out.println("Formation Modifiée !");
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {
        String req = "DELETE FROM formation WHERE id=?";
        try {
            PreparedStatement pst = conx.prepareStatement(req);
            pst.setInt(1, id);
            pst.executeUpdate();
            System.out.println("Formation suprimée !");

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    public List<Formation> Show() {
        List<Formation> list = new ArrayList<>();

        try {
            String req = "SELECT * from formation";
            Statement st = conx.createStatement();
            ResultSet rs = st.executeQuery(req);
            while (rs.next()) {
                list.add(new Formation(rs.getInt("id"), rs.getInt("categorie_id"),
                        rs.getString("titre"),rs.getString("description"),
                        rs.getDate("date_debut"),rs.getDate("date_fin"),
                        rs.getString("lieu"),rs.getInt("prix"),rs.getString("image")));
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return list;
    }

    public Formation getById(int id) throws SQLException {
        Formation voi = null;
        String sql = "SELECT * FROM formation WHERE id = ?";
        try {
            PreparedStatement pst = conx.prepareStatement(sql);
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                voi=new Formation(rs.getInt("id"), rs.getInt("categorie_id"),
                        rs.getString("titre"),rs.getString("description"),
                        rs.getDate("date_debut"),rs.getDate("date_fin"),
                        rs.getString("lieu"),rs.getInt("prix"),rs.getString("image"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return voi;
    }


}
