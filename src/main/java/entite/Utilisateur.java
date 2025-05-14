package entite;

import javafx.beans.property.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Utilisateur {
    private final IntegerProperty id;
    private final StringProperty nom;
    private final StringProperty prenom;
    private final IntegerProperty age;
    private final StringProperty type;
    private final StringProperty numeroTelephone;
    private final StringProperty email;
    private final StringProperty motDePasse;
    private boolean verified;
    private final BooleanProperty blocked;   // Nouveau : is_blocked
    private final BooleanProperty active;    // Nouveau : is_active
    private final BooleanProperty approved;  // Nouveau : is_approved
    private String verificationCode;
    private LocalDateTime createdAt;
    private List<String> roles;
    private boolean hasFaceData;


    // Constructeurs
    public Utilisateur() {
        this.id = new SimpleIntegerProperty();
        this.nom = new SimpleStringProperty();
        this.prenom = new SimpleStringProperty();
        this.age = new SimpleIntegerProperty();
        this.type = new SimpleStringProperty();
        this.numeroTelephone = new SimpleStringProperty();
        this.email = new SimpleStringProperty();
        this.motDePasse = new SimpleStringProperty();
        this.createdAt = LocalDateTime.now();
        this.roles = new ArrayList<>();
        this.blocked = new SimpleBooleanProperty(false);   // Par défaut : false
        this.active = new SimpleBooleanProperty(true);     // Par défaut : true
        this.approved = new SimpleBooleanProperty(false);
        this.hasFaceData = false;// Par défaut : false
    }

    public Utilisateur(int id,String nom, String prenom, int age, String type, String numeroTelephone, String email, String motDePasse,boolean is_blocked) {
        this.id = new SimpleIntegerProperty(id);
        this.nom = new SimpleStringProperty(nom);
        this.prenom = new SimpleStringProperty(prenom);
        this.age = new SimpleIntegerProperty(age);
        this.type = new SimpleStringProperty(type);
        this.numeroTelephone = new SimpleStringProperty(numeroTelephone);
        this.email = new SimpleStringProperty(email);
        this.motDePasse = new SimpleStringProperty(motDePasse);
        this.roles = new ArrayList<>(); // Initialisation de la liste des rôles
        initializeRoles(); // Initialiser les rôles en fonction du type
        this.blocked = new SimpleBooleanProperty(false);   // Par défaut : false
        this.active = new SimpleBooleanProperty(true);     // Par défaut : true
        this.approved = new SimpleBooleanProperty(false);
        this.hasFaceData = false;
    }
    private void initializeRoles() {
        // Utiliser type.get() pour obtenir la valeur String
        String typeValue = type.get();
        if (typeValue != null) {
            if (typeValue.equalsIgnoreCase("patient") || typeValue.equalsIgnoreCase("medecin")) {
                roles.add("ROLE_USER");
            }
            if (typeValue.equalsIgnoreCase("admin")) {
                roles.add("ROLE_ADMIN");
            }
        }
    }

    // Getters & Setters pour les propriétés JavaFX
    public IntegerProperty idProperty() { return id; }
    public StringProperty nomProperty() { return nom; }
    public StringProperty prenomProperty() { return prenom; }
    public IntegerProperty ageProperty() { return age; }
    public StringProperty typeProperty() { return type; }
    public StringProperty numeroTelephoneProperty() { return numeroTelephone; }
    public StringProperty emailProperty() { return email; }
    public StringProperty motDePasseProperty() { return motDePasse; }

    // Getters & Setters classiques
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }

    public String getNom() { return nom.get(); }
    public void setNom(String nom) { this.nom.set(nom); }

    public String getPrenom() { return prenom.get(); }
    public void setPrenom(String prenom) { this.prenom.set(prenom); }

    public int getAge() { return age.get(); }
    public void setAge(int age) { this.age.set(age); }

    public String getType() { return type.get(); }
    public void setType(String type) { this.type.set(type);
        initializeRoles();
    }

    public String getNumeroTelephone() { return numeroTelephone.get(); }
    public void setNumeroTelephone(String numeroTelephone) { this.numeroTelephone.set(numeroTelephone); }

    public String getEmail() { return email.get(); }
    public void setEmail(String email) { this.email.set(email); }

    public String getMotDePasse() { return motDePasse.get(); }
    public void setMotDePasse(String motDePasse) { this.motDePasse.set(motDePasse); }
    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }
    public String getVerificationCode() {
        return verificationCode;
    }

    public void setVerificationCode(String verificationCode) {
        this.verificationCode = verificationCode;
    }
    public LocalDateTime getCreatedAt() {
      return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    public List<String> getRoles() {
        // Retourner une liste unique (équivalent de array_unique en PHP)
        return roles.stream().distinct().collect(Collectors.toList());
    }

    public void setRoles(List<String> roles) {
        this.roles = new ArrayList<>(roles);
    }
    public BooleanProperty blockedProperty() { return blocked; }
    public BooleanProperty activeProperty() { return active; }
    public BooleanProperty approvedProperty() { return approved; }
    public boolean isBlocked() { return blocked.get(); }
    public void setBlocked(boolean blocked) { this.blocked.set(blocked); }

    public boolean isActive() { return active.get(); }
    public void setActive(boolean active) { this.active.set(active); }

    public boolean isApproved() { return approved.get(); }
    public void setApproved(boolean approved) { this.approved.set(approved); }
    public boolean hasFaceData() {
        return hasFaceData;
    }

    public void setHasFaceData(boolean hasFaceData) {
        this.hasFaceData = hasFaceData;
    }

}