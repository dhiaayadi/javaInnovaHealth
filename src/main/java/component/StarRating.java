package component;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

import java.util.function.Consumer;

public class StarRating extends HBox {
    private final ImageView[] stars = new ImageView[5];
    private float currentRating = 0;
    private Consumer<Integer> onRatingSelected;

    private final String filledStar = getClass().getResource("/star_filled.png").toExternalForm();
    private final String emptyStar = getClass().getResource("/star_empty.png").toExternalForm();

    public StarRating(float initialRating, boolean editable) {
        setSpacing(5);
        setMouseTransparent(!editable);

        for (int i = 0; i < 5; i++) {
            ImageView star = new ImageView();
            star.setFitWidth(24);
            star.setFitHeight(24);

            final int index = i;
            if (editable) {
                star.setOnMouseClicked((MouseEvent e) -> {
                    setRating(index + 1);
                    if (onRatingSelected != null) {
                        onRatingSelected.accept(index + 1);
                    }
                });

                star.setOnMouseEntered(e -> previewRating(index + 1));
                star.setOnMouseExited(e -> setRating(currentRating));
            }

            stars[i] = star;
            getChildren().add(star);
        }

        setRating(initialRating);
    }

    public void setRating(float rating) {
        this.currentRating = rating;
        for (int i = 0; i < 5; i++) {
            stars[i].setImage(new Image(i < Math.round(rating) ? filledStar : emptyStar));
        }
    }

    private void previewRating(int preview) {
        for (int i = 0; i < 5; i++) {
            stars[i].setImage(new Image(i < preview ? filledStar : emptyStar));
        }
    }

    public void setOnRatingSelected(Consumer<Integer> listener) {
        this.onRatingSelected = listener;
    }
}
