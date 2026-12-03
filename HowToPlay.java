package kitchenpanicmainpage;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.io.InputStream;

public class HowToPlay {

    public Scene createScene(Stage stage, Scene previousScene) {

        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(30));

        // ==================== BACKGROUND ====================

        // TODO [VISUALS]: Replace the temporary background
        // with the final How to Play background.
        // Follow the original Kitchen Panic design board.
        // Suggested path: /images/howToPlayBackground.png

      

pane.setStyle(
        "-fx-background-color: transparent;" +
        "-fx-border-color: #8B542B;" +
        "-fx-border-width: 5;"
);


        // ==================== TITLE ====================

        Label title = new Label("HOW TO PLAY");

        title.setFont(
                Font.font("Verdana", FontWeight.BOLD, 32)
        );

        title.setPrefSize(650, 65);
        title.setAlignment(Pos.CENTER);

        // TODO [VISUALS]: Replace temporary title styling
        // with the final green and gold title banner.
        // Suggested path: /images/howToPlayBanner.png

        title.setStyle(
                "-fx-background-color: #35451F;" +
                "-fx-text-fill: #FFDDA1;" +
                "-fx-border-color: #C89542;" +
                "-fx-border-width: 3;" +
                "-fx-background-radius: 8;" +
                "-fx-border-radius: 8;"
        );

        pane.setTop(title);
        BorderPane.setAlignment(title, Pos.CENTER);

        // ==================== INSTRUCTION CARDS ====================

        VBox step1 = createCard(
                "1. Take Orders",
                "Select a customer and check which dish "
                + "they have requested.",
                "/01_characters/little_boy/little_boy_front.png",
                "ORDER"
        );

        VBox step2 = createCard(
                "2. Select Ingredients",
                "Click ingredients to add them to your bowl. "
                + "Click one again to put it back. Nothing is wasted!",
                "/04_ingredients/stickers/rice.png",
                "INGREDIENTS"
        );

        VBox step3 = createCard(
                "3. Cook Your Dish",
                "Press Cook and wait. Serve it quickly: "
                + "cooked food spoils if it waits too long!",
                "/06_cookware_and_tools/cooking_states/pot_rice.png",
                "COOK"
        );

        VBox step4 = createCard(
                "4. Serve Customers",
                "Press Serve to deliver the dish. Correct orders "
                + "earn 100+ points, with bonuses for speed and streaks.",
                "/03_dishes/kabsa/kabsa_plate_top.png",
                "SERVE"
        );

        VBox step5 = createCard(
                "5. Watch the Time",
                "Serve customers before their patience "
                + "runs out. Complete your target before "
                + "the level timer ends.",
                "/07_ui/coins_score/stopwatch.png",
                "TIMER"
        );

        VBox step6 = createCard(
                "6. Lives & Food Waste",
                "Wrong dishes and guests who leave cost a life. "
                + "Wasted food fills the waste meter: keep it low!",
                "/07_ui/hearts_stars/heart_full.png",
                "♥ ♥ ♥"
        );

        // ==================== CARD LAYOUT ====================

        GridPane instructions = new GridPane();

        instructions.setHgap(20);
        instructions.setVgap(20);
        instructions.setAlignment(Pos.CENTER);

        // First row
        instructions.add(step1, 0, 0);
        instructions.add(step2, 1, 0);
        instructions.add(step3, 2, 0);

        // Second row
        instructions.add(step4, 0, 1);
        instructions.add(step5, 1, 1);
        instructions.add(step6, 2, 1);

        // TODO [VISUALS]: Adjust card positions and spacing
        // to match the final How to Play screen.
        // Keep all six gameplay instructions visible.

        // ==================== EXTRA INSTRUCTIONS ====================

        Label tip = new Label(
                "Tip: Use Pause whenever you need a break!"
        );

        tip.setFont(
                Font.font("Verdana", FontWeight.BOLD, 17)
        );

        tip.setStyle("-fx-text-fill: #59371D;");

        // TODO [VISUALS]: Add a decorative tip banner
        // or a small chef illustration beside this message.

        VBox center = new VBox(20);

        center.setAlignment(Pos.CENTER);

        center.getChildren().addAll(
                instructions,
                tip
        );

        pane.setCenter(center);

        // ==================== BACK BUTTON ====================

        Button back = new Button("←");

        back.setPrefSize(75, 45);

        // TODO [VISUALS]: Replace temporary button styling
        // with the shared wooden back button asset.
        // Suggested path: /images/backButton.png
        // Position: bottom-left corner.

        back.setStyle(
                "-fx-background-color: #92471E;" +
                "-fx-text-fill: #FFDDA1;" +
                "-fx-font-size: 24;" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: #C89542;" +
                "-fx-border-width: 3;" +
                "-fx-background-radius: 8;" +
                "-fx-border-radius: 8;"
        );
        InputStream btnStream = Assets.stream(
        "/07_ui/buttons/button_brown_small.png");
if (btnStream != null) {
    ImageView btnImg = new ImageView(new Image(btnStream));
    btnImg.setFitWidth(90);
    btnImg.setPreserveRatio(true);
    back.setGraphic(btnImg);
    back.setContentDisplay(javafx.scene.control.ContentDisplay.CENTER);
    back.setStyle("-fx-background-color: transparent;" +
                  "-fx-text-fill: #FFDDA1;" +
                  "-fx-font-size: 24;" +
                  "-fx-font-weight: bold;");
}

// TODO [INTEGRATION]: previousScene must refer     // line 187, stays as is
// to the actual main menu scene.

back.setOnAction(e -> stage.setScene(previousScene));
;

        HBox bottom = new HBox(back);

        bottom.setAlignment(Pos.CENTER_LEFT);

        pane.setBottom(bottom);

       

ImageView background = new ImageView();
InputStream bgStream = Assets.stream(
        "/02_background_and_logo/restaurant_background.png");
if (bgStream != null) {
    background.setImage(new Image(bgStream));
}
background.setFitWidth(1200);
background.setFitHeight(800);

StackPane root = new StackPane(background, pane);
root.setStyle("-fx-background-color: #F1D5AA;");
return new Scene(root, 1200, 800);

    }

    // ==================== CREATE INSTRUCTION CARD ====================

    private VBox createCard(String heading,
                            String description,
                            String imagePath,
                            String placeholderText) {

        VBox card = new VBox(10);

        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(15));
        card.setPrefSize(300, 235);

        // TODO [VISUALS]: Replace temporary card styling
        // with the final parchment instruction card design.
        // Suggested path: /images/tutorial/tutorialCard.png

        card.setStyle(
                "-fx-background-color: #FFF4DB;" +
                "-fx-border-color: #C89542;" +
                "-fx-border-width: 3;" +
                "-fx-background-radius: 12;" +
                "-fx-border-radius: 12;"
        );

        // ==================== CARD IMAGE ====================

        StackPane illustration = new StackPane();

        illustration.setPrefSize(150, 100);

        // Check whether the final image exists.
        InputStream stream =
                Assets.stream(imagePath);

        if (stream != null) {

            ImageView image = new ImageView(
                    new Image(stream)
            );

            image.setFitWidth(150);
            image.setFitHeight(100);
            image.setPreserveRatio(true);

            illustration.getChildren().add(image);

        } else {

            // TODO [VISUALS]: Add the final tutorial image
            // using the imagePath provided for each card.
            // This temporary placeholder allows the screen
            // to run even when images are missing.

            Label placeholder = new Label(placeholderText);

            placeholder.setStyle(
                    "-fx-font-size: 16;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #8B542B;"
            );

            illustration.setStyle(
                    "-fx-background-color: #E8D0A5;" +
                    "-fx-background-radius: 8;"
            );

            illustration.getChildren().add(placeholder);
        }

        // ==================== CARD TITLE ====================

        Label cardTitle = new Label(heading);

        cardTitle.setFont(
                Font.font("Verdana", FontWeight.BOLD, 18)
        );

        cardTitle.setStyle("-fx-text-fill: #35451F;");

        // ==================== CARD DESCRIPTION ====================

        Label text = new Label(description);

        text.setFont(Font.font("Verdana", 14));

        text.setWrapText(true);
        text.setAlignment(Pos.CENTER);

        text.setTextAlignment(
                javafx.scene.text.TextAlignment.CENTER
        );

        text.setMaxWidth(270);
        text.setStyle("-fx-text-fill: #59371D;");

        card.getChildren().addAll(
                illustration,
                cardTitle,
                text
        );

        return card;
    }
}
