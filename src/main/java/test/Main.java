package test;

import entite.Offre;
import service.OffreService;

public class Main {
    public static void main(String[] args) {
        OffreService offreService = new OffreService();

        Offre offre1 = new Offre(1, "Formation Java", "Apprenez Java de A à Z", "2025-03-01", "2025-03-30", 20, "java.png", 500, 4, true);
        Offre offre2 = new Offre(2, "Formation Python", "Maîtrisez Python et Django", "2025-04-01", "2025-04-30", 15, "python.png", 400, 3, true);

        offreService.create(offre1);
        offreService.create(offre2);

        System.out.println("📜 Toutes les offres :");
        offreService.readAll().forEach(System.out::println);

        System.out.println("🔍 Recherche de l'offre avec ID 1 : " + offreService.readById(1));

        offre1.setTitre("Formation Java Avancée");
        offreService.update(offre1);

        offreService.delete(offre2);
    }
}
