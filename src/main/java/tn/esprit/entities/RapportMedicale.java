package tn.esprit.entities;

import java.time.LocalDateTime;

public class RapportMedicale {
    private int id;
    private int dossierMedicaleId;
    private String prescription;
    private LocalDateTime created;
    private String diagnostic;
    private String notesMedcin;
    private String fichierJoint;
    
    // Additional fields for compatibility with ShowDossierMedicaleController
    private int id_dossier;
    private String contenu;
    private String fichier;
    private LocalDateTime date_creation;

    public RapportMedicale() {
    }

    public RapportMedicale(int dossierMedicaleId, String prescription, String diagnostic, String notesMedcin) {
        this.dossierMedicaleId = dossierMedicaleId;
        this.prescription = prescription;
        this.diagnostic = diagnostic;
        this.notesMedcin = notesMedcin;
        this.created = LocalDateTime.now();
        this.date_creation = created; // Set both datetime fields
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDossierMedicaleId() {
        return dossierMedicaleId;
    }

    public void setDossierMedicaleId(int dossierMedicaleId) {
        this.dossierMedicaleId = dossierMedicaleId;
        this.id_dossier = dossierMedicaleId; // Keep both fields in sync
    }

    public String getPrescription() {
        return prescription;
    }

    public void setPrescription(String prescription) {
        this.prescription = prescription;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public void setCreated(LocalDateTime created) {
        this.created = created;
        this.date_creation = created; // Keep both fields in sync
    }

    public String getDiagnostic() {
        return diagnostic;
    }

    public void setDiagnostic(String diagnostic) {
        this.diagnostic = diagnostic;
    }

    public String getNotesMedcin() {
        return notesMedcin;
    }

    public void setNotesMedcin(String notesMedcin) {
        this.notesMedcin = notesMedcin;
    }

    public String getFichierJoint() {
        return fichierJoint;
    }

    public void setFichierJoint(String fichierJoint) {
        this.fichierJoint = fichierJoint;
        this.fichier = fichierJoint; // Keep both fields in sync
    }
    
    // Additional getter/setter methods for compatibility
    
    public int getId_dossier() {
        return id_dossier;
    }

    public void setId_dossier(int id_dossier) {
        this.id_dossier = id_dossier;
        this.dossierMedicaleId = id_dossier; // Keep both fields in sync
    }

    public String getContenu() {
        return contenu != null ? contenu : getNotesMedcin(); // Use notesMedcin as a fallback
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
        this.notesMedcin = contenu; // Keep in sync with the original field
    }

    public String getFichier() {
        return fichier != null ? fichier : getFichierJoint(); // Use fichierJoint as a fallback
    }

    public void setFichier(String fichier) {
        this.fichier = fichier;
        this.fichierJoint = fichier; // Keep in sync with the original field
    }

    public LocalDateTime getDate_creation() {
        return date_creation != null ? date_creation : getCreated(); // Use created as a fallback
    }

    public void setDate_creation(LocalDateTime date_creation) {
        this.date_creation = date_creation;
        this.created = date_creation; // Keep in sync with the original field
    }

    @Override
    public String toString() {
        return "RapportMedicale{" +
                "id=" + id +
                ", dossierMedicaleId=" + dossierMedicaleId +
                ", prescription='" + prescription + '\'' +
                ", created=" + created +
                ", diagnostic='" + diagnostic + '\'' +
                ", notesMedcin='" + notesMedcin + '\'' +
                ", fichierJoint='" + fichierJoint + '\'' +
                '}';
    }
} 