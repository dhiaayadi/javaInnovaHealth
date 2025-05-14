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

    // Constructeurs
    public RapportMedicale() {
    }

    public RapportMedicale(int dossierMedicaleId, String prescription) {
        this.dossierMedicaleId = dossierMedicaleId;
        this.prescription = prescription;
        this.created = LocalDateTime.now();
    }

    public RapportMedicale(int dossierMedicaleId, String prescription,
                           String diagnostic, String notesMedcin,
                           String fichierJoint) {
        this.dossierMedicaleId = dossierMedicaleId;
        this.prescription = prescription;
        this.created = LocalDateTime.now();
        this.diagnostic = diagnostic;
        this.notesMedcin = notesMedcin;
        this.fichierJoint = fichierJoint;
    }

    // Getters et Setters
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