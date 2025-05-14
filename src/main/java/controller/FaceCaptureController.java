package controller;

import entite.Utilisateur;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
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

public class FaceCaptureController {

    @FXML private ImageView cameraFeed;
    @FXML private Button startCameraButton;
    @FXML private Button captureFaceButton;
    @FXML private Button backButton;
    @FXML private Label lblInstructions;
    @FXML private Label counterLabel;

    private VideoCapture capture;
    private CascadeClassifier faceCascade;
    private Net mobileFaceNet; // Ajout du modèle MobileFaceNet
    private boolean cameraActive = false;
    private Thread cameraThread;
    private int captureCount = 0;
    private Utilisateur newUser;
    private String email;
    private final UtilisateurService utilisateurService = new UtilisateurService();
    private static final int TOTAL_IMAGES = 5;
    private static final String MODEL_PATH = "C:/Users/Dhia/Downloads/InnovaHealth-integra_u-o/InnovaHealth-integra_u-o/models/MobileFaceNet.onnx";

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

    public void setEmail(String email) {
        this.email = email;
        System.out.println("Recherche de l'utilisateur avec l'email : " + email);
        newUser = utilisateurService.getUtilisateurByEmail(email);
        if (newUser == null) {
            System.err.println("Utilisateur non trouvé pour l'email : " + email);
            showAlert("Erreur", "Utilisateur non trouvé avec l'email : " + email);
            redirectToSignup();
        } else {
            System.out.println("Utilisateur trouvé : " + newUser.getPrenom() + " " + newUser.getNom());
            lblInstructions.setText("Bienvenue, " + newUser.getPrenom() + " ! Veuillez capturer 5 images de votre visage pour activer la reconnaissance faciale.");
            startCameraButton.setDisable(false);
            captureFaceButton.setDisable(true);
            cameraFeed.setDisable(false);
            updateCounterLabel();
        }
    }

    @FXML
    public void initialize() {
        try {
            System.out.println("Version d'OpenCV : " + Core.getVersionString());
        } catch (UnsatisfiedLinkError e) {
            System.err.println("Erreur : Bibliothèque native OpenCV non chargée : " + e.getMessage());
            showAlert("Erreur", "Impossible de charger la bibliothèque OpenCV. Veuillez contacter l'administrateur.");
            redirectToSignup();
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
            redirectToSignup();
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
            redirectToSignup();
            return;
        }
        if (!faceCascade.load(cascadePath)) {
            System.err.println("Erreur : Impossible de charger le classificateur Haar à " + cascadePath);
            showAlert("Erreur", "Impossible de charger le classificateur Haar. Veuillez contacter l'administrateur.");
            redirectToSignup();
            return;
        }

        startCameraButton.setDisable(true);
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
                for (int i = 0; i < 3; i++) {
                    System.out.println("Trying backend: " + backend + ", index: " + i);
                    try {
                        if (capture.open(i, backend)) {
                            cameraIndex = i;
                            cameraOpened = true;
                            System.out.println("Camera opened at index: " + i + ", backend: " + backend);
                            break;
                        }
                    } catch (Exception e) {
                        System.err.println("Failed to open camera at index " + i + ", backend " + backend + ": " + e.getMessage());
                        e.printStackTrace();
                    }
                }
                if (cameraOpened) break;
            }

            if (!cameraOpened) {
                System.err.println("Erreur : Impossible d'ouvrir une caméra.");
                showAlert("Erreur", "Impossible d'ouvrir une caméra. Vérifiez que la caméra est connectée et que les pilotes sont à jour.");
                return;
            }

            cameraActive = true;
            startCameraButton.setText("Arrêter la caméra");
            captureFaceButton.setDisable(false);
            cameraThread = new Thread(() -> {
                while (cameraActive) {
                    try {
                        Image image = grabFrame();
                        if (image != null) {
                            Platform.runLater(() -> cameraFeed.setImage(image));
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
    private Image mat2Image(Mat frame) {
        MatOfByte buffer = new MatOfByte();
        Imgcodecs.imencode(".png", frame, buffer);
        return new Image(new ByteArrayInputStream(buffer.toArray()));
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
        if (newUser == null) {
            System.err.println("Erreur : Utilisateur non défini dans FaceCaptureController.");
            showAlert("Erreur", "Utilisateur non défini. Veuillez réessayer depuis le début.");
            redirectToSignup();
            return;
        }

        Platform.runLater(() -> captureFaceButton.setDisable(true));

        new Thread(() -> {
            String userName = newUser.getPrenom() + newUser.getNom();
            File userDir = new File("faces/" + userName);
            if (!userDir.exists() && !userDir.mkdirs()) {
                Platform.runLater(() -> {
                    showAlert("Erreur", "Impossible de créer le dossier pour les images : " + userDir.getAbsolutePath());
                    captureFaceButton.setDisable(false);
                });
                return;
            }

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
                        captureCount++;
                        String imagePath = "faces/" + userName + "/" + captureCount + ".jpg";
                        if (Imgcodecs.imwrite(imagePath, faceROI)) {
                            System.out.println("Image " + captureCount + " enregistrée pour " + userName);
                            Platform.runLater(() -> {
                                updateCounterLabel();
                                showAlert("Succès", "Image " + captureCount + " capturée avec succès !");
                            });

                            if (captureCount >= TOTAL_IMAGES) {
                                newUser.setHasFaceData(true);
                                utilisateurService.update(newUser);
                                SessionManager.setCurrentUser(newUser);
                                stopCamera();
                                // Générer les embeddings
                                try {
                                    generateEmbeddings(userName);
                                    Platform.runLater(() -> {
                                        startCameraButton.setDisable(true);
                                        captureFaceButton.setDisable(true);
                                        showAlert("Succès", "Visage enregistré et embeddings générés avec succès ! Redirection vers la connexion.");
                                        redirectToLogin();
                                    });
                                } catch (Exception e) {
                                    Platform.runLater(() -> {
                                        showAlert("Erreur", "Erreur lors de la génération des embeddings : " + e.getMessage());
                                        redirectToSignup();
                                    });
                                }
                            } else {
                                Platform.runLater(() -> captureFaceButton.setDisable(false));
                            }
                        } else {
                            Platform.runLater(() -> {
                                showAlert("Erreur", "Impossible d'enregistrer l'image à : " + imagePath);
                                captureFaceButton.setDisable(false);
                            });
                        }
                    } else {
                        Platform.runLater(() -> {
                            showAlert("Aucun Visage Détecté", "Aucun visage détecté. Veuillez réessayer.");
                            captureFaceButton.setDisable(false);
                        });
                    }
                } else {
                    Platform.runLater(() -> {
                        showAlert("Aucun Visage Détecté", "Aucun visage détecté. Veuillez réessayer.");
                        captureFaceButton.setDisable(false);
                    });
                }
            } else {
                Platform.runLater(() -> {
                    showAlert("Erreur", "Impossible de lire l'image depuis la caméra.");
                    captureFaceButton.setDisable(false);
                });
            }
        }).start();
    }

    private void generateEmbeddings(String userName) throws IOException {
        String userFolder = "faces/" + userName;
        List<float[]> embeddingsList = new ArrayList<>();

        // Parcourir les images 1.jpg à 5.jpg
        for (int i = 1; i <= TOTAL_IMAGES; i++) {
            String imagePath = userFolder + "/" + i + ".jpg";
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
            String embeddingsPath = userFolder + "/embeddings.txt";
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(embeddingsPath))) {
                for (float[] embedding : embeddingsList) {
                    for (float value : embedding) {
                        writer.write(value + " ");
                    }
                    writer.newLine();
                }
                System.out.println("Embeddings sauvegardés pour " + userName + " dans " + embeddingsPath);
            } catch (IOException e) {
                throw new IOException("Erreur lors de la sauvegarde des embeddings : " + e.getMessage());
            }
        } else {
            throw new IOException("Aucun embedding généré pour l'utilisateur : " + userName);
        }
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

        Mat grayImage8U = new Mat();
        grayImage.convertTo(grayImage8U, CvType.CV_8U);

        Mat normalized = new Mat();
        Imgproc.equalizeHist(grayImage8U, normalized);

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

    private Image grabFrame() {
        Mat frame = new Mat();
        if (capture.isOpened() && capture.read(frame) && !frame.empty()) {
            MatOfByte buffer = new MatOfByte();
            Imgcodecs.imencode(".png", frame, buffer);
            return new Image(new ByteArrayInputStream(buffer.toArray()));
        }
        return null;
    }

    private void updateCounterLabel() {
        counterLabel.setText("Image " + captureCount + "/" + TOTAL_IMAGES);
    }

    private void showAlert(String titre, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(titre);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    private void redirectToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) startCameraButton.getScene().getWindow();
            stage.setMaximized(true);
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page de connexion.");
        }
    }

    @FXML
    private void redirectToSignup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/signup.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) startCameraButton.getScene().getWindow();
            stage.setMaximized(true);
            stage.setScene(new Scene(root));
            stage.setTitle("Inscription");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page d'inscription.");
        }
    }
}