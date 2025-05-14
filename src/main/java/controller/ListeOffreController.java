package controller;

import entite.Offre;
import javafx.geometry.HPos;
import javafx.scene.Node;
import service.OffreService;
import service.RecommendationService;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class ListeOffreController {

    private static final String PRIMARY_COLOR = "#1e3a8a";
    private static final String SECONDARY_COLOR = "#ef4444";
    private static final String TEXT_COLOR = "#4b5563";
    private static final String CARD_BACKGROUND = "#ffffff";
    private static final int CARD_WIDTH = 350;
    private static final int IMAGE_HEIGHT = 180;
    private static final int OFFERS_PER_ROW = 3;
    private static final Duration CARD_ANIMATION_DELAY = Duration.millis(100);
    private static final Duration CARD_ANIMATION_DURATION = Duration.millis(300);
    private final Set<Integer> recommendedOfferIds = new HashSet<>();

    @FXML private ScrollPane scrollPane;
    @FXML private GridPane offersGrid;
    @FXML private HBox navBar;
    @FXML private Button userButton;
    @FXML private Button cartButton;
    @FXML private Button checkoutButton;
    @FXML private Label cartBadge;
    @FXML private VBox userMenu;
    @FXML private Button editProfileButton;
    @FXML private Button logoutButton;
    @FXML private Button homeButton;

    private final OffreService offreService = new OffreService();
    private final RecommendationService recommendationService = new RecommendationService();
    private int cartItemCount = 0;
    private final Map<Offre, Integer> cartItems = new HashMap<>();
    private Timeline badgeAnimation;
    private int currentUserId = 1;

    @FXML
    public void initialize() {
        configureStyles();
        setupScrollPane();
        setupCartButton();
        setupAnimations();
        loadOffers();
        userMenu.setVisible(false);
        updateCartBadge();
    }

    @FXML
    private void handleHomeButtonAction() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/HomeFront.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) homeButton.getScene().getWindow();
            Scene scene = new Scene(root, 1233, 760);
            stage.setScene(scene);
            stage.setTitle("Home");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la page d'accueil.");
        }
    }

    private void setupAnimations() {
        badgeAnimation = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(cartBadge.scaleXProperty(), 1),
                        new KeyValue(cartBadge.scaleYProperty(), 1)
                ),
                new KeyFrame(Duration.millis(100),
                        new KeyValue(cartBadge.scaleXProperty(), 1.5),
                        new KeyValue(cartBadge.scaleYProperty(), 1.5)
                ),
                new KeyFrame(Duration.millis(200),
                        new KeyValue(cartBadge.scaleXProperty(), 1),
                        new KeyValue(cartBadge.scaleYProperty(), 1)
                )
        );
    }

    private void configureStyles() {
        navBar.getStyleClass().add("nav-bar-container");
        for (Node node : navBar.getChildren()) {
            if (node instanceof Button && !node.equals(userButton)) {
                Button btn = (Button) node;
                btn.getStyleClass().add("nav-button");
                if (btn.getText().equals("Offres")) {
                    btn.getStyleClass().add("active-nav");
                }
            }
        }
    }

    private void setupCartButton() {
        Tooltip tooltip = new Tooltip("Voir votre panier");
        Tooltip.install(cartButton, tooltip);

        cartButton.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), cartButton);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
        });

        cartButton.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), cartButton);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
    }

    private void setupScrollPane() {
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add("scroll-pane");

        offersGrid.setHgap(20);
        offersGrid.setVgap(30);
        offersGrid.setAlignment(Pos.CENTER);
        offersGrid.setStyle("-fx-padding: 20;");
    }

    private void loadOffers() {
        ProgressIndicator loadingIndicator = new ProgressIndicator();
        loadingIndicator.setMaxSize(50, 50);
        offersGrid.add(loadingIndicator, 0, 0);
        GridPane.setColumnSpan(loadingIndicator, OFFERS_PER_ROW);

        PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
        delay.setOnFinished(event -> {
            try {
                String healthStatus = recommendationService.checkHealth();
                boolean useRecommendations = "Service healthy".equals(healthStatus);

                List<Offre> allOffers = offreService.readAllWithSponsor();
                List<Offre> offersToDisplay;

                if (useRecommendations) {
                    List<Offre> recommendedOffers = recommendationService.getRecommendations(currentUserId, 9);
                    recommendedOfferIds.clear();
                    recommendedOfferIds.addAll(recommendedOffers.stream().map(Offre::getId).collect(Collectors.toSet()));

                    offersToDisplay = new ArrayList<>(recommendedOffers);
                    List<Offre> otherOffers = allOffers.stream()
                            .filter(offre -> !recommendedOfferIds.contains(offre.getId()))
                            .sorted(Comparator.comparingDouble(this::getDiscountedPriceValue))
                            .collect(Collectors.toList());
                    offersToDisplay.addAll(otherOffers);
                } else {
                    offersToDisplay = allOffers.stream()
                            .sorted(Comparator.comparingDouble(this::getDiscountedPriceValue))
                            .collect(Collectors.toList());
                }

                offersGrid.getChildren().clear();

                if (offersToDisplay.isEmpty()) {
                    showNoOffersMessage();
                } else {
                    displayOffersInGrid(offersToDisplay);
                }
            } catch (Exception e) {
                e.printStackTrace();
                List<Offre> allOffers = offreService.readAllWithSponsor();
                offersGrid.getChildren().clear();
                recommendedOfferIds.clear();

                if (allOffers == null || allOffers.isEmpty()) {
                    showNoOffersMessage();
                } else {
                    displayOffersInGrid(allOffers);
                }
            }
        });
        delay.play();
    }

    private double getDiscountedPriceValue(Offre offer) {
        if (offer.getPrix() >= 0 && offer.getRemise() >= 0) {
            double discount = offer.getPrix() * (offer.getRemise() / 100.0);
            return offer.getPrix() - discount;
        }
        return offer.getPrix() >= 0 ? offer.getPrix() : Double.MAX_VALUE;
    }

    private void showNoOffersMessage() {
        Label message = new Label("Aucune offre disponible pour le moment");
        message.setStyle("-fx-text-fill: " + PRIMARY_COLOR + "; -fx-font-size: 16px; -fx-font-weight: bold;");

        FadeTransition ft = new FadeTransition(Duration.millis(500), message);
        ft.setFromValue(0);
        ft.setToValue(1);

        offersGrid.add(message, 0, 0);
        ft.play();
    }

    private void displayOffersInGrid(List<Offre> offers) {
        int row = 0;
        int col = 0;
        int delayIndex = 0;

        for (Offre offer : offers) {
            VBox card = createOfferCard(offer);
            GridPane.setHalignment(card, HPos.CENTER);

            FadeTransition ft = new FadeTransition(CARD_ANIMATION_DURATION, card);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.setDelay(CARD_ANIMATION_DELAY.multiply(delayIndex));

            TranslateTransition tt = new TranslateTransition(CARD_ANIMATION_DURATION, card);
            tt.setFromY(20);
            tt.setToY(0);
            tt.setDelay(CARD_ANIMATION_DELAY.multiply(delayIndex));

            ParallelTransition pt = new ParallelTransition(ft, tt);
            pt.play();

            offersGrid.add(card, col, row);
            col = (col + 1) % OFFERS_PER_ROW;
            if (col == 0) row++;
            delayIndex++;
        }

        int numCols = Math.min(offers.size(), OFFERS_PER_ROW);
        offersGrid.setPrefWidth(numCols * (CARD_WIDTH + offersGrid.getHgap()));
    }

    private VBox createOfferCard(Offre offer) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.TOP_CENTER);
        card.getStyleClass().add("offer-card");
        card.setPrefWidth(CARD_WIDTH);
        card.setMaxWidth(CARD_WIDTH);
        card.setOpacity(0);

        if (recommendedOfferIds.contains(offer.getId())) {
            Label recommendedLabel = new Label("RECOMMANDÉ POUR VOUS");
            recommendedLabel.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; "
                    + "-fx-font-weight: bold; -fx-padding: 2 5; -fx-background-radius: 3;");
            card.getChildren().add(recommendedLabel);
        }

        ImageView offerImage = createImageView(offer);
        Label titleLabel = createTitleLabel(offer);
        VBox detailsBox = createDetailsBox(offer);
        Button detailsButton = createDetailsButton(offer);

        card.getChildren().addAll(offerImage, titleLabel, detailsBox, detailsButton);
        setupCardHoverAnimation(card);

        return card;
    }

    private void setupCardHoverAnimation(VBox card) {
        card.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), card);
            st.setToX(1.02);
            st.setToY(1.02);
            st.play();
            card.setStyle("-fx-background-color: #f8fafc; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 0);");
        });

        card.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), card);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
            card.setStyle("-fx-background-color: " + CARD_BACKGROUND + "; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 0);");
        });
    }

    private ImageView createImageView(Offre offer) {
        ImageView imageView = new ImageView();
        imageView.setFitWidth(CARD_WIDTH - 30);
        imageView.setFitHeight(IMAGE_HEIGHT);
        imageView.setPreserveRatio(false);
        imageView.getStyleClass().add("offer-image");

        try {
            if (offer.getImage() != null && !offer.getImage().isEmpty()) {
                File file = new File(offer.getImage());
                if (file.exists()) {
                    imageView.setImage(new Image(file.toURI().toString()));
                    return imageView;
                }
            }
            Image placeholder = new Image(getClass().getResourceAsStream("/images/placeholder.png"));
            imageView.setImage(placeholder);
        } catch (Exception e) {
            imageView.setStyle("-fx-background-color: #e0e0e0; -fx-background-radius: 10;");
        }

        return imageView;
    }

    private Label createTitleLabel(Offre offer) {
        Label label = new Label(offer.getTitre() != null ? offer.getTitre().toUpperCase() : "N/A");
        label.getStyleClass().add("offer-title");
        label.setWrapText(true);
        label.setMaxWidth(CARD_WIDTH - 30);
        label.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: " + PRIMARY_COLOR + ";");
        return label;
    }

    private VBox createDetailsBox(Offre offer) {
        VBox detailsBox = new VBox(8);
        detailsBox.setAlignment(Pos.TOP_LEFT);
        detailsBox.setStyle("-fx-padding: 0 15;");

        addDetailRow(detailsBox, "Date de début:", offer.getDateDebut());
        addDetailRow(detailsBox, "Date de fin:", offer.getDateFin());
        String discountedPrice = calculateDiscountedPrice(offer);
        addDetailRow(detailsBox, "Prix:", offer.getPrix() >= 0 ? offer.getPrix() + " TND" : "N/A");
        addDetailRow(detailsBox, "Remise:", offer.getRemise() >= 0 ? offer.getRemise() + "%" : "N/A");
        addDetailRow(detailsBox, "Prix remisé:", discountedPrice);
        addDetailRow(detailsBox, "Sponsor:", offer.getSponsorNom());

        return detailsBox;
    }

    private void addDetailRow(VBox container, String label, Object value) {
        HBox row = new HBox(5);
        row.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label(label);
        nameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " + TEXT_COLOR + ";");

        Label valueLabel = new Label(value != null ? value.toString() : "N/A");
        valueLabel.setStyle("-fx-text-fill: " + TEXT_COLOR + ";");

        row.getChildren().addAll(nameLabel, valueLabel);
        container.getChildren().add(row);
    }

    private String calculateDiscountedPrice(Offre offer) {
        if (offer.getPrix() >= 0 && offer.getRemise() >= 0) {
            double discount = offer.getPrix() * (offer.getRemise() / 100.0);
            double discountedPrice = offer.getPrix() - discount;
            return String.format("%.2f TND", discountedPrice);
        }
        return "N/A";
    }

    private Button createDetailsButton(Offre offer) {
        Button button = new Button();
        button.getStyleClass().add("details-button");
        button.setOnAction(e -> {
            try {
                recommendationService.logInteraction(currentUserId, offer.getId(), "add_to_cart");

                cartItemCount++;
                cartItems.put(offer, cartItems.getOrDefault(offer, 0) + 1);
                updateCartBadge();

                showAddToCartConfirmation(button);
            } catch (Exception ex) {
                cartItemCount++;
                cartItems.put(offer, cartItems.getOrDefault(offer, 0) + 1);
                updateCartBadge();
                showAddToCartConfirmation(button);
            }
        });

        Label plusIcon = new Label("+");
        plusIcon.setStyle("-fx-font-size: 20px; -fx-text-fill: white;");
        button.setGraphic(plusIcon);

        return button;
    }

    private void showAddToCartConfirmation(Button button) {
        Label confirmation = new Label("✓ Ajouté");
        confirmation.getStyleClass().add("confirmation-label");
        confirmation.setTranslateY(-20);

        VBox card = (VBox) button.getParent();
        card.getChildren().add(confirmation);

        FadeTransition ft = new FadeTransition(Duration.millis(1000), confirmation);
        ft.setFromValue(1);
        ft.setToValue(0);

        TranslateTransition tt = new TranslateTransition(Duration.millis(1000), confirmation);
        tt.setFromY(-20);
        tt.setToY(-40);

        ParallelTransition pt = new ParallelTransition(ft, tt);
        pt.setOnFinished(event -> card.getChildren().remove(confirmation));
        pt.play();
    }

    private void updateCartBadge() {
        if (cartBadge != null) {
            cartBadge.setText(String.valueOf(cartItemCount));
            badgeAnimation.play();
        }
    }

    @FXML
    private void handleUserButtonAction() {
        FadeTransition ft = new FadeTransition(Duration.millis(200), userMenu);
        if (userMenu.isVisible()) {
            ft.setFromValue(1);
            ft.setToValue(0);
            ft.setOnFinished(e -> userMenu.setVisible(false));
        } else {
            userMenu.setVisible(true);
            ft.setFromValue(0);
            ft.setToValue(1);
        }
        ft.play();
    }

    @FXML
    private void handleCartButtonAction() {
        showCheckoutDialog();
    }

    @FXML
    private void handleCheckoutButtonAction() {
        showCheckoutDialog();
    }

    private void showCheckoutDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Votre Panier");

        DialogPane dialogPane = new DialogPane();
        dialogPane.getStyleClass().add("checkout-dynamic-dialog");

        VBox content = new VBox(20);
        content.setAlignment(Pos.CENTER);
        content.setStyle("-fx-padding: 20;");

        Label headerLabel = new Label("Résumé de votre panier");
        headerLabel.getStyleClass().add("checkout-header");

        ScrollPane itemsScroll = new ScrollPane();
        itemsScroll.setFitToWidth(true);
        itemsScroll.setPrefHeight(200);
        itemsScroll.getStyleClass().add("checkout-items-scroll");

        VBox itemsList = new VBox(5);
        itemsScroll.setContent(itemsList);

        Label totalItemsLabel = new Label();
        totalItemsLabel.getStyleClass().add("checkout-total-label");

        Label totalPriceLabel = new Label();
        totalPriceLabel.getStyleClass().add("checkout-total-price");

        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button clearButton = new Button("Vider le panier");
        clearButton.getStyleClass().add("checkout-clear-button");
        clearButton.setOnAction(e -> {
            cartItems.clear();
            cartItemCount = 0;
            updateCartBadge();
            updateDialogContent(itemsList, totalItemsLabel, totalPriceLabel);
        });

        Button proceedButton = new Button("Passer à la caisse");
        proceedButton.getStyleClass().add("checkout-proceed-button");
        proceedButton.setOnAction(e -> {
            if (cartItems.isEmpty()) {
                showAlert("Erreur", "Votre panier est vide. Veuillez ajouter des offres avant de passer à la caisse.");
            } else {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/Commande.fxml"));
                    Parent root = loader.load();

                    CommandeController commandeController = loader.getController();
                    commandeController.setCartItems(new HashMap<>(cartItems));

                    Stage stage = new Stage();
                    stage.setTitle("Commande");
                    Scene scene = new Scene(root, 1233, 760);
                    stage.setScene(scene);
                    stage.initModality(Modality.APPLICATION_MODAL);

                    stage.setOnHidden(event -> {
                        cartItems.clear();
                        cartItemCount = 0;
                        updateCartBadge();
                        dialog.close();
                    });

                    stage.show();
                    dialog.close();
                } catch (IOException ex) {
                    ex.printStackTrace();
                    showAlert("Erreur", "Erreur lors du chargement de la page de commande.");
                }
            }
        });

        buttonBox.getChildren().addAll(clearButton, proceedButton);
        content.getChildren().addAll(headerLabel, itemsScroll, totalItemsLabel, totalPriceLabel, buttonBox);
        dialogPane.setContent(content);

        updateDialogContent(itemsList, totalItemsLabel, totalPriceLabel);

        ButtonType closeButtonType = new ButtonType("Fermer", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialogPane.getButtonTypes().add(closeButtonType);

        dialog.setDialogPane(dialogPane);
        dialog.showAndWait();
    }

    private void updateDialogContent(VBox itemsList, Label totalItemsLabel, Label totalPriceLabel) {
        itemsList.getChildren().clear();

        HBox headerRow = new HBox(10);
        headerRow.getStyleClass().add("checkout-item-header");
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label headerTitle = new Label("Offre");
        headerTitle.getStyleClass().add("checkout-header-label");
        headerTitle.setPrefWidth(150);

        Label headerQuantity = new Label("Quantité");
        headerQuantity.getStyleClass().add("checkout-header-label");
        headerQuantity.setPrefWidth(80);

        Label headerPrice = new Label("Prix");
        headerPrice.getStyleClass().add("checkout-header-label");
        headerPrice.setPrefWidth(100);

        Label headerAction = new Label("Action");
        headerAction.getStyleClass().add("checkout-header-label");
        headerAction.setPrefWidth(60);

        headerRow.getChildren().addAll(headerTitle, headerQuantity, headerPrice, headerAction);
        itemsList.getChildren().add(headerRow);

        if (cartItems.isEmpty()) {
            Label emptyLabel = new Label("Votre panier est vide.");
            emptyLabel.getStyleClass().add("checkout-empty-label");
            itemsList.getChildren().add(emptyLabel);
        } else {
            int index = 0;
            for (Map.Entry<Offre, Integer> entry : cartItems.entrySet()) {
                Offre offer = entry.getKey();
                int quantity = entry.getValue();
                HBox itemRow = new HBox(10);
                itemRow.setAlignment(Pos.CENTER_LEFT);
                itemRow.getStyleClass().add("checkout-item-row");
                if (index % 2 == 0) {
                    itemRow.getStyleClass().add("checkout-item-row-even");
                }

                Label titleLabel = new Label(offer.getTitre());
                titleLabel.getStyleClass().add("checkout-item-title");
                titleLabel.setPrefWidth(150);
                titleLabel.setWrapText(true);

                Label quantityLabel = new Label("x" + quantity);
                quantityLabel.getStyleClass().add("checkout-item-quantity");
                quantityLabel.setPrefWidth(80);

                Label priceLabel = new Label(calculateDiscountedPrice(offer));
                priceLabel.getStyleClass().add("checkout-item-price");
                priceLabel.setPrefWidth(100);

                Button decreaseButton = new Button("-");
                decreaseButton.getStyleClass().add("checkout-decrease-button");
                decreaseButton.setOnAction(e -> {
                    int currentQuantity = cartItems.get(offer);
                    if (currentQuantity > 1) {
                        cartItems.put(offer, currentQuantity - 1);
                    } else {
                        cartItems.remove(offer);
                    }
                    cartItemCount--;
                    updateCartBadge();
                    updateDialogContent(itemsList, totalItemsLabel, totalPriceLabel);
                });

                itemRow.getChildren().addAll(titleLabel, quantityLabel, priceLabel, decreaseButton);
                itemsList.getChildren().add(itemRow);
                index++;
            }
        }

        totalItemsLabel.setText("Total des articles: " + cartItemCount);

        double totalPrice = 0.0;
        for (Map.Entry<Offre, Integer> entry : cartItems.entrySet()) {
            Offre offer = entry.getKey();
            int quantity = entry.getValue();
            double price = getDiscountedPriceValue(offer);
            totalPrice += price * quantity;
        }
        totalPriceLabel.setText("Prix total des offres: " + String.format("%.2f TND", totalPrice));
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleEditProfileAction() {
        System.out.println("Modifier profil cliqué");
    }

    @FXML
    private void handleLogoutAction() {
        System.out.println("Déconnexion cliquée");
    }
}