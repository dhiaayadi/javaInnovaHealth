package tn.esprit.entities;

import java.time.LocalDate;

public class Reclamation {
    private int id;
    private LocalDate dateSoumission;
    private LocalDate dateResolution;
    private String commentaire;
    private String type;
    private String name;
    private String image;

    // Constructeurs
    public Reclamation() {
    }

    public Reclamation(String commentaire, String type, String name, String image) {
        this.dateSoumission = LocalDate.now();
        this.commentaire = commentaire;
        this.type = type;
        this.name = name;
        this.image = image;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getDateSoumission() {
        return dateSoumission;
    }

    public void setDateSoumission(LocalDate dateSoumission) {
        this.dateSoumission = dateSoumission;
    }

    public LocalDate getDateResolution() {
        return dateResolution;
    }

    public void setDateResolution(LocalDate dateResolution) {
        this.dateResolution = dateResolution;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    @Override
    public String toString() {
        return "Reclamation{" +
                "id=" + id +
                ", dateSoumission=" + dateSoumission +
                ", dateResolution=" + dateResolution +
                ", commentaire='" + commentaire + '\'' +
                ", type='" + type + '\'' +
                ", name='" + name + '\'' +
                ", image='" + image + '\'' +
                '}';
    }
}