package entite;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDateTime;
import java.util.List;

public class commande {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty nom = new SimpleStringProperty();
    private final StringProperty prenom = new SimpleStringProperty();
    private final DoubleProperty montantTotal = new SimpleDoubleProperty();
    private final StringProperty adresseMail = new SimpleStringProperty();
    private final StringProperty remarques = new SimpleStringProperty();
    private final ObjectProperty<LocalDateTime> createdAt = new SimpleObjectProperty<>();
    private final DoubleProperty latitude = new SimpleDoubleProperty();
    private final DoubleProperty longitude = new SimpleDoubleProperty();
    private final StringProperty adresseComplete = new SimpleStringProperty();
    private final StringProperty qrCodePath = new SimpleStringProperty();

    // Constructeurs
    public commande() {
        this.createdAt.set(LocalDateTime.now());
    }

    public commande(String nom, String prenom, double montantTotal, String adresseMail) {
        this();
        this.nom.set(nom);
        this.prenom.set(prenom);
        this.montantTotal.set(montantTotal);
        this.adresseMail.set(adresseMail);
    }

    // Getters standards
    public int getId() { return id.get(); }
    public String getNom() { return nom.get(); }
    public String getPrenom() { return prenom.get(); }
    public double getMontantTotal() { return montantTotal.get(); }
    public String getAdresseMail() { return adresseMail.get(); }
    public String getRemarques() { return remarques.get(); }
    public LocalDateTime getCreatedAt() { return createdAt.get(); }
    public double getLatitude() { return latitude.get(); }
    public double getLongitude() { return longitude.get(); }
    public String getAdresseComplete() { return adresseComplete.get(); }
    public String getQrCodePath() { return qrCodePath.get(); }

    // Setters standards
    public void setId(int id) { this.id.set(id); }
    public void setNom(String nom) { this.nom.set(nom); }
    public void setPrenom(String prenom) { this.prenom.set(prenom); }
    public void setMontantTotal(double montantTotal) { this.montantTotal.set(montantTotal); }
    public void setAdresseMail(String adresseMail) { this.adresseMail.set(adresseMail); }
    public void setRemarques(String remarques) { this.remarques.set(remarques); }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt.set(createdAt); }
    public void setLatitude(double latitude) { this.latitude.set(latitude); }
    public void setLongitude(double longitude) { this.longitude.set(longitude); }
    public void setAdresseComplete(String adresseComplete) { this.adresseComplete.set(adresseComplete); }
    public void setQrCodePath(String qrCodePath) { this.qrCodePath.set(qrCodePath); }

    // Property getters (nécessaires pour JavaFX)
    public IntegerProperty idProperty() { return id; }
    public StringProperty nomProperty() { return nom; }
    public StringProperty prenomProperty() { return prenom; }
    public DoubleProperty montantTotalProperty() { return montantTotal; }
    public StringProperty adresseMailProperty() { return adresseMail; }
    public StringProperty remarquesProperty() { return remarques; }
    public ObjectProperty<LocalDateTime> createdAtProperty() { return createdAt; }
    public DoubleProperty latitudeProperty() { return latitude; }
    public DoubleProperty longitudeProperty() { return longitude; }
    public StringProperty adresseCompleteProperty() { return adresseComplete; }
    public StringProperty qrCodePathProperty() { return qrCodePath; }
    private final ListProperty<Offre> offres = new SimpleListProperty<>(FXCollections.observableArrayList());
    @Override
    public String toString() {
        return "Commande #" + getId() + " - " + getNom() + " " + getPrenom();
    }
    public ObservableList<Offre> getOffres() {
        return offres.get();
    }

    public ListProperty<Offre> offresProperty() {
        return offres;
    }

    public void setOffres(List<Offre> offres) {
        this.offres.setAll(offres);
    }
}
