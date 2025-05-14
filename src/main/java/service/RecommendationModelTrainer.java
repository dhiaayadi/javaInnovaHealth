package service;

import org.apache.mahout.cf.taste.common.TasteException;
import org.apache.mahout.cf.taste.impl.common.LongPrimitiveIterator;
import org.apache.mahout.cf.taste.impl.model.file.FileDataModel;
import org.apache.mahout.cf.taste.impl.recommender.svd.ALSWRFactorizer;
import org.apache.mahout.cf.taste.impl.recommender.svd.SVDRecommender;
import org.apache.mahout.cf.taste.model.DataModel;
import org.apache.mahout.cf.taste.recommender.RecommendedItem;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class RecommendationModelTrainer {
    private static final String INTERACTION_FILE = "user_interactions.csv";
    private static final String TEMP_INTERACTION_FILE = "temp_user_interactions.csv";
    private static final String OUTPUT_FILE = "recommendations.dat";

    public static void trainModel() {
        try {
            File dataFile = new File(INTERACTION_FILE);
            if (!dataFile.exists()) {
                System.out.println("Aucune donnée d'interaction disponible à : " + INTERACTION_FILE);
                return;
            }

            // Preprocess user_interactions.csv to remove timestamp
            preprocessInteractionFile(dataFile);

            // Load data model from preprocessed file
            DataModel model = new FileDataModel(new File(TEMP_INTERACTION_FILE));
            ALSWRFactorizer factorizer = new ALSWRFactorizer(model, 10, 0.05, 10); // 10 facteurs latents
            SVDRecommender recommender = new SVDRecommender(model, factorizer);

            // Generate recommendations for all users
            Map<Integer, List<Integer>> recommendations = new HashMap<>();
            LongPrimitiveIterator userIterator = model.getUserIDs();
            while (userIterator.hasNext()) {
                long userIdLong = userIterator.nextLong();
                // Safely convert Long to int
                if (userIdLong < Integer.MIN_VALUE || userIdLong > Integer.MAX_VALUE) {
                    System.err.println("ID utilisateur " + userIdLong + " hors des limites de int, ignoré.");
                    continue;
                }
                int userId = (int) userIdLong;
                try {
                    List<RecommendedItem> recs = recommender.recommend(userId, 10); // Top 10 recommendations
                    List<Integer> offerIds = recs.stream()
                            .map(item -> (int) item.getItemID()) // Assumes item IDs fit in int
                            .collect(Collectors.toList());
                    recommendations.put(userId, offerIds);
                } catch (TasteException e) {
                    System.err.println("Erreur lors de la génération des recommandations pour l'utilisateur " + userId);
                    e.printStackTrace();
                }
            }

            // Save recommendations to file
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(OUTPUT_FILE))) {
                oos.writeObject(recommendations);
                System.out.println("Recommandations générées et sauvegardées avec succès dans : " + OUTPUT_FILE);
            } catch (IOException e) {
                System.err.println("Erreur lors de la sauvegarde des recommandations.");
                e.printStackTrace();
            }

            // Clean up temporary file
            new File(TEMP_INTERACTION_FILE).delete();
        } catch (IOException | TasteException e) {
            System.err.println("Erreur lors de l'entraînement du modèle.");
            e.printStackTrace();
        }
    }

    private static void preprocessInteractionFile(File inputFile) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(TEMP_INTERACTION_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Split by comma and take only userId, offerId, rating (ignore timestamp)
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    writer.write(parts[0] + "," + parts[1] + "," + parts[2] + "\n");
                }
            }
        }
    }

    public static void main(String[] args) {
        trainModel();
    }
}