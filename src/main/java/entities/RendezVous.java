package entities;

import java.sql.Timestamp;

public class RendezVous {
    private int id;
    private int servicesId;  // Id du service
    private String nomClient;
    private String title;
    private String lieu;
    private String adresse;
    private Timestamp start;
    private Timestamp end;
    private String telephone;

    // Si tu souhaites avoir un objet Service dans cette classe, ajoute une variable service
    private Service service;  // Ceci est optionnel, seulement si tu veux manipuler un objet complet

    public RendezVous() {}

    public RendezVous(int id, int servicesId, String nomClient, String title, String lieu, String adresse, Timestamp start, Timestamp end, String telephone) {
        this.id = id;
        this.servicesId = servicesId;
        this.nomClient = nomClient;
        this.title = title;
        this.lieu = lieu;
        this.adresse = adresse;
        this.start = start;
        this.end = end;
        this.telephone = telephone;
    }

    public RendezVous(int servicesId, String nomClient, String title, String lieu, String adresse, Timestamp start, Timestamp end, String telephone) {
        this.servicesId = servicesId;
        this.nomClient = nomClient;
        this.title = title;
        this.lieu = lieu;
        this.adresse = adresse;
        this.start = start;
        this.end = end;
        this.telephone = telephone;
    }



    // Getters & Setters

    public int getId() {
        return id;
    }

    public int setId(int id) {
        this.id = id;
        return id;
    }

    public int getServicesId() {
        return servicesId;
    }

    public void setServicesId(int servicesId) {
        this.servicesId = servicesId;
    }

    public String getNomClient() {
        return nomClient;
    }

    public void setNomClient(String nomClient) {
        this.nomClient = nomClient;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLieu() {
        return lieu;
    }

    public void setLieu(String lieu) {
        this.lieu = lieu;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public Timestamp getStart() {
        return start;
    }

    public void setStart(Timestamp start) {
        this.start = start;
    }

    public Timestamp getEnd() {
        return end;
    }

    public void setEnd(Timestamp end) {
        this.end = end;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    // Ajout de la méthode setService (optionnelle)
    public void setService(Service service) {
        this.service = service;
        this.servicesId = service.getId();  // Assure-toi de mettre à jour l'ID si tu utilises cette logique
    }

    public Service getService() {
        return service;
    }

    @Override
    public String toString() {
        return "RendezVous{" +
                "id=" + id +
                ", servicesId=" + servicesId +
                ", nomClient='" + nomClient + '\'' +
                ", title='" + title + '\'' +
                ", lieu='" + lieu + '\'' +
                ", adresse='" + adresse + '\'' +
                ", start=" + start +
                ", end=" + end +
                ", telephone='" + telephone + '\'' +
                '}';
    }
}
