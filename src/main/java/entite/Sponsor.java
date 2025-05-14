package entite;

public class Sponsor {
    private int id;
    private String nom;
    private String logo;
    private String siteweb;
    private String contact;

    public Sponsor() {}

    public Sponsor(int id, String nom, String logo, String siteweb, String contact) {
        this.id = id;
        this.nom = nom;
        this.logo = logo;
        this.siteweb = siteweb;
        this.contact = contact;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getLogo() { return logo; }
    public void setLogo(String logo) { this.logo = logo; }

    public String getSiteweb() { return siteweb; }
    public void setSiteweb(String siteweb) { this.siteweb = siteweb; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    @Override
    public String toString() {
        return nom; // Pour l'affichage dans la ComboBox
    }
}