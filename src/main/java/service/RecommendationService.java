package service;

import entite.Offre;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class RecommendationService {
    private static final String INTERACTION_FILE = "user_interactions.csv";
    private static final String RECOMMENDATIONS_FILE = "recommendations.dat";
    private Map<Integer, List<Integer>> recommendations;
    private final OffreService offreService = new OffreService();
    private boolean isInitialized = false;

    public RecommendationService() {
        loadRecommendations();
    }

    private void loadRecommendations() {
        try {
            File modelFile = new File(RECOMMENDATIONS_FILE);
            if (modelFile.exists()) {
                try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(RECOMMENDATIONS_FILE))) {
                    recommendations = (Map<Integer, List<Integer>>) in.readObject();
                    isInitialized = true;
                }
            } else {
                System.out.println("Fichier de recommandations non trouvé : " + RECOMMENDATIONS_FILE);
                recommendations = new HashMap<>();
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erreur lors du chargement des recommandations : " + e.getMessage());
            e.printStackTrace();
            recommendations = new HashMap<>();
        }
    }

    public String checkHealth() {
        return isInitialized ? "Service healthy" : "Service not initialized";
    }

    public void logInteraction(int userId, int offerId, String actionType) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(INTERACTION_FILE, true))) {
            // Attribuer une note de 1 pour l'action "add_to_cart"
            writer.write(userId + "," + offerId + ",1," + System.currentTimeMillis() + "\n");
        } catch (IOException e) {
            System.err.println("Erreur lors de l'enregistrement de l'interaction.");
            e.printStackTrace();
        }
    }

    public List<Offre> getRecommendations(int userId, int limit) {
        List<Offre> allOffers = offreService.readAllWithSponsor();
        if (allOffers == null || allOffers.isEmpty()) {
            return Collections.emptyList();
        }

        List<Integer> recommendedOfferIds = recommendations.getOrDefault(userId, Collections.emptyList());
        if (recommendedOfferIds.isEmpty()) {
            // Fallback: trier par prix remisé si aucune recommandation
            return allOffers.stream()
                    .sorted(Comparator.comparingDouble(this::getDiscountedPrice))
                    .limit(limit)
                    .collect(Collectors.toList());
        }

        // Retourner les offres recommandées, triées par ordre de recommandation
        List<Offre> recommendedOffers = allOffers.stream()
                .filter(offre -> recommendedOfferIds.contains(offre.getId()))
                .sorted(Comparator.comparingInt(offre -> recommendedOfferIds.indexOf(offre.getId())))
                .collect(Collectors.toList());

        // Ajouter d'autres offres si moins de 'limit' recommandations
        List<Offre> otherOffers = allOffers.stream()
                .filter(offre -> !recommendedOfferIds.contains(offre.getId()))
                .sorted(Comparator.comparingDouble(this::getDiscountedPrice))
                .limit(limit - recommendedOffers.size())
                .collect(Collectors.toList());

        recommendedOffers.addAll(otherOffers);
        return recommendedOffers;
    }

    private double getDiscountedPrice(Offre offre) {
        if (offre.getPrix() >= 0 && offre.getRemise() >= 0) {
            return offre.getPrix() * (1 - offre.getRemise() / 100.0);
        }
        return offre.getPrix() >= 0 ? offre.getPrix() : Double.MAX_VALUE;
    }
}