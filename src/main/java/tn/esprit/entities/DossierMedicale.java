package tn.esprit.entities;

import java.time.LocalDate;

public class DossierMedicale {
    private int id;
    private LocalDate datecreation;
    private String groupe_sanguin;
    private String image;
    private String allergies;
    private String antecedents_medecaux;
    private String traitements_actuels;
    private String notes;

    // Constructeurs
    public DossierMedicale() {
    }

    public DossierMedicale(LocalDate datecreation, String groupe_sanguin, String image) {
        this.datecreation = datecreation;
        this.groupe_sanguin = groupe_sanguin;
        this.image = image;
    }

    public DossierMedicale(LocalDate datecreation, String groupe_sanguin, String image,
                           String allergies, String antecedents_medecaux,
                           String traitements_actuels, String notes) {
        this.datecreation = datecreation;
        this.groupe_sanguin = groupe_sanguin;
        this.image = image;
        this.allergies = allergies;
        this.antecedents_medecaux = antecedents_medecaux;
        this.traitements_actuels = traitements_actuels;
        this.notes = notes;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getDatecreation() {
        return datecreation;
    }

    public void setDatecreation(LocalDate datecreation) {
        this.datecreation = datecreation;
    }

    public String getGroupe_sanguin() {
        return groupe_sanguin;
    }

    public void setGroupe_sanguin(String groupe_sanguin) {
        this.groupe_sanguin = groupe_sanguin;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public String getAntecedents_medecaux() {
        return antecedents_medecaux;
    }

    public void setAntecedents_medecaux(String antecedents_medecaux) {
        this.antecedents_medecaux = antecedents_medecaux;
    }

    public String getTraitements_actuels() {
        return traitements_actuels;
    }

    public void setTraitements_actuels(String traitements_actuels) {
        this.traitements_actuels = traitements_actuels;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return "DossierMedicale{" +
                "id=" + id +
                ", datecreation=" + datecreation +
                ", groupe_sanguin='" + groupe_sanguin + '\'' +
                ", image='" + image + '\'' +
                ", allergies='" + allergies + '\'' +
                ", antecedents_medecaux='" + antecedents_medecaux + '\'' +
                ", traitements_actuels='" + traitements_actuels + '\'' +
                ", notes='" + notes + '\'' +
                '}';
    }
} 