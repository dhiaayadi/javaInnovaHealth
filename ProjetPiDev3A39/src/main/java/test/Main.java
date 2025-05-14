package test;

import entite.Personne;
import service.PersonneService;

public class Main {
    public static void main(String[] args) {
        PersonneService ps = new PersonneService();

        // Ajouter une nouvelle offre
        Personne p = new Personne(1, "Formation Java", "Apprenez Java de A à Z");
        ps.createPst(p);
        System.out.println("Offre ajoutée ✅");

        // Lire toutes les offres
        System.out.println("Liste des offres :");
        ps.readAll().forEach(System.out::println);

        // Lire une offre par ID
        System.out.println("Lecture de l'offre avec ID 1:");
        System.out.println(ps.readById(1));

        // Mise à jour de l'offre
        p.setNom("Formation Java Avancée");
        p.setPrenom("Apprenez les concepts avancés");
        ps.update(p);
        System.out.println("Offre mise à jour ✅");

        // Suppression de l'offre
        ps.delete(p);
        System.out.println("Offre supprimée ✅");
    }
}
