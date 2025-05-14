package controller;

import entite.Utilisateur;
import javafx.animation.FadeTransition;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.util.Duration;
import service.UtilisateurService;
import util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import javafx.stage.Stage;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Random;
import java.util.ResourceBundle;
import javafx.embed.swing.SwingFXUtils;
// Importation pour SwingFXUtils


public class LoginController implements Initializable {
    @FXML private AnchorPane rootPane;
    @FXML private TextField txtCaptcha;
    @FXML private ImageView captchaImage;
    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPassword;
    @FXML private ImageView logoImage;
    private UtilisateurService utilisateurService = new UtilisateurService();
    @FXML private Button btnLogin;
    @FXML private Hyperlink forgotPasswordButton;
    @FXML private Hyperlink inscButton;
    private String captchaText; // Stocke le texte du captcha généré

    private final UtilisateurService service = new UtilisateurService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        generateCaptcha();
        // Maximiser la fenêtre
        rootPane.setPrefWidth(javafx.stage.Screen.getPrimary().getBounds().getWidth());
        rootPane.setPrefHeight(javafx.stage.Screen.getPrimary().getBounds().getHeight());
        // Animation de fade-in pour le logo
        FadeTransition fadeTransition = new FadeTransition(Duration.millis(2000), logoImage);
        fadeTransition.setFromValue(0.0);
        fadeTransition.setToValue(1.0);
        fadeTransition.setCycleCount(1);
        fadeTransition.setAutoReverse(false);
        fadeTransition.play();
    }

    @FXML
    private void handleLogin() {
        try{
            if (!verifyCaptcha()) {
                showAlert("Erreur", "Vérification du captcha échouée. Veuillez entrer le texte correct.");
                return;
            }
        String email = txtEmail.getText().trim();
        String password = txtPassword.getText().trim();
            // Vérifier si l'utilisateur est bloqué ou inactif avant de tenter la connexion
            String checkStatusQuery = "SELECT is_blocked, is_active FROM utilisateur WHERE email = ?";
            try (Connection conn = utilisateurService.getDataSource().getCnx();
                 PreparedStatement stmt = conn.prepareStatement(checkStatusQuery)) {
                stmt.setString(1, email);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    boolean isBlocked = rs.getBoolean("is_blocked");
                    boolean isActive = rs.getBoolean("is_active");
                    if (isBlocked) {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("Erreur de connexion");
                        alert.setHeaderText(null);
                        alert.setContentText("Votre compte est bloqué. Veuillez contacter l'administrateur.");
                        alert.showAndWait();
                        return;
                    }
                    if (!isActive) {
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("Erreur de connexion");
                        alert.setHeaderText(null);
                        alert.setContentText("Votre compte est inactif. Veuillez contacter l'administrateur.");
                        alert.showAndWait();
                        return;
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Erreur");
                alert.setHeaderText(null);
                alert.setContentText("Une erreur s'est produite lors de la vérification du statut : " + e.getMessage());
                alert.showAndWait();
                return;
            }

        if (email.isEmpty() || password.isEmpty()) {
            showAlert("Erreur", "Veuillez entrer un email et un mot de passe.");
            return;
        }

        // Vérifier les identifiants
        Utilisateur utilisateur = utilisateurService.login(email, password);
        if (utilisateur!= null) {


            // Récupérer le type d'utilisateur
            String userType = utilisateurService.getUserType(email);
            if (userType == null) {
                showAlert("Erreur", "Utilisateur non trouvé ou type non défini.");
                return;
            }

            try {
                // Rediriger en fonction du type d'utilisateur
                if (userType.equals("admin")) {
                    SessionManager.setCurrentUser(utilisateur);
                    // Rediriger vers le back-office pour les admins
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/main_dashboard.fxml"));
                    Parent root = loader.load();
                    Stage stage = (Stage) txtEmail.getScene().getWindow();
                    stage.setScene(new Scene(root));
                    stage.setTitle("Administration");
                } else if (userType.equals("patient")) {
                    // Vérifier si le compte est vérifié
                    if (!utilisateur.isVerified()) {
                        showAlert("Erreur", "Votre compte n'est pas encore vérifié. Veuillez vérifier votre email pour activer votre compte.");
                        goToVerify();
                        return;
                    }
                    SessionManager.setCurrentUser(utilisateur);
                    // Rediriger vers une page utilisateur standard pour les non-admins
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/HomeFront.fxml"));
                    Parent root = loader.load();
                    Stage stage = (Stage) txtEmail.getScene().getWindow();
                    stage.setScene(new Scene(root));
                    stage.setTitle("Bienvenue");
                }
                else {
                    // Vérifier si le compte est vérifié
                    if (!utilisateur.isVerified()) {
                        showAlert("Erreur", "Votre compte n'est pas encore vérifié. Veuillez vérifier votre email pour activer votre compte.");
                        goToVerify();
                        return;
                    }
                    SessionManager.setCurrentUser(utilisateur);
                    // Rediriger vers une page utilisateur standard pour les non-admins
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/homepage.fxml"));
                    Parent root = loader.load();
                    Stage stage = (Stage) txtEmail.getScene().getWindow();
                    stage.setScene(new Scene(root));
                    stage.setTitle("Bienvenue");
                }
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Erreur", "Impossible de charger la page suivante.");
            }
        } else {
            showAlert("Erreur", "Email ou mot de passe incorrect.");
        }
    } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText("Une erreur s'est produite lors de la connexion : " + e.getMessage());
            alert.showAndWait();
        }
    }
    @FXML
    private void loginWithFace() {
        if (!verifyCaptcha()) {
            showAlert("Erreur", "Vérification du captcha échouée. Veuillez entrer le texte correct.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/face_login.fxml"));
            Parent root = loader.load();
            FaceLoginController controller = loader.getController();
            Stage stage = (Stage) txtEmail.getScene().getWindow();
            stage.setMaximized(true);
            stage.setScene(new Scene(root));
            stage.setTitle("Connexion par Reconnaissance Faciale");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page de connexion par reconnaissance faciale.");
        }
    }
    @FXML
    private void goToVerify() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/verify.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) txtEmail.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Vérification du compte");
            stage.setMaximized(true);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page de vérification.");
        }
    }
    @FXML
    private void goTosign() {
        try {
            // Charger la vue forgot-password-view.fxml
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/signup.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Inscription");
            stage.setMaximized(true); // Maximiser la fenêtre
            stage.show();

            // Fermer la fenêtre de connexion si nécessaire
            Stage loginStage = (Stage) inscButton.getScene().getWindow();
            loginStage.close();
        } catch (Exception e) {
            e.printStackTrace();
            // Afficher un message d'erreur à l'utilisateur
            showAlert("Erreur", "Impossible de charger la page de réinitialisation.");
        }

    }

    @FXML
    private void handleForgotPassword() {
        try {
            // Charger la vue forgot-password-view.fxml
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/forgot_password.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Réinitialiser le mot de passe");
            stage.show();

            // Fermer la fenêtre de connexion si nécessaire
            Stage loginStage = (Stage) forgotPasswordButton.getScene().getWindow();
            loginStage.close();
        } catch (Exception e) {
            e.printStackTrace();
            // Afficher un message d'erreur à l'utilisateur
            showAlert("Erreur", "Impossible de charger la page de réinitialisation.");
        }

    }
    @FXML
    private void refreshCaptcha() {
        generateCaptcha();
    }
    private void generateCaptcha() {
        // Générer un texte aléatoire pour le captcha
        captchaText = generateRandomText(6); // 6 caractères

        // Créer une image captcha avec du texte
        BufferedImage captchaBufferedImage = new BufferedImage(150, 50, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = captchaBufferedImage.createGraphics();

        // Arrière-plan
        g2d.setColor(new Color(245, 247, 250)); // Gris clair (couleur de stylefront.css)
        g2d.fillRect(0, 0, 150, 50);

        // Ajouter du bruit (lignes aléatoires)
        g2d.setColor(new Color(74, 144, 226, 100)); // Bleu clair semi-transparent
        Random random = new Random();
        for (int i = 0; i < 10; i++) {
            int x1 = random.nextInt(150);
            int y1 = random.nextInt(50);
            int x2 = random.nextInt(150);
            int y2 = random.nextInt(50);
            g2d.drawLine(x1, y1, x2, y2);
        }

        // Dessiner le texte avec une police distordue
        g2d.setColor(new Color(51, 51, 51)); // Gris foncé (form-title)
        Font font = new Font("Arial", Font.BOLD, 24);
        g2d.setFont(font);

        // Appliquer une transformation pour distordre le texte
        for (int i = 0; i < captchaText.length(); i++) {
            AffineTransform original = g2d.getTransform();
            g2d.translate(20 + i * 20, 35);
            g2d.shear(random.nextDouble() * 0.2 - 0.1, random.nextDouble() * 0.2 - 0.1);
            g2d.drawString(String.valueOf(captchaText.charAt(i)), 0, 0);
            g2d.setTransform(original);
        }

        g2d.dispose();

        // Convertir BufferedImage en Image JavaFX avec SwingFXUtils
        javafx.scene.image.Image captchaFxImage = SwingFXUtils.toFXImage(captchaBufferedImage, null);
        captchaImage.setImage(captchaFxImage); // Correct : captchaFxImage est une javafx.scene.image.Image

        // Effacer le champ de saisie
        txtCaptcha.clear();
    }
    private String generateRandomText(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private boolean verifyCaptcha() {
        String userInput = txtCaptcha.getText().trim();
        return userInput.equalsIgnoreCase(captchaText);
    }
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
