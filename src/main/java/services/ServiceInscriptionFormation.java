package services;

import entities.Categorie;
import entities.CrudInscriptionFormation;
import entities.Formation;
import entities.InscriptionFormation;
import utils.MyDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceInscriptionFormation implements CrudInscriptionFormation<InscriptionFormation> {

    public Connection conx;
    public Statement stm;


    public ServiceInscriptionFormation() {
        conx = MyDB.getInstance().getConx();
    }

    @Override
    public void ajouter(InscriptionFormation i) {
        String req =
                "INSERT INTO inscription_formation"
                        + "(formation_id,nom,prenom,email,telephone)"
                        + "VALUES(?,?,?,?,?)";
        try {
            PreparedStatement ps = conx.prepareStatement(req);
            ps.setInt(1, i.getFormation_id());
            ps.setString(2, i.getNom());
            ps.setString(3, i.getPrenom());
            ps.setString(4, i.getEmail());
            ps.setString(5, i.getTelephone());
            ps.executeUpdate();
            System.out.println("Inscription Ajoutée !!");
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    public void modifier(InscriptionFormation i) {
        try {
            String req = "UPDATE inscription_formation SET formation_id=?, nom=?, prenom=?, email=?, telephone=? WHERE id=?";
            PreparedStatement pst = conx.prepareStatement(req);
            pst.setInt(6, i.getId());
            pst.setInt(1, i.getFormation_id());
            pst.setString(2, i.getNom());
            pst.setString(3, i.getPrenom());
            pst.setString(4, i.getEmail());
            pst.setString(5, i.getTelephone());

            pst.executeUpdate();
            System.out.println("Inscription Modifiée !");
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {
        String req = "DELETE FROM inscription_formation WHERE id=?";
        try {
            PreparedStatement pst = conx.prepareStatement(req);
            pst.setInt(1, id);
            pst.executeUpdate();
            System.out.println("Inscription suprimée !");

        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    public List<InscriptionFormation> Show() {
        List<InscriptionFormation> list = new ArrayList<>();

        try {
            String req = "SELECT * from inscription_formation";
            Statement st = conx.createStatement();
            ResultSet rs = st.executeQuery(req);
            while (rs.next()) {
                list.add(new InscriptionFormation(rs.getInt("id"), rs.getInt("formation_id"),
                        rs.getString("nom"), rs.getString("prenom"),
                        rs.getString("email"), rs.getString("telephone")));
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return list;
    }


    public InscriptionFormation getById(int id) throws SQLException {
        InscriptionFormation voi = null;
        String sql = "SELECT * FROM inscription_formation WHERE id = ?";
        try {
            PreparedStatement pst = conx.prepareStatement(sql);
            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                voi=new InscriptionFormation(rs.getInt("id"), rs.getInt("formation_id"),
                        rs.getString("nom"), rs.getString("prenom"),
                        rs.getString("email"), rs.getString("telephone"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return voi;
    }


    public int getNbInscriptionByIdFormation(int idFormation) throws SQLException {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM inscription_formation WHERE formation_id = ?";
        try {
            PreparedStatement pst = conx.prepareStatement(sql);
            pst.setInt(1, idFormation);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                count=rs.getInt(1);;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }

}
