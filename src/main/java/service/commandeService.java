package service;

import entite.commande;
import entite.Offre;
import util.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class commandeService {
    private Connection connection;

    public commandeService() {
        this.connection = DataSource.getInstance().getConnection();
    }

    public boolean createCommande(commande commande, Map<Offre, Integer> cartItems) {
        String query = "INSERT INTO commande (nom, prenom, montant_total, adresse_mail, remarques, " +
                "created_at, latitude, longitude, adresse_complete, qr_code_path) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String queryOffre = "INSERT INTO commande_offre (commande_id, offre_id, quantite) VALUES (?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            connection.setAutoCommit(false); // Début de la transaction

            // Insérer la commande
            statement.setString(1, commande.getNom());
            statement.setString(2, commande.getPrenom());
            statement.setDouble(3, commande.getMontantTotal());
            statement.setString(4, commande.getAdresseMail());
            statement.setString(5, commande.getRemarques());
            statement.setTimestamp(6, Timestamp.valueOf(commande.getCreatedAt()));
            statement.setDouble(7, commande.getLatitude());
            statement.setDouble(8, commande.getLongitude());
            statement.setString(9, commande.getAdresseComplete());
            statement.setString(10, commande.getQrCodePath());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("La création de la commande a échoué, aucune ligne affectée.");
            }

            // Récupérer l'ID généré
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    commande.setId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("La création de la commande a échoué, aucun ID obtenu.");
                }
            }

            // Insérer les offres associées
            try (PreparedStatement offreStatement = connection.prepareStatement(queryOffre)) {
                for (Map.Entry<Offre, Integer> entry : cartItems.entrySet()) {
                    offreStatement.setInt(1, commande.getId());
                    offreStatement.setInt(2, entry.getKey().getId());
                    offreStatement.setInt(3, entry.getValue());
                    offreStatement.executeUpdate();
                }
            }

            connection.commit(); // Valider la transaction
            return true;
        } catch (SQLException e) {
            try {
                connection.rollback(); // Annuler la transaction en cas d'erreur
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Erreur lors de la création de la commande: " + e.getMessage());
            return false;
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public ObservableList<commande> getAllCommandes() {
        ObservableList<commande> commandes = FXCollections.observableArrayList();
        String query = "SELECT * FROM commande";
        String offreQuery = "SELECT co.offre_id, co.quantite, o.titre FROM commande_offre co " +
                "JOIN offre o ON co.offre_id = o.id WHERE co.commande_id = ?";

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            while (resultSet.next()) {
                commande cmd = mapResultSetToCommande(resultSet);

                // Récupérer les offres associées
                try (PreparedStatement offreStmt = connection.prepareStatement(offreQuery)) {
                    offreStmt.setInt(1, cmd.getId());
                    ResultSet offreRs = offreStmt.executeQuery();
                    List<Offre> offres = new ArrayList<>();

                    while (offreRs.next()) {
                        Offre offre = new Offre();
                        offre.setId(offreRs.getInt("offre_id"));
                        offre.setTitre(offreRs.getString("titre"));
                        // Vous pouvez ajouter d'autres propriétés si nécessaire
                        offres.add(offre);
                    }
                    cmd.setOffres(offres);
                }

                commandes.add(cmd);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des commandes: " + e.getMessage());
        }

        return commandes;
    }

    public commande getCommandeById(int id) {
        String query = "SELECT * FROM commande WHERE id = ?";
        String offreQuery = "SELECT co.offre_id, co.quantite, o.titre FROM commande_offre co " +
                "JOIN offre o ON co.offre_id = o.id WHERE co.commande_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    commande cmd = mapResultSetToCommande(resultSet);

                    // Récupérer les offres associées
                    try (PreparedStatement offreStmt = connection.prepareStatement(offreQuery)) {
                        offreStmt.setInt(1, id);
                        ResultSet offreRs = offreStmt.executeQuery();
                        List<Offre> offres = new ArrayList<>();

                        while (offreRs.next()) {
                            Offre offre = new Offre();
                            offre.setId(offreRs.getInt("offre_id"));
                            offre.setTitre(offreRs.getString("titre"));
                            offres.add(offre);
                        }
                        cmd.setOffres(offres);
                    }

                    return cmd;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération de la commande: " + e.getMessage());
        }

        return null;
    }

    public boolean updateCommande(commande updatedCommande) {
        String query = "UPDATE commande SET nom = ?, prenom = ?, montant_total = ?, " +
                "adresse_mail = ?, remarques = ?, created_at = ?, latitude = ?, " +
                "longitude = ?, adresse_complete = ?, qr_code_path = ? WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, updatedCommande.getNom());
            statement.setString(2, updatedCommande.getPrenom());
            statement.setDouble(3, updatedCommande.getMontantTotal());
            statement.setString(4, updatedCommande.getAdresseMail());
            statement.setString(5, updatedCommande.getRemarques());
            statement.setTimestamp(6, Timestamp.valueOf(updatedCommande.getCreatedAt()));
            statement.setDouble(7, updatedCommande.getLatitude());
            statement.setDouble(8, updatedCommande.getLongitude());
            statement.setString(9, updatedCommande.getAdresseComplete());
            statement.setString(10, updatedCommande.getQrCodePath());
            statement.setInt(11, updatedCommande.getId());

            int affectedRows = statement.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour de la commande: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteCommande(int id) {
        String deleteOffresQuery = "DELETE FROM commande_offre WHERE commande_id = ?";
        String deleteCommandeQuery = "DELETE FROM commande WHERE id = ?";

        try {
            connection.setAutoCommit(false);

            // Supprimer les offres associées
            try (PreparedStatement offreStmt = connection.prepareStatement(deleteOffresQuery)) {
                offreStmt.setInt(1, id);
                offreStmt.executeUpdate();
            }

            // Supprimer la commande
            try (PreparedStatement statement = connection.prepareStatement(deleteCommandeQuery)) {
                statement.setInt(1, id);
                int affectedRows = statement.executeUpdate();

                connection.commit();
                return affectedRows > 0;
            }
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Erreur lors de la suppression de la commande: " + e.getMessage());
            return false;
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private commande mapResultSetToCommande(ResultSet resultSet) throws SQLException {
        commande cmd = new commande();
        cmd.setId(resultSet.getInt("id"));
        cmd.setNom(resultSet.getString("nom"));
        cmd.setPrenom(resultSet.getString("prenom"));
        cmd.setMontantTotal(resultSet.getDouble("montant_total"));
        cmd.setAdresseMail(resultSet.getString("adresse_mail"));
        cmd.setRemarques(resultSet.getString("remarques"));
        cmd.setCreatedAt(resultSet.getTimestamp("created_at").toLocalDateTime());
        cmd.setLatitude(resultSet.getDouble("latitude"));
        cmd.setLongitude(resultSet.getDouble("longitude"));
        cmd.setAdresseComplete(resultSet.getString("adresse_complete"));
        cmd.setQrCodePath(resultSet.getString("qr_code_path"));
        return cmd;
    }
}