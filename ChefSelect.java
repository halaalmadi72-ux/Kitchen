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
import javafx.animation.ScaleTransition;
import javafx.util.Duration;
import javafx.stage.Stage;

public class ChefSelect {

    // Stores the selected chef throughout the game
    private static String selectedChef = "male";

    // TODO [INTEGRATION]: Use this method in gameplay
    // to determine which chef's sprites to display.
    public static void setSelectedChef(String chef) { selectedChef = chef; }

    public static String getSelectedChef() {
        return selectedChef;
    }

    public Scene createScene(Stage stage, Scene mainMenu) {

        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(30));

        // TODO [VISUALS]: Replace this temporary background
        // with the final Chef Select background from the design board.
        // Suggested path: /images/chefSelectBackground.png
        // Include the decorative borders and Saudi patterns.
        pane.setStyle(
    "-fx-background-color: transparent;" +
    "-fx-border-color: #8B542B;" +
    "-fx-border-width: 5;"
);


        // ==================== TITLE ====================

        Label title = new Label("CHEF SELECT");
        title.setFont(Font.font("Verdana", FontWeight.BOLD, 32));

        // TODO [VISUALS]: Replace the temporary title styling
        // with the final dark green and gold title banner.
        // Suggested path: /images/chefSelectBanner.png
        // Keep the title centered at the top.
        pane.setTop(title);

        title.setStyle(
            "-fx-background-color: #35451F;" +
            "-fx-text-fill: #FFDDA1;" +
            "-fx-border-color: #C89542;" +
            "-fx-border-width: 3;" +
            "-fx-background-radius: 8;" +
            "-fx-border-radius: 8;"
        );

        title.setPrefSize(650, 65);
        title.setAlignment(Pos.CENTER);

        BorderPane.setAlignment(title, Pos.CENTER);

        // ==================== MALE CHEF ====================

        // TODO [VISUALS]: Add the final male chef image.
        // Required path: /images/maleChef.png
        // Use the full-body, front-facing character.
        // Image must have a transparent background.
        // Position: left side of the screen.

        
        ImageView maleChef = loadChef("/01_characters/chef_boy/chef_boy_front.png");

        // TODO [VISUALS]: Adjust dimensions if necessary
        // to match the original design board.
        maleChef.setFitWidth(280);
        maleChef.setFitHeight(430);
        maleChef.setPreserveRatio(true);

        // ==================== FEMALE CHEF ====================

        // TODO [VISUALS]: Add the final female chef image.
        // Required path: /images/femaleChef.png
        // Use the full-body, front-facing character.
        // Image must have a transparent background.
        // Position: right side of the screen.

       
        ImageView femaleChef = loadChef("/01_characters/chef_girl/chef_girl_front.png");

        // TODO [VISUALS]: Adjust dimensions if necessary.
        // Both characters should appear proportionally balanced.
        femaleChef.setFitWidth(280);
        femaleChef.setFitHeight(430);
        femaleChef.setPreserveRatio(true);

        // ==================== SELECTION BUTTONS ====================

        Button maleButton = new Button("1P");
        Button femaleButton = new Button("2P");

        maleButton.setPrefSize(220, 50);
        femaleButton.setPrefSize(220, 50);

        // TODO [VISUALS]: Replace the temporary male selection
        // button styling with the final green button asset.
        // Suggested path: /images/maleSelectButton.png
        // Keep the existing button and its event handler.

        maleButton.setStyle(
            "-fx-background-color: #35451F;" +
            "-fx-text-fill: #FFDDA1;" +
            "-fx-font-size: 24;" +
            "-fx-font-weight: bold;" +
            "-fx-border-color: #C89542;" +
            "-fx-border-width: 3;" +
            "-fx-background-radius: 8;" +
            "-fx-border-radius: 8;"
        );
        addButtonImage(maleButton, "/07_ui/buttons/button_green_large.png", 220);


        // TODO [VISUALS]: Replace the temporary female selection
        // button styling with the final terracotta button asset.
        // Suggested path: /images/femaleSelectButton.png
        // Keep the existing button and its event handler.

        femaleButton.setStyle(
            "-fx-background-color: #A04B2C;" +
            "-fx-text-fill: #FFDDA1;" +
            "-fx-font-size: 24;" +
            "-fx-font-weight: bold;" +
            "-fx-border-color: #C89542;" +
            "-fx-border-width: 3;" +
            "-fx-background-radius: 8;" +
            "-fx-border-radius: 8;"
        );
        addButtonImage(femaleButton, "/07_ui/buttons/button_red_large.png", 220);

        // ==================== CHARACTER LAYOUT ====================

        // Groups the male chef with his selection button.
        VBox maleBox = new VBox(10);
        maleBox.setAlignment(Pos.CENTER);
        maleBox.getChildren().addAll(maleChef, maleButton);

        // Groups the female chef with her selection button.
        VBox femaleBox = new VBox(10);
        femaleBox.setAlignment(Pos.CENTER);
        femaleBox.getChildren().addAll(femaleChef, femaleButton);

        // Places both characters beside each other.
        // TODO [VISUALS]: Adjust spacing to match the design board.
        // Decorative character frames or platforms can be added here.

        HBox chefs = new HBox(80);
        chefs.setAlignment(Pos.CENTER);
        chefs.getChildren().addAll(maleBox, femaleBox);

        // ==================== INSTRUCTIONS ====================

        Label instruction = new Label("Choose your chef!");

        // TODO [VISUALS]: Replace the temporary font and color
        // with the game's final typography and text styling.
        // Keep this label because its text changes upon selection.

        instruction.setFont(
            Font.font("Verdana", FontWeight.BOLD, 20)
        );

        instruction.setStyle("-fx-text-fill: #59371D;");

        VBox center = new VBox(20);
        center.setAlignment(Pos.CENTER);
        center.getChildren().addAll(chefs, instruction);

        pane.setCenter(center);

        // ==================== SELECTION LOGIC ====================

        // Selects the male chef and updates the visual feedback.
        maleButton.setOnAction(e -> {

            selectedChef = "male";

            instruction.setText("Male chef selected!");

            maleChef.setOpacity(1);
            femaleChef.setOpacity(0.5);

            System.out.println("Selected chef: " + selectedChef);
        });

        // Selects the female chef and updates the visual feedback.
        femaleButton.setOnAction(e -> {

            selectedChef = "female";

            instruction.setText("Female chef selected!");

            femaleChef.setOpacity(1);
            maleChef.setOpacity(0.5);

            System.out.println("Selected chef: " + selectedChef);
        });

        // TODO [VISUALS]: Optional improvement:
        // Add a golden outline, glow or selection indicator
        // around the selected character.
        // Preserve the selectedChef assignment in both handlers.

        // Allows players to select a chef by clicking
        // directly on the character instead of the button.

        maleChef.setOnMouseClicked(e -> maleButton.fire());
        femaleChef.setOnMouseClicked(e -> femaleButton.fire());

        // Adds character hover animations.
        addHoverAnimation(maleChef);
        addHoverAnimation(femaleChef);

        // ==================== BACK BUTTON ====================

        Button back = new Button("←");

        back.setPrefSize(75, 45);

        // TODO [VISUALS]: Replace the temporary back button
        // styling with the final wooden back button asset.
        // Suggested path: /images/backButton.png
        // Position: bottom-left corner.
        // Keep the existing navigation event handler.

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
        addButtonImage(back, "/07_ui/buttons/button_brown_small.png", 90);


        // Returns the player to the main menu.
        // TODO [INTEGRATION]: Ensure mainMenu refers to
        // the actual shared main menu scene.

        back.setOnAction(e -> stage.setScene(mainMenu));

        HBox bottom = new HBox(back);
        bottom.setAlignment(Pos.CENTER_LEFT);

        pane.setBottom(bottom);

        // TODO [INTEGRATION]: Confirm that 1200 x 800 matches
        // the dimensions used by all other game screens.

        ImageView background = new ImageView();
java.net.URL bgUrl = Assets.url(
        "/02_background_and_logo/restaurant_background.png");
if (bgUrl != null) {
    background.setImage(new Image(bgUrl.toExternalForm()));
}
background.setFitWidth(1200);
background.setFitHeight(800);

StackPane root = new StackPane(background, pane);
root.setStyle("-fx-background-color: #F1D5AA;");
return new Scene(root, 1200, 800);

    }

    // ==================== ANIMATIONS ====================

    // Slightly enlarges a character when the mouse enters
    // and restores its original size when the mouse exits.

    // Missing images use a temporary silhouette until the artwork is added.
    private ImageView loadChef(String path) {
        java.net.URL url = Assets.url(path);
        if (url != null) return new ImageView(new Image(url.toExternalForm()));
        javafx.scene.image.WritableImage placeholder = new javafx.scene.image.WritableImage(280, 430);
        javafx.scene.image.PixelWriter pixels = placeholder.getPixelWriter();
        for (int y=0; y<430; y++) for (int x=0; x<280; x++) {
            boolean head = Math.pow((x-140)/65.0,2)+Math.pow((y-100)/75.0,2)<=1;
            boolean body = Math.pow((x-140)/100.0,2)+Math.pow((y-275)/130.0,2)<=1;
            if (head || body) pixels.setColor(x,y,javafx.scene.paint.Color.web("#B99B70"));
        }
        return new ImageView(placeholder);
    }

        private void addButtonImage(Button button, String path, double width) {
        java.net.URL url = Assets.url(path);
        if (url != null) {
            ImageView img = new ImageView(new Image(url.toExternalForm()));
            img.setFitWidth(width);
            img.setPreserveRatio(true);
            button.setGraphic(img);
            button.setContentDisplay(javafx.scene.control.ContentDisplay.CENTER);
            button.setStyle("-fx-background-color: transparent;" +
                            "-fx-text-fill: #FFDDA1;" +
                            "-fx-font-size: 24;" +
                            "-fx-font-weight: bold;");
        }
    }

    private void addHoverAnimation(ImageView image) {

        image.setOnMouseEntered(e -> {

            ScaleTransition st = new ScaleTransition(
                Duration.millis(200), image
            );

            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
        });

        image.setOnMouseExited(e -> {

            ScaleTransition st = new ScaleTransition(
                Duration.millis(200), image
            );

            st.setToX(1);
            st.setToY(1);
            st.play();
        });
    }
}
