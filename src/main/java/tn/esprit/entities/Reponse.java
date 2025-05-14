package tn.esprit.entities;

import java.time.LocalDate;

public class Reponse {
    private int id;
    private int reclamationId;
    private LocalDate date;
    private String contenuReponse;

    // Constructeurs
    public Reponse() {
    }

    public Reponse(int reclamationId, String contenuReponse) {
        this.reclamationId = reclamationId;
        this.date = LocalDate.now();
        this.contenuReponse = contenuReponse;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getReclamationId() {
        return reclamationId;
    }

    public void setReclamationId(int reclamationId) {
        this.reclamationId = reclamationId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getContenuReponse() {
        return contenuReponse;
    }

    public void setContenuReponse(String contenuReponse) {
        this.contenuReponse = contenuReponse;
    }

    @Override
    public String toString() {
        return "Reponse{" +
                "id=" + id +
                ", reclamationId=" + reclamationId +
                ", date=" + date +
                ", contenuReponse='" + contenuReponse + '\'' +
                '}';
    }
}