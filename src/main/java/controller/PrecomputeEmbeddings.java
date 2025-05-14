package controller;

import org.opencv.core.*;
import org.opencv.dnn.Dnn;
import org.opencv.dnn.Net;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class PrecomputeEmbeddings {

    private static Net mobileFaceNet;
    private static final String MODEL_PATH = "C:/Users/Dhia/Downloads/InnovaHealth-integra_u-o/InnovaHealth-integra_u-o/models/MobileFaceNet.onnx";
    private static final String FACES_DIR = "C:/Users/Dhia/Downloads/InnovaHealth-integra_u-o/InnovaHealth-integra_u-o/faces";

    static {
        try {
            System.load("C:\\Users\\Dhia\\Downloads\\opencv\\build\\java\\x64\\opencv_java490.dll");
        } catch (UnsatisfiedLinkError e) {
            System.err.println("Erreur lors du chargement de la bibliothèque native OpenCV : " + e.getMessage());
            throw e;
        }
    }

    public static void main(String[] args) {
        // Charger le modèle MobileFaceNet
        try {
            mobileFaceNet = Dnn.readNetFromONNX(MODEL_PATH);
            if (mobileFaceNet.empty()) {
                throw new IOException("Modèle MobileFaceNet vide ou introuvable.");
            }
            System.out.println("Modèle MobileFaceNet chargé avec succès.");
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement du modèle MobileFaceNet : " + e.getMessage());
            return;
        }

        // Parcourir les dossiers d'utilisateurs
        File facesDir = new File(FACES_DIR);
        for (File userFolder : facesDir.listFiles()) {
            if (!userFolder.isDirectory()) continue;

            System.out.println("Pré-calcul des embeddings pour l'utilisateur : " + userFolder.getName());
            List<float[]> embeddingsList = new ArrayList<>();

            // Parcourir les images 1.jpg à 5.jpg
            for (int i = 1; i <= 5; i++) {
                String imagePath = userFolder.getAbsolutePath() + "/" + i + ".jpg";
                File imageFile = new File(imagePath);
                if (!imageFile.exists()) {
                    System.out.println("Image non trouvée : " + imagePath);
                    continue;
                }

                // Charger et prétraiter l'image
                Mat image = Imgcodecs.imread(imagePath, Imgcodecs.IMREAD_GRAYSCALE);
                if (image.empty()) {
                    System.out.println("Impossible de charger l'image : " + imagePath);
                    continue;
                }

                // Normaliser l'image
                image = normalizeImage(image);

                // Extraire l'embedding
                float[] embedding = extractEmbedding(image);
                if (embedding != null) {
                    embeddingsList.add(embedding);
                } else {
                    System.out.println("Échec de l'extraction de l'embedding pour : " + imagePath);
                }
            }

            // Sauvegarder les embeddings dans embeddings.txt
            if (!embeddingsList.isEmpty()) {
                String embeddingsPath = userFolder.getAbsolutePath() + "/embeddings.txt";
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(embeddingsPath))) {
                    for (float[] embedding : embeddingsList) {
                        for (float value : embedding) {
                            writer.write(value + " ");
                        }
                        writer.newLine();
                    }
                    System.out.println("Embeddings sauvegardés pour " + userFolder.getName() + " dans " + embeddingsPath);
                } catch (IOException e) {
                    System.err.println("Erreur lors de la sauvegarde des embeddings : " + e.getMessage());
                }
            }
        }
    }

    private static Mat normalizeImage(Mat image) {
        if (image.empty()) {
            System.err.println("Erreur : L'image d'entrée est vide dans normalizeImage");
            return image;
        }

        Mat grayImage = new Mat();
        if (image.channels() > 1) {
            Imgproc.cvtColor(image, grayImage, Imgproc.COLOR_BGR2GRAY);
        } else {
            grayImage = image.clone();
        }

        Mat grayImage8U = new Mat();
        grayImage.convertTo(grayImage8U, CvType.CV_8U);

        Mat normalized = new Mat();
        Imgproc.equalizeHist(grayImage8U, normalized);

        return normalized;
    }

    private static float[] extractEmbedding(Mat image) {
        // Redimensionner l'image à 112x112 (taille d'entrée de MobileFaceNet)
        Mat resized = new Mat();
        Imgproc.resize(image, resized, new Size(112, 112));

        // Convertir en RGB (MobileFaceNet attend une image RGB)
        Mat rgbImage = new Mat();
        if (resized.channels() == 1) {
            Imgproc.cvtColor(resized, rgbImage, Imgproc.COLOR_GRAY2RGB);
        } else {
            rgbImage = resized.clone();
        }

        // Convertir en float32 et normaliser (valeurs entre -1 et 1)
        Mat floatImage = new Mat();
        rgbImage.convertTo(floatImage, CvType.CV_32F);
        Scalar mean = new Scalar(127.5, 127.5, 127.5);
        Scalar scale = new Scalar(1.0 / 128.0);
        Core.subtract(floatImage, mean, floatImage);
        Core.multiply(floatImage, scale, floatImage);

        // Créer un blob (format attendu par OpenCV DNN : 1, 3, 112, 112)
        Mat blob = Dnn.blobFromImage(floatImage);

        // Exécuter l'inférence
        mobileFaceNet.setInput(blob);
        Mat output = mobileFaceNet.forward();

        // Convertir la sortie en tableau de floats (embedding)
        float[] embedding = new float[(int) (output.total())];
        output.get(0, 0, embedding);

        // Normaliser l'embedding
        double norm = Core.norm(new MatOfFloat(embedding));
        for (int i = 0; i < embedding.length; i++) {
            embedding[i] /= norm;
        }

        return embedding;
    }
}