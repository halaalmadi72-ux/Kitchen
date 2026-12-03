
package kitchenpanicmainpage;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class SelectLevel extends Application {

    private final int WIDTH = 1200;
    private final int HEIGHT = 800;

    // GAME COLOR PALETTE
    private final String darkBrown = "#382318";
    private final String brown = "#65432D";
    private final String olive = "#344329";
    private final String cream = "#F4E5C7";
    private final String terracotta = "#A85E2E";
    private final String gold = "#D6A64D";

    private Scene menuScene;
    public SelectLevel() {}
    public SelectLevel(Scene menuScene) { this.menuScene = menuScene; }
    @Override
    public void start(Stage stage) {
        Scene mainMenu = menuScene != null ? menuScene : stage.getScene();
        menuScene = mainMenu;

        // MAIN ROOT
        StackPane root = new StackPane();

        // =====================================================
        // BACKGROUND IMAGE PLACEHOLDER
        // Add: level_background.png
        // Size: 1200 x 800
        // Image: Dark traditional Saudi restaurant interior.
        // Include wooden walls, warm lanterns and Saudi patterns.
        // This image covers the entire screen.
        // =====================================================

        Rectangle background = new Rectangle(WIDTH, HEIGHT);
        background.setFill(Color.web(darkBrown));

        root.getChildren().add(background);
        
java.net.URL bgUrl = Assets.url(
        "/02_background_and_logo/restaurant_background.png");
if (bgUrl != null) {
    ImageView bgImage = new ImageView(new Image(bgUrl.toExternalForm()));
    bgImage.setFitWidth(WIDTH);
    bgImage.setFitHeight(HEIGHT);
    root.getChildren().add(bgImage);
}


        // Dark overlay
        Rectangle overlay = new Rectangle(WIDTH, HEIGHT);
        overlay.setFill(Color.rgb(20, 12, 7, 0.45));

        root.getChildren().add(overlay);

        // =====================================================
        // MAIN LEVEL SELECTION PANEL
        // Cream parchment-style panel.
        // =====================================================

        VBox mainPanel = new VBox(18);

        mainPanel.setAlignment(Pos.TOP_CENTER);
        mainPanel.setPadding(new Insets(22));

        mainPanel.setPrefWidth(540);
        mainPanel.setMaxWidth(540);

        mainPanel.setBackground(
                new Background(
                        new BackgroundFill(
                                Color.web(cream),
                                new CornerRadii(12),
                                Insets.EMPTY
                        )
                )
        );

        mainPanel.setBorder(
                new Border(
                        new BorderStroke(
                                Color.web(gold),
                                BorderStrokeStyle.SOLID,
                                new CornerRadii(12),
                                new BorderWidths(5)
                        )
                )
        );

        // =====================================================
        // HEADER
        // Dark olive green title banner.
        // No image needed here.
        // =====================================================

        Label title = new Label("SELECT LEVEL");

        title.setFont(Font.font(
                "Georgia",
                FontWeight.BOLD,
                27
        ));

        title.setTextFill(Color.web(cream));

        StackPane titleBanner = new StackPane(title);

        titleBanner.setPrefHeight(65);
        titleBanner.setMaxWidth(480);

        titleBanner.setBackground(
                new Background(
                        new BackgroundFill(
                                Color.web(olive),
                                new CornerRadii(8),
                                Insets.EMPTY
                        )
                )
        );

        titleBanner.setBorder(
                new Border(
                        new BorderStroke(
                                Color.web(gold),
                                BorderStrokeStyle.SOLID,
                                new CornerRadii(8),
                                new BorderWidths(3)
                        )
                )
        );

        // =====================================================
        // LEVEL 1 - NAJDI KITCHEN
        //
        // ADD IMAGE: najdi_thumbnail.png
        // Recommended size: 350 x 230
        //
        // Image should show:
        // - Traditional Najdi mud-brick village.
        // - Palm trees.
        // - Warm desert atmosphere.
        //
        // Placeholder location:
        // LEFT SIDE of the first level row.
        // =====================================================

        HBox level1 = createLevelRow(
                "1. NAJDI KITCHEN",
                "/03_dishes/kabsa/kabsa_plate_top.png",
                false,
                LevelProgress.isUnlocked(2)
        );

        // =====================================================
        // LEVEL 2 - HEJAZI RUSH
        //
        // ADD IMAGE: hejazi_thumbnail.png
        // Recommended size: 350 x 230
        //
        // Image should show:
        // - Historic Al-Balad architecture.
        // - Colorful Rawasheen windows.
        // - Traditional Hijazi buildings.
        //
        // Placeholder location:
        // LEFT SIDE of the second level row.
        // =====================================================

        HBox level2 = createLevelRow(
                "2. HEJAZI RUSH",
                "/03_dishes/saleeg/saleeg_plate_top.png",
                !LevelProgress.isUnlocked(2),
                LevelProgress.isUnlocked(3)
        );

        // =====================================================
        // LEVEL 3 - SAUDI FOOD FESTIVAL
        //
        // ADD IMAGE: festival_thumbnail.png
        // Recommended size: 350 x 230
        //
        // Image should show:
        // - Saudi food festival.
        // - Colorful food stalls.
        // - Lanterns and decorative lights.
        //
        // Placeholder location:
        // LEFT SIDE of the third level row.
        // =====================================================

        HBox level3 = createLevelRow(
                "3. SAUDI FOOD FESTIVAL",
                "/03_dishes/areeka/areeka_plate_top.png",
                !LevelProgress.isUnlocked(3),
                false
        );

        // =====================================================
        // LEVEL CLICK ACTIONS
        // Level 1 is unlocked.
        // Levels 2 and 3 are locked initially.
        // =====================================================

        level1.setOnMouseClicked(e -> stage.setScene(new NajdiLevel().createScene(stage, stage.getScene())));
        level2.setOnMouseClicked(e -> { if (LevelProgress.isUnlocked(2)) stage.setScene(new HejaziLevel().createScene(stage, stage.getScene())); });
        level3.setOnMouseClicked(e -> { if (LevelProgress.isUnlocked(3)) stage.setScene(new FestivalLevel().createScene(stage, stage.getScene())); });
        level1.setCursor(javafx.scene.Cursor.HAND);
        if (LevelProgress.isUnlocked(2)) level2.setCursor(javafx.scene.Cursor.HAND);
        if (LevelProgress.isUnlocked(3)) level3.setCursor(javafx.scene.Cursor.HAND);

        // =====================================================
        // BACK BUTTON
        // Reference design: small arrow button at bottom-left.
        // =====================================================

        Button backButton = new Button("←");

        backButton.setPrefSize(55, 45);

        backButton.setFont(Font.font(
                "Arial",
                FontWeight.BOLD,
                25
        ));

        backButton.setTextFill(Color.web(cream));

        backButton.setStyle(
                "-fx-background-color: " + terracotta + ";" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: " + gold + ";" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 8;" +
                "-fx-cursor: hand;"
        );
        java.net.URL btnUrl = Assets.url(
        "/07_ui/buttons/button_brown_small.png");
if (btnUrl != null) {
    ImageView btnImg = new ImageView(new Image(btnUrl.toExternalForm()));
    btnImg.setFitWidth(70);
    btnImg.setPreserveRatio(true);
    backButton.setPrefSize(75, 45);
    backButton.setGraphic(btnImg);
    backButton.setContentDisplay(javafx.scene.control.ContentDisplay.CENTER);
    backButton.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
}


        backButton.setOnAction(e -> { if (mainMenu != null) stage.setScene(mainMenu); });

        HBox bottomSection = new HBox(backButton);
        bottomSection.setAlignment(Pos.CENTER_LEFT);
        bottomSection.setPadding(new Insets(8, 0, 0, 0));

        // ADD EVERYTHING TO THE PANEL
        mainPanel.getChildren().addAll(
                titleBanner,
                level1,
                level2,
                level3,
                bottomSection
        );

        root.getChildren().add(mainPanel);

        // SCENE
        Scene scene = new Scene(root, WIDTH, HEIGHT);

        stage.setTitle(
                "Kitchen Panic - Level Selection"
        );

        scene.getProperties().put("mainMenu", mainMenu);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    // =====================================================
    // CREATE LEVEL ROW
    // Reusable method for all three level entries.
    // =====================================================

    private HBox createLevelRow(
            String levelName,
            String imageName,
            boolean locked,
            boolean unlocked
    ) {

        HBox row = new HBox(12);

        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8));

        row.setPrefHeight(130);
        row.setMinHeight(130);
        row.setMaxWidth(480);

        row.setBackground(
                new Background(
                        new BackgroundFill(
                                Color.web("#F8EBD2"),
                                new CornerRadii(8),
                                Insets.EMPTY
                        )
                )
        );

        row.setBorder(
                new Border(
                        new BorderStroke(
                                Color.web("#B78B55"),
                                BorderStrokeStyle.SOLID,
                                new CornerRadii(8),
                                new BorderWidths(1.5)
                        )
                )
        );

        // =====================================================
        // IMAGE PLACEHOLDER
        // Replace this StackPane with an ImageView later.
        //
        // Each row receives its own image filename:
        // najdi_thumbnail.png
        // hejazi_thumbnail.png
        // festival_thumbnail.png
        //
        // Display position: LEFT SIDE of level row.
        // Display size: 145 x 110.
        // =====================================================

        StackPane imagePlaceholder = new StackPane();

        Rectangle imageBox = new Rectangle(145, 110);

        imageBox.setArcWidth(8);
        imageBox.setArcHeight(8);
        imageBox.setFill(Color.web("#A67B4E"));
        imageBox.setStroke(Color.web(gold));
        imageBox.setStrokeWidth(2);

        Label imageText = new Label(
                "IMAGE\n" + imageName
        );

        imageText.setFont(Font.font(
                "Arial",
                FontWeight.BOLD,
                11
        ));

        imageText.setTextFill(Color.WHITE);
        imageText.setWrapText(true);
        imageText.setAlignment(Pos.CENTER);
        imageText.setMaxWidth(130);

        imagePlaceholder.getChildren().addAll(
                imageBox,
                imageText
        );

        java.net.URL thumbnail = Assets.url(imageName);
        if (thumbnail != null) {
            ImageView picture = new ImageView(new Image(thumbnail.toExternalForm()));
            picture.setFitWidth(140); picture.setFitHeight(105); picture.setPreserveRatio(true);
            imagePlaceholder.getChildren().setAll(imageBox, picture);
        }
        // LEVEL NAME
        Label name = new Label(levelName);

        name.setFont(Font.font(
                "Georgia",
                FontWeight.BOLD,
                15
        ));

        name.setTextFill(Color.web(darkBrown));
        name.setWrapText(true);

        // STARS
HBox stars = new HBox(4);
stars.setAlignment(Pos.CENTER_LEFT);
for (int i = 0; i < 3; i++) {
    String starPath = unlocked
            ? "/07_ui/hearts_stars/star_full.png"
            : "/07_ui/hearts_stars/star_empty.png";
    java.net.URL starUrl = Assets.url(starPath);
    if (starUrl != null) {
        ImageView star = new ImageView(new Image(starUrl.toExternalForm()));
        star.setFitWidth(30);
        star.setPreserveRatio(true);
        stars.getChildren().add(star);
    } else {
        Label fallback = new Label("★");
        fallback.setFont(Font.font("Arial", FontWeight.BOLD, 23));
        fallback.setTextFill(Color.web(unlocked ? "#D89B29" : "#C9AA7B"));
        stars.getChildren().add(fallback);
    }
}


        // INFORMATION SECTION
        VBox information = new VBox(12);

        information.setAlignment(Pos.CENTER_LEFT);
        information.setPrefWidth(220);

        information.getChildren().addAll(
                name,
                stars
        );

        // LOCK ICON
       StackPane lockIcon = new StackPane();
if (locked) {
    java.net.URL lockUrl = Assets.url(
            "/07_ui/icons/icon_lock_closed.png");
    if (lockUrl != null) {
        ImageView lockImg = new ImageView(new Image(lockUrl.toExternalForm()));
        lockImg.setFitWidth(36);
        lockImg.setPreserveRatio(true);
        lockIcon.getChildren().add(lockImg);
    } else {
        Label lockText = new Label("🔒");
        lockText.setFont(Font.font(25));
        lockIcon.getChildren().add(lockText);
    }
}



        // Push lock to the far right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        row.getChildren().addAll(
                imagePlaceholder,
                information,
                spacer,
                lockIcon
        );

        // Hover effect
        row.setOnMouseEntered(e -> {
            if (unlocked) {
                row.setStyle(
                        "-fx-background-color: #EBD5AD;"
                );
            }
        });

        row.setOnMouseExited(e -> {
            row.setStyle("");
        });

        // Locked levels are visually muted
        if (locked) {
            row.setOpacity(0.85);
        }

        return row;
    }

    public static void main(String[] args) {
        launch(args);
    }
}





