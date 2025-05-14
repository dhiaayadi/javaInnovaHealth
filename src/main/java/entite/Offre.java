package entite;

public class Offre {
    private int id;
    private String titre;
    private String description;
    private String dateDebut;
    private String dateFin;
    private int remise;
    private String image;
    private int prix;
    private int sponsorId;
    private boolean active;
    private String sponsorNom;

    public Offre() {}

    public Offre(int id, String titre, String description, String dateDebut, String dateFin,
                 int remise, String image, int prix, int sponsorId, boolean active) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.remise = remise;
        this.image = image;
        this.prix = prix;
        this.sponsorId = sponsorId;
        this.active = active;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDateDebut() { return dateDebut; }
    public void setDateDebut(String dateDebut) { this.dateDebut = dateDebut; }

    public String getDateFin() { return dateFin; }
    public void setDateFin(String dateFin) { this.dateFin = dateFin; }

    public int getRemise() { return remise; }
    public void setRemise(int remise) { this.remise = remise; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public int getPrix() { return prix; }
    public void setPrix(int prix) { this.prix = prix; }

    public int getSponsorId() { return sponsorId; }
    public void setSponsorId(int sponsorId) { this.sponsorId = sponsorId; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getSponsorNom() { return sponsorNom; }
    public void setSponsorNom(String sponsorNom) { this.sponsorNom = sponsorNom; }

    @Override
    public String toString() {
        return "Offre{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", description='" + description + '\'' +
                ", dateDebut='" + dateDebut + '\'' +
                ", dateFin='" + dateFin + '\'' +
                ", remise=" + remise +
                ", image='" + image + '\'' +
                ", prix=" + prix +
                ", sponsorId=" + sponsorId +
                ", active=" + active +
                ", sponsorNom='" + sponsorNom + '\'' +
                '}';
    }
}