package service;

import entite.Personne;
import util.DataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonneService implements IService<Personne> {

    private Connection cnx;
    private Statement ste;
    private PreparedStatement pst;
    private ResultSet rs;

    public PersonneService() {
        cnx = DataSource.getInstance().getConnection();
    }

    @Override
    public void create(Personne personne) {
        String requete = "INSERT INTO offre (titre, description, prix) VALUES ('" + personne.getNom() + "', '" + personne.getPrenom() + "', 100)";
        try {
            ste = cnx.createStatement();
            ste.executeUpdate(requete);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void createPst(Personne personne) {
        String requete = "INSERT INTO offre (titre, description, prix) VALUES (?, ?, ?)";
        try {
            pst = cnx.prepareStatement(requete);
            pst.setString(1, personne.getNom());  // Correspond à 'titre'
            pst.setString(2, personne.getPrenom()); // Correspond à 'description'
            pst.setInt(3, 100); // Valeur arbitraire pour 'prix'
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(Personne personne) {
        String requete = "DELETE FROM offre WHERE id = ?";
        try {
            pst = cnx.prepareStatement(requete);
            pst.setInt(1, personne.getId());
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Personne personne) {
        String requete = "UPDATE offre SET titre = ?, description = ? WHERE id = ?";
        try {
            pst = cnx.prepareStatement(requete);
            pst.setString(1, personne.getNom());
            pst.setString(2, personne.getPrenom());
            pst.setInt(3, personne.getId());
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Personne> readAll() {
        List<Personne> list = new ArrayList<>();
        String requete = "SELECT * FROM offre";
        try {
            ste = cnx.createStatement();
            rs = ste.executeQuery(requete);
            while (rs.next()) {
                list.add(new Personne(rs.getInt("id"),
                        rs.getString("titre"),  // Correspond à 'nom'
                        rs.getString("description"))); // Correspond à 'prenom'
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    @Override
    public Personne readById(int id) {
        String requete = "SELECT * FROM offre WHERE id = ?";
        try {
            pst = cnx.prepareStatement(requete);
            pst.setInt(1, id);
            rs = pst.executeQuery();
            if (rs.next()) {
                return new Personne(rs.getInt("id"),
                        rs.getString("titre"),
                        rs.getString("description"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }
}
