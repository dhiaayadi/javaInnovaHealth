package entities;

import java.sql.Date;

public class Service {
    private int id;
    private String nom;
    private String content;
    private Date created;
    private Date updated;
    private String categorie;
    private boolean dispoDomicile;
    private int duree;
    private int prix;
    private String image;
    private float rating; // champ ajouté

    public Service() {}

    public Service(int id, String nom, String content, Date created, Date updated,
                   String categorie, boolean dispoDomicile, int duree, int prix, String image, float rating) {
        this.id = id;
        this.nom = nom;
        this.content = content;
        this.created = created;
        this.updated = updated;
        this.categorie = categorie;
        this.dispoDomicile = dispoDomicile;
        this.duree = duree;
        this.prix = prix;
        this.image = image;
        this.rating = rating;
    }

    public Service(String nom, String content, Date created, Date updated,
                   String categorie, boolean dispoDomicile, int duree, int prix, String image) {
        this.nom = nom;
        this.content = content;
        this.created = created;
        this.updated = updated;
        this.categorie = categorie;
        this.dispoDomicile = dispoDomicile;
        this.duree = duree;
        this.prix = prix;
        this.image = image;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Date getCreated() { return created; }
    public void setCreated(Date created) { this.created = created; }

    public Date getUpdated() { return updated; }
    public void setUpdated(Date updated) { this.updated = updated; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public boolean isDispoDomicile() { return dispoDomicile; }
    public void setDispoDomicile(boolean dispoDomicile) { this.dispoDomicile = dispoDomicile; }

    public int getDuree() { return duree; }
    public void setDuree(int duree) { this.duree = duree; }

    public int getPrix() { return prix; }
    public void setPrix(int prix) { this.prix = prix; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    @Override
    public String toString() {
        return "Service{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", content='" + content + '\'' +
                ", created=" + created +
                ", updated=" + updated +
                ", categorie='" + categorie + '\'' +
                ", dispoDomicile=" + dispoDomicile +
                ", duree=" + duree +
                ", prix=" + prix +
                ", image='" + image + '\'' +
                ", rating=" + rating +
                '}';
    }
}