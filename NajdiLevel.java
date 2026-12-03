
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

public class NajdiLevel extends Application {

    private final int WIDTH = 1200;
    private final int HEIGHT = 800;

    // GAME COLORS
    private final String darkBrown = "#382318";
    private final String brown = "#65432D";
    private final String terracotta = "#A85E2E";
    private final String cream = "#F4E5C7";
    private final String olive = "#344329";
    private final String gold = "#D6A64D";

    private Label timerLabel;
    private Label scoreLabel;
    private Label livesLabel;

    public Scene createScene(Stage stage, Scene previousScene) {
        Recipe kabsa = new Recipe("Kabsa", "rice", "chicken", "tomatoes", "spices");
        Recipe jareesh = new Recipe("Jareesh", "crushed_wheat", "yogurt", "onions");
        LevelConfig config = new LevelConfig(1, "Najdi Kitchen", 120, 2, 50, 5, kabsa, jareesh);
        Scene scene = new GameEngine(config).createScene(stage, previousScene);
        return scene;
    }

    @Override
    public void start(Stage stage) {

        // MAIN ROOT
        BorderPane root = new BorderPane();

        root.setBackground(
            new Background(
                new BackgroundFill(
                    Color.web(darkBrown),
                    CornerRadii.EMPTY,
                    Insets.EMPTY
                )
            )
        );

        // =====================================================
        // TOP SECTION - GAME HUD
        // =====================================================

        VBox topSection = new VBox(8);
        topSection.setPadding(new Insets(12, 20, 10, 20));

        // TOP HUD
        HBox hud = new HBox(25);

        hud.setAlignment(Pos.CENTER);
        hud.setPadding(new Insets(10));

        hud.setBackground(
            new Background(
                new BackgroundFill(
                    Color.web(olive),
                    new CornerRadii(10),
                    Insets.EMPTY
                )
            )
        );

        // LEVEL NAME
        Label levelName = createHUDLabel(
            "LEVEL 1 - NAJDI KITCHEN"
        );

        // TIMER
        timerLabel = createHUDLabel("01:45");

        // COINS
        scoreLabel = createHUDLabel("850 COINS");

        // LIVES
        livesLabel = createHUDLabel("♥ ♥ ♥");
                ImageView coinIcon = loadImage("/07_ui/coins_score/coin.png", 26, 26);
        if (coinIcon != null) scoreLabel.setGraphic(coinIcon);

        ImageView clockIcon = loadImage("/07_ui/coins_score/stopwatch.png", 26, 26);
        if (clockIcon != null) timerLabel.setGraphic(clockIcon);

        if (loadImage("/07_ui/hearts_stars/heart_full.png", 28, 28) != null) {
            HBox hearts = new HBox(4);
            for (int i = 0; i < 3; i++) {
                hearts.getChildren().add(
                    loadImage("/07_ui/hearts_stars/heart_full.png", 28, 28));
            }
            livesLabel.setText("");
            livesLabel.setGraphic(hearts);
        }


        hud.getChildren().addAll(
            levelName,
            timerLabel,
            scoreLabel,
            livesLabel
        );

        // =====================================================
        // ORDER PANEL
        //
        // ADD IMAGE: kabsa_order.png
        // Recommended size: 100 x 85
        //
        // Image: A finished plate of traditional chicken kabsa.
        // Position: LEFT side of the order panel.
        // =====================================================

        HBox orderPanel = new HBox(15);

        orderPanel.setAlignment(Pos.CENTER_LEFT);
        orderPanel.setPadding(new Insets(10, 20, 10, 20));

        orderPanel.setBackground(
            new Background(
                new BackgroundFill(
                    Color.web(cream),
                    new CornerRadii(10),
                    Insets.EMPTY
                )
            )
        );

        StackPane orderImage = createImageOrPlaceholder(
            "/03_dishes/kabsa/kabsa_plate_top.png",
            "KABSA\nIMAGE\nkabsa_order.png",
            110, 70, terracotta
        );



        VBox orderDetails = new VBox(5);

        Label orderTitle = new Label(
            "CUSTOMER ORDER"
        );

        orderTitle.setFont(Font.font(
            "Georgia",
            FontWeight.BOLD,
            16
        ));

        orderTitle.setTextFill(Color.web(darkBrown));

        Label dishName = new Label(
            "Chicken Kabsa"
        );

        dishName.setFont(Font.font(
            "Georgia",
            FontWeight.BOLD,
            21
        ));

        dishName.setTextFill(Color.web(terracotta));

        Label ingredients = new Label(
            "Rice  •  Chicken  •  Spices"
        );

        ingredients.setFont(Font.font("Arial", 13));
        ingredients.setTextFill(Color.web(brown));

        orderDetails.getChildren().addAll(
            orderTitle,
            dishName,
            ingredients
        );

        Region orderSpacer = new Region();
        HBox.setHgrow(orderSpacer, Priority.ALWAYS);

        Label patience = new Label(
            "PATIENCE: ♥ ♥ ♥"
        );

        patience.setFont(Font.font(
            "Arial",
            FontWeight.BOLD,
            15
        ));

        patience.setTextFill(Color.web(terracotta));

        orderPanel.getChildren().addAll(
            orderImage,
            orderDetails,
            orderSpacer,
            patience
        );

        topSection.getChildren().addAll(
            hud,
            orderPanel
        );

        root.setTop(topSection);

        // =====================================================
        // MAIN KITCHEN AREA
        // =====================================================

        StackPane kitchenContainer = new StackPane();

        kitchenContainer.setPadding(
            new Insets(0, 20, 0, 20)
        );

        // =====================================================
        // KITCHEN BACKGROUND PLACEHOLDER
        //
        // ADD IMAGE: najdi_kitchen_background.png
        // Recommended size: 1120 x 500
        //
        // Image should show:
        // - Top-down / slightly isometric Najdi kitchen.
        // - Sandstone tiled floor.
        // - Mud-brick walls.
        // - Palm wood details.
        // - Traditional Najdi geometric decorations.
        // - Warm lantern lighting.
        //
        // IMPORTANT:
        // Keep the floor relatively empty.
        // Individual stations will be placed on top.
        //
        // Position: Entire central kitchen area.
        // =====================================================

        Rectangle kitchenBackground = new Rectangle(
            1120, 500
        );

        kitchenBackground.setArcWidth(15);
        kitchenBackground.setArcHeight(15);
        kitchenBackground.setFill(Color.web("#B58B59"));
        kitchenBackground.setStroke(Color.web(gold));
        kitchenBackground.setStrokeWidth(4);
        java.net.URL kbUrl = Assets.url(
                "/02_background_and_logo/restaurant_background.png");
        if (kbUrl != null) {
            kitchenBackground.setFill(new javafx.scene.paint.ImagePattern(
                    new Image(kbUrl.toExternalForm()), 0, -0.5, 1, 2.03, true));
        }


        // KITCHEN STATION LAYOUT
        Pane kitchenPane = new Pane();

        kitchenPane.setPrefSize(1120, 500);
        kitchenPane.setMinSize(1120, 500);
        kitchenPane.setMaxSize(1120, 500);

        // =====================================================
        // BACK ROW - COOKING STATIONS
        // =====================================================

        // 3. MAIN STOVE
        //
        // ADD IMAGE: main_stove.png
        // Image: Traditional Saudi cooking stove with cooking pots.
        // Position: Upper-left cooking area.
        // Size: 145 x 100.
        addStation(
            kitchenPane,
            "3. MAIN STOVE",
            "main_stove.png",
            170, 35, 145, 100
        );

        // 4. RICE COOKER
        //
        // ADD IMAGE: rice_cooker.png
        // Image: Large traditional rice cooking pot.
        // Position: Upper-middle area.
        // Size: 130 x 100.
        addStation(
            kitchenPane,
            "4. RICE COOKER",
            "rice_cooker.png",
            340, 35, 130, 100
        );

        // 5. OVEN
        //
        // ADD IMAGE: oven.png
        // Image: Traditional oven with bread or samboosa.
        // Position: Upper-right cooking area.
        // Size: 135 x 100.
        addStation(
            kitchenPane,
            "5. OVEN",
            "oven.png",
            495, 35, 135, 100
        );

        // 6. SOUP POT
        //
        // ADD IMAGE: soup_pot.png
        // Image: Large traditional soup pot.
        // Position: Right of the main stove.
        // Size: 130 x 100.
        addStation(
            kitchenPane,
            "6. SOUP POT",
            "soup_pot.png",
            655, 35, 130, 100
        );

        // 7. KEEP WARM
        //
        // ADD IMAGE: keep_warm.png
        // Image: Food warming station with covered dishes.
        // Position: Far-right upper kitchen area.
        // Size: 135 x 100.
        addStation(
            kitchenPane,
            "7. KEEP WARM",
            "keep_warm.png",
            825, 35, 135, 100
        );

        // =====================================================
        // MIDDLE ROW - INGREDIENT COUNTER
        // =====================================================

        // 1. INGREDIENTS
        //
        // ADD IMAGE: ingredient_counter.png
        // Image: Long counter displaying separate ingredient trays:
        // rice, chicken, tomatoes, onions, carrots and spices.
        // Position: Middle of the kitchen.
        // Size: 550 x 105.
        addStation(
            kitchenPane,
            "1. INGREDIENT COUNTER",
            "ingredient_counter.png",
            270, 165, 550, 105
        );

        // =====================================================
        // PREPARATION AREA
        // =====================================================

        // 2. PREPARATION / CHOPPING AREA
        //
        // ADD IMAGE: preparation_counter.png
        // Image: Wooden chopping boards, knives and empty plates.
        // Position: Below the ingredient counter.
        // Size: 550 x 95.
        addStation(
            kitchenPane,
            "2. PREPARATION COUNTER",
            "preparation_counter.png",
            270, 290, 550, 95
        );

        // =====================================================
        // SIDE STATIONS
        // =====================================================

        // 10. TRASH
        //
        // ADD IMAGE: trash_bin.png
        // Image: Small traditional-looking waste bin.
        // Position: Far-left side.
        // Size: 95 x 95.
        addStation(
            kitchenPane,
            "10. TRASH",
            "trash_bin.png",
            35, 180, 95, 95
        );

        // 8. STORAGE AREA
        //
        // ADD IMAGE: storage_area.png
        // Image: Stacked plates, serving bowls and kitchen supplies.
        // Position: Far-right side.
        // Size: 120 x 100.
        addStation(
            kitchenPane,
            "8. STORAGE",
            "storage_area.png",
            950, 180, 120, 100
        );

        // =====================================================
        // BOTTOM ROW - ORDER AND SERVING
        // =====================================================

        // 9. ORDER COUNTER
        //
        // ADD IMAGE: order_counter.png
        // Image: Restaurant counter with a customer order area.
        // Position: Bottom-left.
        // Size: 160 x 80.
        addStation(
            kitchenPane,
            "9. ORDER COUNTER",
            "order_counter.png",
            80, 400, 160, 80
        );

        // PICK-UP AREA
        //
        // ADD IMAGE: pickup_area.png
        // Image: Wooden counter with finished serving plates.
        // Position: Bottom-right.
        // Size: 160 x 80.
        addStation(
            kitchenPane,
            "PICK-UP AREA",
            "pickup_area.png",
            880, 400, 160, 80
        );

        // =====================================================
        // PLAYER CHARACTER
        //
        // ADD IMAGE: player_chef.png
        // Recommended size: 1024 x 1024 PNG.
        //
        // Image: Your selected Saudi chef character.
        // Full body, transparent background.
        // Position: Lower-middle area of the kitchen.
        // Display size: 90 x 115.
        //
        // Replace this placeholder with an ImageView.
        // =====================================================

        String chefPath = ChefSelect.getSelectedChef().equals("female")
                ? "/01_characters/chef_girl/chef_girl_front.png"
                : "/01_characters/chef_boy/chef_boy_front.png";
        StackPane chefPlaceholder = createImageOrPlaceholder(
            chefPath, "PLAYER CHEF\nplayer_chef.png", 90, 115, olive
        );


        chefPlaceholder.setLayoutX(500);
        chefPlaceholder.setLayoutY(390);

        kitchenPane.getChildren().add(chefPlaceholder);

        kitchenContainer.getChildren().addAll(
            kitchenBackground,
            kitchenPane
        );

        root.setCenter(kitchenContainer);

        // =====================================================
        // BOTTOM SECTION - GAMEPLAY CONTROLS
        // =====================================================

        HBox bottomSection = new HBox(15);

        bottomSection.setAlignment(Pos.CENTER);
        bottomSection.setPadding(new Insets(12));

        Label instruction = new Label(
            "COLLECT INGREDIENTS  →  COOK  →  PREPARE  →  SERVE!"
        );

        instruction.setFont(Font.font(
            "Georgia",
            FontWeight.BOLD,
            15
        ));

        instruction.setTextFill(Color.web(cream));

        Button pauseButton = createButton("PAUSE");

        Button mainMenuButton = createButton("MAIN MENU");

        pauseButton.setOnAction(e -> {
            System.out.println("Game Paused");
            // TODO: Open PauseMenu.java
        });

        mainMenuButton.setOnAction(e -> {
            System.out.println("Returning to Main Menu");
            // TODO: Open MainMenu.java
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        bottomSection.getChildren().addAll(
            instruction,
            spacer,
            pauseButton,
            mainMenuButton
        );

        root.setBottom(bottomSection);

        // SCENE
        Scene scene = new Scene(root, WIDTH, HEIGHT);

        stage.setTitle(
            "Kitchen Panic - Najdi Kitchen"
        );

        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
    private ImageView loadImage(String path, double w, double h) {
        if (path == null) return null;
        java.net.URL url = Assets.url(path);
        if (url == null) return null;
        ImageView iv = new ImageView(new Image(url.toExternalForm()));
        iv.setFitWidth(w);
        iv.setFitHeight(h);
        iv.setPreserveRatio(true);
        return iv;
    }

    private StackPane createImageOrPlaceholder(String path, String text,
            double w, double h, String color) {
        ImageView iv = loadImage(path, w, h);
        if (iv != null) {
            StackPane box = new StackPane(iv);
            box.setPrefSize(w, h);
            box.setMinSize(w, h);
            box.setMaxSize(w, h);
            return box;
        }
        return createPlaceholder(text, w, h, color);
    }

    private String stationImagePath(String imageName) {
        switch (imageName) {
            case "main_stove.png": return "/05_kitchen_stations/stove_off.png";
            case "rice_cooker.png": return "/05_kitchen_stations/rice_cooker_closed.png";
            case "oven.png": return "/05_kitchen_stations/clay_oven_baking.png";
            case "soup_pot.png": return "/06_cookware_and_tools/utensils/pot_with_lid.png";
            case "keep_warm.png": return "/05_kitchen_stations/food_display_warmer.png";
            case "ingredient_counter.png": return "/04_ingredients/ingredient_tray_9.png";
            case "preparation_counter.png": return "/05_kitchen_stations/prep_tray_5_slots.png";
            case "trash_bin.png": return "/05_kitchen_stations/trash_can.png";
            case "storage_area.png": return "/06_cookware_and_tools/tableware/plate_saudi_pattern.png";
            case "order_counter.png": return "/05_kitchen_stations/counter_with_rug.png";
            case "pickup_area.png": return "/05_kitchen_stations/counter_wood_3_boards.png";
            default: return null;
        }
    }

    // =====================================================
    // REUSABLE HUD LABEL
    // =====================================================

    private Label createHUDLabel(String text) {

        Label label = new Label(text);

        label.setFont(Font.font(
            "Georgia",
            FontWeight.BOLD,
            17
        ));

        label.setTextFill(Color.web(cream));

        return label;
    }

    // =====================================================
    // REUSABLE IMAGE PLACEHOLDER
    // =====================================================

    private StackPane createPlaceholder(
        String text,
        double width,
        double height,
        String color
    ) {

        Rectangle rectangle = new Rectangle(
            width, height
        );

        rectangle.setArcWidth(12);
        rectangle.setArcHeight(12);
        rectangle.setFill(Color.web(color));
        rectangle.setStroke(Color.web(gold));
        rectangle.setStrokeWidth(2);

        Label label = new Label(text);

        label.setFont(Font.font(
            "Arial",
            FontWeight.BOLD,
            12
        ));

        label.setTextFill(Color.WHITE);
        label.setAlignment(Pos.CENTER);
        label.setWrapText(true);
        label.setMaxWidth(width - 10);

        return new StackPane(
            rectangle,
            label
        );
    }

    // =====================================================
    // REUSABLE KITCHEN STATION
    // =====================================================

    private void addStation(
        Pane pane,
        String stationName,
        String imageName,
        double x,
        double y,
        double width,
        double height
    ) {

        // =====================================================
        // IMAGE PLACEHOLDER FOR EACH STATION
        //
        // Replace this entire StackPane with an ImageView.
        //
        // imageName tells you exactly which image belongs here.
        //
        // Position: x and y coordinates in kitchenPane.
        // =====================================================

            StackPane station = createImageOrPlaceholder(
            stationImagePath(imageName),
            stationName + "\n\n" + imageName,
            width,
            height,
            brown
        );


        station.setLayoutX(x);
        station.setLayoutY(y);

        // Click interaction
        station.setOnMouseClicked(e -> {
            System.out.println(
                "Interacting with: " + stationName
            );

            // TODO: Add station-specific gameplay.
        });

        station.setOnMouseEntered(e -> {
            station.setOpacity(0.8);
        });

        station.setOnMouseExited(e -> {
            station.setOpacity(1.0);
        });

        pane.getChildren().add(station);
    }

    // =====================================================
    // REUSABLE BUTTON
    // =====================================================

    private Button createButton(String text) {

        Button button = new Button(text);

        button.setPrefWidth(135);
        button.setPrefHeight(42);

        button.setFont(Font.font(
            "Georgia",
            FontWeight.BOLD,
            14
        ));

        button.setTextFill(Color.web(cream));

        button.setStyle(
            "-fx-background-color: " + terracotta + ";" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: " + gold + ";" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 8;" +
            "-fx-cursor: hand;"
        );

        ImageView btnImg = loadImage("/07_ui/buttons/button_brown_large.png", 135, 42);
        if (btnImg != null) {
            button.setGraphic(btnImg);
            button.setContentDisplay(javafx.scene.control.ContentDisplay.CENTER);
            button.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        }


        return button;
    }

 public static void main(String[] args) {
        launch(args);
    }
}
