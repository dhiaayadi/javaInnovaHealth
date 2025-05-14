package controller;

import entite.Utilisateur;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import org.opencv.core.*;
import org.opencv.dnn.Dnn;
import org.opencv.dnn.Net;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.videoio.VideoCapture;
import org.opencv.videoio.Videoio;
import service.UtilisateurService;
import util.SessionManager;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FaceLoginController {

    @FXML private ImageView cameraFeed;
    @FXML private Button startCameraButton;
    @FXML private Button captureFaceButton;
    @FXML private ProgressIndicator spinner;
    @FXML private  Button backButton;

    // Ajout du spinner

    private VideoCapture capture;
    private CascadeClassifier faceCascade;
    private boolean cameraActive = false;
    private Thread cameraThread;
    private final UtilisateurService utilisateurService = new UtilisateurService();
    private Net mobileFaceNet;
    private static final String MODEL_PATH = "C:/Users/Dhia/Downloads/InnovaHealth-integra_u-o/InnovaHealth-integra_u-o/models/MobileFaceNet.onnx";
    private static final double THRESHOLD = 0.7;

    static {
        try {
            System.load("C:\\Users\\Dhia\\Downloads\\opencv\\build\\java\\x64\\opencv_java490.dll");
        } catch (UnsatisfiedLinkError e) {
            System.err.println("Erreur lors du chargement de la bibliothèque native OpenCV : " + e.getMessage());
            throw e;
        }
    }

    private String extractResourceToTempFile(String resourcePath) throws IOException {
        InputStream inputStream = getClass().getResourceAsStream(resourcePath);
        if (inputStream == null) {
            throw new IOException("Ressource non trouvée : " + resourcePath);
        }

        Path tempFile = Files.createTempFile("haarcascade_", ".xml");
        tempFile.toFile().deleteOnExit();

        try (FileOutputStream outputStream = new FileOutputStream(tempFile.toFile())) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        } finally {
            inputStream.close();
        }

        return tempFile.toString();
    }

    @FXML
    public void initialize() {
        try {
            System.out.println("Version d'OpenCV : " + Core.getVersionString());
        } catch (UnsatisfiedLinkError e) {
            System.err.println("Erreur : Bibliothèque native OpenCV non chargée : " + e.getMessage());
            showAlert("Erreur", "Impossible de charger la bibliothèque OpenCV. Veuillez contacter l'administrateur.");
            redirectToLogin();
            return;
        }

        // Charger le modèle MobileFaceNet
        try {
            mobileFaceNet = Dnn.readNetFromONNX(MODEL_PATH);
            if (mobileFaceNet.empty()) {
                throw new IOException("Modèle MobileFaceNet vide ou introuvable.");
            }
            System.out.println("Modèle MobileFaceNet chargé avec succès.");
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement du modèle MobileFaceNet : " + e.getMessage());
            showAlert("Erreur", "Impossible de charger le modèle de reconnaissance faciale.");
            redirectToLogin();
            return;
        }

        capture = new VideoCapture();
        faceCascade = new CascadeClassifier();
        String cascadePath;
        try {
            cascadePath = extractResourceToTempFile("/haarcascades/haarcascade_frontalface_alt.xml");
        } catch (IOException e) {
            System.err.println("Erreur lors de l'extraction du classificateur Haar : " + e.getMessage());
            showAlert("Erreur", "Impossible de localiser le classificateur Haar.");
            redirectToLogin();
            return;
        }
        if (!faceCascade.load(cascadePath)) {
            System.err.println("Erreur : Impossible de charger le classificateur Haar à " + cascadePath);
            showAlert("Erreur", "Impossible de charger le classificateur Haar. Veuillez contacter l'administrateur.");
            redirectToLogin();
            return;
        }

        startCameraButton.setDisable(false);
        captureFaceButton.setDisable(true);
        cameraFeed.setDisable(false);
    }

    @FXML
    private void startCamera() {
        if (!cameraActive) {
            int cameraIndex = 0;
            boolean cameraOpened = false;
            int[] backends = {Videoio.CAP_MSMF, Videoio.CAP_DSHOW, Videoio.CAP_ANY};

            for (int backend : backends) {
                String backendName = getBackendName(backend);
                for (int i = 0; i < 5; i++) {
                    System.out.println("Tentative d'ouverture de la caméra à l'index : " + i + " avec backend " + backendName);
                    try {
                        if (capture.open(i, backend)) {
                            cameraIndex = i;
                            cameraOpened = true;
                            System.out.println("Caméra ouverte avec succès à l'index : " + i + " avec backend " + backendName);
                            break;
                        }
                    } catch (Exception e) {
                        System.err.println("Échec de l'ouverture de la caméra à l'index " + i + ", backend " + backendName + " : " + e.getMessage());
                        e.printStackTrace();
                    }
                }
                if (cameraOpened) break;
            }

            if (!cameraOpened) {
                System.err.println("Erreur : Impossible d'ouvrir une caméra avec les backends testés.");
                showAlert("Erreur", "Impossible d'ouvrir une caméra. Vérifiez que la caméra est connectée, que les pilotes sont à jour et que les permissions sont accordées.");
                return;
            }

            cameraActive = true;
            startCameraButton.setText("Arrêter la caméra");
            captureFaceButton.setDisable(false);
            cameraThread = new Thread(() -> {
                int failedAttempts = 0;
                final int maxFailedAttempts = 10;
                while (cameraActive) {
                    try {
                        Image image = grabFrame();
                        if (image != null) {
                            Platform.runLater(() -> cameraFeed.setImage(image));
                            failedAttempts = 0;
                        } else {
                            failedAttempts++;
                            if (failedAttempts >= maxFailedAttempts) {
                                System.err.println("Trop d'échecs consécutifs lors de la capture des frames. Arrêt de la caméra.");
                                Platform.runLater(() -> {
                                    showAlert("Erreur", "Impossible de capturer le flux vidéo. La caméra va être arrêtée.");
                                    stopCamera();
                                });
                                break;
                            }
                        }
                        Thread.sleep(33);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        System.err.println("Thread de caméra interrompu : " + e.getMessage());
                        break;
                    } catch (Exception e) {
                        System.err.println("Erreur dans le thread de caméra : " + e.getMessage());
                        break;
                    }
                }
            });
            cameraThread.setDaemon(true);
            cameraThread.start();
        } else {
            stopCamera();
        }
    }

    // Helper method to get backend name for logging
    private String getBackendName(int backend) {
        switch (backend) {
            case Videoio.CAP_MSMF:
                return "CAP_MSMF";
            case Videoio.CAP_DSHOW:
                return "CAP_DSHOW";
            case Videoio.CAP_ANY:
                return "CAP_ANY";
            default:
                return "UNKNOWN";
        }
    }

    private void stopCamera() {
        cameraActive = false;
        startCameraButton.setText("Démarrer la caméra");
        captureFaceButton.setDisable(true);
        capture.release();
        cameraFeed.setImage(null);
    }

    @FXML
    private void captureFace() {
        if (!cameraActive) {
            showAlert("Erreur", "Veuillez démarrer la caméra avant de capturer un visage.");
            return;
        }
        // Afficher le spinner pendant la reconnaissance
        Platform.runLater(() -> {
            spinner.setVisible(true);
            captureFaceButton.setDisable(true);
        });

        // Exécuter la reconnaissance dans un thread séparé pour ne pas bloquer l'UI
        new Thread(() -> {
            Mat frame = new Mat();
            if (capture.read(frame) && !frame.empty()) {
                Mat grayFrame = new Mat();
                Imgproc.cvtColor(frame, grayFrame, Imgproc.COLOR_BGR2GRAY);
                MatOfRect faces = new MatOfRect();
                faceCascade.detectMultiScale(grayFrame, faces);

                if (!faces.empty()) {
                    Rect[] detectedFaces = faces.toArray();
                    if (detectedFaces.length > 0) {
                        Rect rect = detectedFaces[0];
                        Mat faceROI = grayFrame.submat(rect);
                        faceROI = normalizeImage(faceROI);
                        Utilisateur utilisateur = recognizeFace(faceROI);
                        if (utilisateur != null) {
                            SessionManager.setCurrentUser(utilisateur);
                            Platform.runLater(() -> {
                                showAlert("Succès", "Connexion réussie ! Bienvenue, " + utilisateur.getPrenom() + " !");
                                redirectToDashboard();
                            });
                        } else {
                            Platform.runLater(() -> showAlert("Erreur", "Visage non reconnu. Veuillez réessayer ou utiliser la connexion par email."));
                        }
                    } else {
                        Platform.runLater(() -> showAlert("Aucun Visage Détecté", "Aucun visage détecté. Veuillez réessayer."));
                    }
                } else {
                    Platform.runLater(() -> showAlert("Aucun Visage Détecté", "Aucun visage détecté. Veuillez réessayer."));
                }
            } else {
                Platform.runLater(() -> showAlert("Erreur", "Impossible de lire l'image depuis la caméra."));
            }
            // Cacher le spinner après la reconnaissance
            Platform.runLater(() -> {
                spinner.setVisible(false);
                captureFaceButton.setDisable(false);
            });
        }).start();
    }


    private Mat normalizeImage(Mat image) {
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

        if (grayImage.empty()) {
            System.err.println("Erreur : grayImage est vide après conversion en niveaux de gris");
            return grayImage;
        }

        Mat grayImage8U = new Mat();
        grayImage.convertTo(grayImage8U, CvType.CV_8U);

        Mat normalized = new Mat();
        Imgproc.equalizeHist(grayImage8U, normalized);

        if (normalized.empty()) {
            System.err.println("Erreur : normalized est vide après égalisation de l'histogramme");
            return normalized;
        }

        return normalized;
    }

    private float[] extractEmbedding(Mat image) {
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

    private boolean compareEmbeddings(float[] embedding1, float[] embedding2) {
        if (embedding1.length != embedding2.length) {
            return false;
        }

        double distance = 0.0;
        for (int i = 0; i < embedding1.length; i++) {
            double diff = embedding1[i] - embedding2[i];
            distance += diff * diff;
        }
        distance = Math.sqrt(distance);
        System.out.println("Distance entre les embeddings : " + distance);
        return distance < THRESHOLD;
    }

    private float[] loadEmbedding(String path) throws IOException {
        List<Float> embeddingList = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {
                for (String value : line.trim().split("\\s+")) {
                    embeddingList.add(Float.parseFloat(value));
                }
            }
        }

        float[] embedding = new float[embeddingList.size()];
        for (int i = 0; i < embeddingList.size(); i++) {
            embedding[i] = embeddingList.get(i);
        }
        return embedding;
    }

    private Utilisateur recognizeFace(Mat capturedFace) {
        // Extraire l'embedding de l'image capturée
        float[] capturedEmbedding = extractEmbedding(capturedFace);
        if (capturedEmbedding == null) {
            System.err.println("Échec de l'extraction de l'embedding pour l'image capturée.");
            return null;
        }
        System.out.println("Embedding capturé extrait avec succès.");

        // Récupérer tous les utilisateurs ayant des données faciales
        List<Utilisateur> utilisateurs = utilisateurService.getAllUtilisateurs();
        System.out.println("Nombre d'utilisateurs récupérés : " + utilisateurs.size());
        for (Utilisateur utilisateur : utilisateurs) {
            if (!utilisateur.hasFaceData()) {
                System.out.println("Utilisateur " + utilisateur.getEmail() + " n'a pas de données faciales.");
                continue;
            }

            System.out.println("Vérification de l'utilisateur : " + utilisateur.getEmail());
            String userName;
           // if (utilisateur.getEmail().equals("bilel.khabthani@esprit.tn")) {
               // userName = "BilelKhabthani";
                //System.out.println("userName forcé (règle temporaire) : " + userName);
            //} //else {
                userName = utilisateur.getPrenom() + utilisateur.getNom();
                System.out.println("userName généré : " + userName);
            //}

            String storedEmbeddingsPath = "C:/Users/bilel/Downloads/ProjetPiDev3A39/ProjetPiDev3A39/faces/" + userName + "/embeddings.txt";
            System.out.println("Comparaison avec les embeddings stockés : " + storedEmbeddingsPath);

            File storedEmbeddingsFile = new File(storedEmbeddingsPath);
            if (!storedEmbeddingsFile.exists()) {
                System.out.println("Les embeddings stockés n'existent pas pour cet utilisateur : " + storedEmbeddingsPath);
                continue;
            }

            try {
                // Charger tous les embeddings stockés pour cet utilisateur
                List<float[]> storedEmbeddings = new ArrayList<>();
                try (BufferedReader reader = new BufferedReader(new FileReader(storedEmbeddingsPath))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String[] values = line.trim().split("\\s+");
                        float[] embedding = new float[values.length];
                        for (int i = 0; i < values.length; i++) {
                            embedding[i] = Float.parseFloat(values[i]);
                        }
                        storedEmbeddings.add(embedding);
                    }
                }

                // Comparer avec chaque embedding stocké
                for (float[] storedEmbedding : storedEmbeddings) {
                    if (compareEmbeddings(capturedEmbedding, storedEmbedding)) {
                        System.out.println("Visage reconnu pour l'utilisateur : " + utilisateur.getEmail());
                        SessionManager.setCurrentUser(utilisateur);
                        return utilisateur;
                    }
                }
            } catch (IOException e) {
                System.err.println("Erreur lors de la lecture des embeddings stockés : " + e.getMessage());
            }
        }
        System.out.println("Aucun utilisateur reconnu.");
        return null;
    }

    private Image grabFrame() {
        Mat frame = new Mat();
        if (capture.isOpened()) {
            if (capture.read(frame)) {
                if (!frame.empty()) {
                    MatOfByte buffer = new MatOfByte();
                    Imgcodecs.imencode(".png", frame, buffer);
                    return new Image(new ByteArrayInputStream(buffer.toArray()));
                } else {
                    System.err.println("Frame vide capturé.");
                }
            } else {
                System.err.println("Échec de la lecture du frame depuis la caméra.");
            }
        } else {
            System.err.println("La caméra n'est pas ouverte.");
        }
        return null;
    }

    private void showAlert(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void redirectToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/HomeFront.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) startCameraButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Innova");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger le tableau de bord.");
        }
    }
    @FXML
    private void redirectToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page de connexion.");
        }
    }
}