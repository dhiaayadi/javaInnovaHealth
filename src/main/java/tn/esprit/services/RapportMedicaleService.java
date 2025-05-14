package tn.esprit.services;

import tn.esprit.entities.RapportMedicale;
import tn.esprit.utils.MyDataBase;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RapportMedicaleService {
    private Connection connection = MyDataBase.getInstance().getCnx();
    
    // Add a new medical report
    public void add(RapportMedicale rapport) {
        String query = "INSERT INTO rapport_medicale (dossier_medicale_id, prescription, diagnostic, notes_medcin, fichier_joint, created) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
                
        try (PreparedStatement pst = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pst.setInt(1, rapport.getDossierMedicaleId());
            pst.setString(2, rapport.getPrescription());
            pst.setString(3, rapport.getDiagnostic());
            pst.setString(4, rapport.getNotesMedcin());
            pst.setString(5, rapport.getFichierJoint());
            pst.setTimestamp(6, Timestamp.valueOf(rapport.getCreated()));
            
            pst.executeUpdate();
            
            try (ResultSet generatedKeys = pst.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    rapport.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create medical report", e);
        }
    }
    
    // Alias for add method to support ShowDossierMedicaleController
    public void create(RapportMedicale rapport) {
        // If the new fields are used, map them to the original fields before adding
        if (rapport.getId_dossier() > 0 && rapport.getDossierMedicaleId() == 0) {
            rapport.setDossierMedicaleId(rapport.getId_dossier());
        }
        
        if (rapport.getDate_creation() != null && rapport.getCreated() == null) {
            rapport.setCreated(rapport.getDate_creation());
        }
        
        if (rapport.getContenu() != null && rapport.getNotesMedcin() == null) {
            rapport.setNotesMedcin(rapport.getContenu());
        }
        
        if (rapport.getFichier() != null && rapport.getFichierJoint() == null) {
            rapport.setFichierJoint(rapport.getFichier());
        }
        
        // Set created timestamp if not set
        if (rapport.getCreated() == null) {
            rapport.setCreated(LocalDateTime.now());
        }
        
        add(rapport);
    }
    
    // Update an existing medical report
    public void update(RapportMedicale rapport) {
        String query = "UPDATE rapport_medicale SET prescription = ?, diagnostic = ?, notes_medcin = ?, " +
                "fichier_joint = ? WHERE id = ?";
                
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setString(1, rapport.getPrescription());
            pst.setString(2, rapport.getDiagnostic());
            pst.setString(3, rapport.getNotesMedcin());
            pst.setString(4, rapport.getFichierJoint());
            pst.setInt(5, rapport.getId());
            
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update medical report", e);
        }
    }
    
    // Delete a medical report
    public void delete(int id) {
        String query = "DELETE FROM rapport_medicale WHERE id = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);
            pst.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete medical report", e);
        }
    }
    
    // Get a medical report by ID
    public RapportMedicale getById(int id) {
        String query = "SELECT * FROM rapport_medicale WHERE id = ?";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, id);
            
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRapport(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get medical report", e);
        }
        
        return null;
    }
    
    // Get all medical reports for a specific medical file
    public List<RapportMedicale> getByDossierId(int dossierId) {
        List<RapportMedicale> rapports = new ArrayList<>();
        String query = "SELECT * FROM rapport_medicale WHERE dossier_medicale_id = ? ORDER BY created DESC";
        
        try (PreparedStatement pst = connection.prepareStatement(query)) {
            pst.setInt(1, dossierId);
            
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    rapports.add(mapResultSetToRapport(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get medical reports", e);
        }
        
        return rapports;
    }
    
    // Alias method for getByDossierId to support the ShowDossierMedicaleController
    public List<RapportMedicale> getRapportsByDossier(int dossierId) {
        return getByDossierId(dossierId);
    }
    
    // Get all medical reports
    public List<RapportMedicale> getAll() {
        List<RapportMedicale> rapports = new ArrayList<>();
        String query = "SELECT * FROM rapport_medicale ORDER BY created DESC";
        
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            
            while (rs.next()) {
                rapports.add(mapResultSetToRapport(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get all medical reports", e);
        }
        
        return rapports;
    }
    
    // Map ResultSet to RapportMedicale object
    private RapportMedicale mapResultSetToRapport(ResultSet rs) throws SQLException {
        RapportMedicale rapport = new RapportMedicale();
        rapport.setId(rs.getInt("id"));
        rapport.setDossierMedicaleId(rs.getInt("dossier_medicale_id"));
        rapport.setPrescription(rs.getString("prescription"));
        rapport.setDiagnostic(rs.getString("diagnostic"));
        rapport.setNotesMedcin(rs.getString("notes_medcin"));
        rapport.setFichierJoint(rs.getString("fichier_joint"));
        
        Timestamp createdTimestamp = rs.getTimestamp("created");
        if (createdTimestamp != null) {
            rapport.setCreated(createdTimestamp.toLocalDateTime());
        }
        
        return rapport;
    }
} 