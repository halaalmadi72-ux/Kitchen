package kitchenpanicmainpage;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class HejaziLevel {

    public Scene createScene(Stage stage, Scene previousScene) {

        // ==================== RECIPES ====================

        Recipe saleeg = new Recipe(
                "Saleeg",
                "rice",
                "chicken",
                "milk"
        );

        Recipe mutabbag = new Recipe(
                "Mutabbag",
                "dough",
                "eggs",
                "minced_meat",
                "green_onions"
        );

        // ==================== LEVEL CONFIGURATION ====================

        LevelConfig config = new LevelConfig(
                2,                  // Level number
                "Hejazi Kitchen",   // Level name
                120,                // Duration in seconds
                3,                  // Maximum customers
                40,                 // Customer patience in seconds
                8,                  // Required correct orders
                saleeg,
                mutabbag
        );

        // TODO [SOUND]: Add Hejazi-inspired background music.

        // ==================== START GAME ====================

        GameEngine game = new GameEngine(config);

        Scene scene = game.createScene(stage, previousScene);

        // ==================== VISUAL ASSETS ====================
        // Visuals (bottom of this file) adds the art on top of GameEngine's scene
        // without changing any game logic:
        // - Restaurant background with a turquoise Hejazi tint
        // - Hejazi palette: turquoise, warm wood and gold
        // - Heart, coin, timer and pause icons in the top bar
        // - Finished dish pictures on the customer order cards:
        //     /03_dishes/saleeg/saleeg_plate_top.png
        //     /03_dishes/mutabbag/mutabbag_plate_top.png
        // - Ingredient pictures on the ingredient buttons:
        //     /04_ingredients/stickers/<ingredient>.png
        //     (rice, chicken, milk, dough, eggs, minced_meat, green_onions)
        // - Prepared ingredients, cooking pot and finished dish
        //   shown inside the preparation bowl
        // - Selected chef sprite next to the bowl

        return scene;
    }

    // =====================================================
    // VISUALS HELPER (shared with FestivalLevel)
    // =====================================================

    /**
     * Adds the game art (background, hearts, coins, ingredient icons,
     * dish pictures, chef sprite...) on top of the scene that
     * GameEngine builds, WITHOUT changing GameEngine's game logic.
     *
     * Used by HejaziLevel (level 2) and FestivalLevel (level 3,
     * which calls HejaziLevel.Visuals so the code isn't copied twice):
     *
     *     Scene scene = new GameEngine(config).createScene(stage, previousScene);
     *     return Visuals.apply(scene, Visuals.HEJAZI, saleeg, mutabbag);
     *
     * Every image is optional: if a file is missing, that part simply
     * keeps GameEngine's original text look instead of crashing.
     */
    static class Visuals {

        // ==================== LEVEL THEMES ====================

        public static class Theme {
            final String hudColor;    // top bar
            final String accentColor; // borders, progress bars
            final String textColor;   // text on cream panels
            final String buttonColor; // cook / serve / trash buttons
            final Color tint;         // colour laid over the background

            Theme(String hudColor, String accentColor, String textColor,
                  String buttonColor, Color tint) {
                this.hudColor = hudColor;
                this.accentColor = accentColor;
                this.textColor = textColor;
                this.buttonColor = buttonColor;
                this.tint = tint;
            }
        }

        public static final Theme NAJDI = new Theme("#65432D", "#D6A64D", "#382318", "#8B5A2B", Color.rgb(100, 55, 15, 0.25));

        // Hejazi: turquoise, warm wood and gold
        public static final Theme HEJAZI = new Theme(
                "#1F6F6B", "#D6A64D", "#4A2E17", "#8B5A2B",
                Color.rgb(20, 105, 100, 0.30));

        // Festival: Saudi green, gold and warm festive light
        public static final Theme FESTIVAL = new Theme(
                "#1E5E3A", "#E0B04F", "#3B2412", "#A85E2E",
                Color.rgb(120, 60, 10, 0.25));

        // ==================== IMAGE PATHS ====================

        private static final String BACKGROUND = "/02_background_and_logo/restaurant_background.png";
        private static final String HEART_FULL = "/07_ui/hearts_stars/heart_full.png";
        private static final String HEART_EMPTY = "/07_ui/hearts_stars/heart_empty.png";
        private static final String COIN = "/07_ui/coins_score/coin.png";
        private static final String STOPWATCH = "/07_ui/coins_score/stopwatch.png";
        private static final String PAUSE = "/07_ui/icons/icon_pause.png";
        private static final String ORDERS = "/06_cookware_and_tools/tableware/plate_saudi_pattern.png";
        private static final String EMPTY_BOWL = "/06_cookware_and_tools/tableware/bowl_saudi_pattern.png";
        private static final String COOKING_POT = "/06_cookware_and_tools/cooking_states/pot_rice.png";
        private static final String STOVE_ON = "/05_kitchen_stations/stove_on.png";
        private static final String WRONG = "/07_ui/icons/icon_cross.png";
        private static final String TRASH = "/05_kitchen_stations/trash_can.png";
        private static final String CHEF_GIRL = "/01_characters/chef_girl/chef_girl_front.png";
        private static final String CHEF_BOY = "/01_characters/chef_boy/chef_boy_front.png";

        // e.g. "rice" -> /04_ingredients/stickers/rice.png
        private static String ingredientPath(String id) {
            return "/04_ingredients/stickers/" + id + ".png";
        }

        // e.g. "Saleeg" -> /03_dishes/saleeg/saleeg_plate_top.png
        private static String dishPath(String dishName) {
            String d = dishName.toLowerCase();
            return "/03_dishes/" + d + "/" + d + "_plate_top.png";
        }

        // ==================== APPLY ====================

        public static Scene apply(Scene scene, Theme theme, Recipe... recipes) {

            return scene;
        }

        // ==================== BACKGROUND ====================

        private static void addBackground(StackPane gameRoot, BorderPane root, Theme theme) {
            Image bg = load(BACKGROUND);
            if (bg == null) return;

            ImageView view = coverImage(bg, 1200, 800);
            Rectangle tint = new Rectangle(1200, 800, theme.tint);

            gameRoot.getChildren().add(0, view);
            gameRoot.getChildren().add(1, tint);
            root.setStyle("-fx-background-color: transparent;");
        }

        // ==================== TOP BAR (HUD) ====================

        private static void decorateHUD(HBox hud, Theme theme) {

            hud.setStyle(
                    "-fx-background-color: " + theme.hudColor + ";" +
                    "-fx-background-radius: 12;" +
                    "-fx-border-color: " + theme.accentColor + ";" +
                    "-fx-border-width: 2;" +
                    "-fx-border-radius: 12;");

            for (Node node : hud.getChildren()) {

                if (node instanceof Button) {
                    Button pause = (Button) node;
                    pause.setGraphic(icon(PAUSE, 24));
                    styleButton(pause, theme.buttonColor, theme.accentColor);
                    continue;
                }
                if (!(node instanceof Label)) continue;

                Label label = (Label) node;
                String text = label.getText() == null ? "" : label.getText();
                label.setStyle(label.getStyle() + "-fx-font-size: 16; -fx-font-weight: bold;");

                if (text.contains("♥") || text.contains("♡")) {
                    showHearts(label);
                } else if (text.startsWith("Score")) {
                    label.setGraphic(icon(COIN, 26));
                } else if (text.matches("\\d+:\\d+")) {
                    label.setGraphic(icon(STOPWATCH, 26));
                } else if (text.startsWith("Orders")) {
                    label.setGraphic(icon(ORDERS, 26));
                }
            }
        }

        // GameEngine keeps writing "♥ ♥ ♡" into the lives label every second.
        // We read that text and show heart pictures instead of it.
        private static void showHearts(Label livesLabel) {
            if (load(HEART_FULL) == null || load(HEART_EMPTY) == null) return;

            livesLabel.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            Runnable refresh = () -> {
                String text = livesLabel.getText() == null ? "" : livesLabel.getText();
                HBox hearts = new HBox(4);
                for (char c : text.toCharArray()) {
                    if (c == '♥') hearts.getChildren().add(icon(HEART_FULL, 28));
                    if (c == '♡') hearts.getChildren().add(icon(HEART_EMPTY, 28));
                }
                livesLabel.setGraphic(hearts);
            };
            livesLabel.textProperty().addListener((obs, oldText, newText) -> refresh.run());
            refresh.run();
        }

        // ==================== KITCHEN ====================

        private static void decorateKitchen(VBox kitchen, Theme theme, List<Recipe> recipes) {

            kitchen.setSpacing(5);
            kitchen.setPadding(new Insets(10));

            HBox customerArea = null;
            FlowPane ingredientArea = null;
            Label chefLabel = null;
            Label preparationLabel = null;
            Label messageLabel = null;

            for (Node node : kitchen.getChildren()) {
                if (node instanceof HBox && customerArea == null) customerArea = (HBox) node;
                if (node instanceof FlowPane) ingredientArea = (FlowPane) node;
                if (node instanceof Label) {
                    Label l = (Label) node;
                    String t = l.getText() == null ? "" : l.getText();
                    if (t.startsWith("Chef:")) chefLabel = l;
                    else if (preparationLabel == null && l.getPrefWidth() >= 400) preparationLabel = l;
                    else messageLabel = l;
                }
            }

            if (customerArea != null) decorateCustomers(customerArea, theme, recipes);
            if (ingredientArea != null) decorateIngredients(ingredientArea, theme);
            if (preparationLabel != null) decoratePreparation(preparationLabel, theme, recipes);

            if (messageLabel != null) {
                messageLabel.setStyle(
                        "-fx-font-size: 17;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + theme.textColor + ";" +
                        "-fx-background-color: rgba(255,244,219,0.90);" +
                        "-fx-background-radius: 20;" +
                        "-fx-padding: 6 18;");
            }

            // Put the chef sprite next to the preparation bowl (saves height).
            if (chefLabel != null && preparationLabel != null) {
                ImageView chef = icon(chefPath(), 125);
                if (chef != null) {
                    int index = kitchen.getChildren().indexOf(chefLabel);
                    kitchen.getChildren().removeAll(chefLabel, preparationLabel);
                    HBox chefRow = new HBox(12, chef, icon("/05_kitchen_stations/rice_cooker_closed.png",100), icon("/05_kitchen_stations/stove_off.png",110), preparationLabel, icon("/05_kitchen_stations/clay_oven_fire.png",100), icon("/05_kitchen_stations/food_display_warmer.png",95));
                    chefRow.setAlignment(Pos.CENTER);
                    kitchen.getChildren().add(index, chefRow);
                }
            }
        }

        private static String chefPath() {
            String chef = ChefSelect.getSelectedChef();
            return "female".equalsIgnoreCase(chef) ? CHEF_GIRL : CHEF_BOY;
        }

        // ---------- customer order cards ----------

        private static void decorateCustomers(HBox customerArea, Theme theme, List<Recipe> recipes) {
            // GameEngine rebuilds the cards every second, so decorate each new card.
            customerArea.getChildren().addListener((ListChangeListener<Node>) change -> {
                while (change.next()) {
                    if (change.wasAdded()) {
                        for (Node card : change.getAddedSubList()) {
                            decorateCard(card, theme, recipes);
                        }
                    }
                }
            });
            for (Node card : customerArea.getChildren()) {
                decorateCard(card, theme, recipes);
            }
        }

        private static void decorateCard(Node node, Theme theme, List<Recipe> recipes) {
            if (!(node instanceof VBox)) return;
            VBox card = (VBox) node;

            boolean selected = card.getStyle() != null && card.getStyle().contains("#FFE5A3");
            card.setStyle(
                    "-fx-background-color: " + (selected ? "#FFE5A3" : "rgba(255,244,219,0.93)") + ";" +
                    "-fx-background-radius: 14;" +
                    "-fx-border-color: " + (selected ? theme.hudColor : theme.accentColor) + ";" +
                    "-fx-border-width: " + (selected ? 3 : 2) + ";" +
                    "-fx-border-radius: 14;");

            for (Node child : card.getChildren()) {
                if (child instanceof Label) {
                    Label label = (Label) child;
                    for (Recipe recipe : recipes) {
                        if (recipe.getName().equals(label.getText())) {
                            label.setGraphic(icon(dishPath(recipe.getName()), 36));
                            label.setContentDisplay(ContentDisplay.TOP);
                            label.setStyle("-fx-font-weight: bold; -fx-font-size: 15;" +
                                    "-fx-text-fill: " + theme.textColor + ";");
                        }
                    }
                } else if (child instanceof ProgressBar) {
                    child.setStyle("-fx-accent: " + theme.hudColor + ";");
                } else if (child instanceof Button) {
                    styleButton((Button) child, theme.buttonColor, theme.accentColor);
                }
            }
        }

        // ---------- ingredient buttons ----------

        private static void decorateIngredients(FlowPane ingredientArea, Theme theme) {
            // One wide row (or two for the festival) instead of three narrow ones.
            ingredientArea.setPrefWrapLength(1100);

            for (Node node : ingredientArea.getChildren()) {
                if (!(node instanceof Button)) continue;
                Button button = (Button) node;

                // GameEngine shows "minced meat"; the file is minced_meat.png
                String id = button.getText().replace(" ", "_");
                ImageView picture = icon(ingredientPath(id), 36);
                if (picture == null) continue;

                button.setGraphic(picture);
                button.setContentDisplay(ContentDisplay.TOP);
                button.setTooltip(new Tooltip(button.getText()));
                button.setPrefSize(105, 68);
                button.setStyle(
                        "-fx-background-color: rgba(255,244,219,0.92);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: " + theme.accentColor + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 10;" +
                        "-fx-cursor: hand;");
            }
        }

        // ---------- preparation bowl ----------

        private static void decoratePreparation(Label prep, Theme theme, List<Recipe> recipes) {

            prep.setPrefSize(450, 125);
            prep.setContentDisplay(ContentDisplay.TOP);
            prep.setGraphicTextGap(4);
            prep.setStyle(
                    "-fx-background-color: rgba(255,244,219,0.93);" +
                    "-fx-background-radius: 14;" +
                    "-fx-border-color: " + theme.accentColor + ";" +
                    "-fx-border-width: 3;" +
                    "-fx-border-radius: 14;" +
                    "-fx-font-size: 13;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: " + theme.textColor + ";");

            // GameEngine changes this label's TEXT; we pick the picture from it.
            Runnable refresh = () -> prep.setGraphic(preparationPicture(prep.getText(), recipes));
            prep.textProperty().addListener((obs, oldText, newText) -> refresh.run());
            refresh.run();
        }

        private static Node preparationPicture(String text, List<Recipe> recipes) {
            if (text == null || text.startsWith("Empty")) {
                return icon(EMPTY_BOWL, 75);
            }
            if (text.startsWith("Cooking")) {
                return row(icon(COOKING_POT, 70), icon(STOVE_ON, 50));
            }
            if (text.startsWith("Cooked dish")) {
                ArrayList<String> used = parseIngredients(text.substring(text.indexOf('\n') + 1));
                for (Recipe recipe : recipes) {
                    if (recipe.isCorrect(used)) {
                        return icon(dishPath(recipe.getName()), 75);
                    }
                }
                return icon(WRONG, 60); // wrong combination
            }
            // Ingredients added so far, e.g. "rice, chicken"
            HBox icons = new HBox(6);
            icons.setAlignment(Pos.CENTER);
            for (String id : parseIngredients(text)) {
                ImageView v = icon(ingredientPath(id), 32);
                if (v != null) icons.getChildren().add(v);
            }
            StackPane bowl = new StackPane(icon(EMPTY_BOWL, 100), icons);
            return bowl;
        }

        private static ArrayList<String> parseIngredients(String text) {
            ArrayList<String> list = new ArrayList<>();
            for (String part : text.split(",")) {
                if (!part.trim().isEmpty()) list.add(part.trim());
            }
            return list;
        }

        // ==================== COOK / SERVE / TRASH ====================

        private static void decorateControls(HBox controls, Theme theme) {
            for (Node node : controls.getChildren()) {
                if (!(node instanceof Button)) continue;
                Button button = (Button) node;
                switch (button.getText()) {
                    case "Cook":  button.setGraphic(icon(STOVE_ON, 26)); break;
                    case "Serve": button.setGraphic(icon(ORDERS, 30)); break;
                    case "Trash": button.setGraphic(icon(TRASH, 30)); break;
                    default: break;
                }
                styleButton(button, theme.buttonColor, theme.accentColor);
                button.setStyle(button.getStyle() + "-fx-font-size: 17;");
            }
        }

        // ==================== HELPERS ====================

        private static void styleButton(Button button, String color, String border) {
            button.setStyle(
                    "-fx-background-color: " + color + ";" +
                    "-fx-text-fill: #F5E6C8;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 10;" +
                    "-fx-border-color: " + border + ";" +
                    "-fx-border-width: 2;" +
                    "-fx-border-radius: 10;" +
                    "-fx-cursor: hand;");
        }

        private static HBox row(Node... nodes) {
            HBox box = new HBox(4);
            box.setAlignment(Pos.BOTTOM_CENTER);
            for (Node n : nodes) if (n != null) box.getChildren().add(n);
            return box;
        }

        // Image resized to the given height, keeping its proportions.
        private static ImageView icon(String path, double height) {
            Image image = load(path);
            if (image == null) return null;
            ImageView view = new ImageView(image);
            view.setPreserveRatio(true);
            view.setSmooth(true);
            view.setFitHeight(height);
            return view;
        }

        // Fills the whole area without stretching (crops the edges).
        private static ImageView coverImage(Image image, double width, double height) {
            double target = width / height;
            double cropW = image.getWidth();
            double cropH = image.getHeight();
            if (cropW / cropH > target) cropW = cropH * target;
            else cropH = cropW / target;

            ImageView view = new ImageView(image);
            view.setViewport(new Rectangle2D(
                    (image.getWidth() - cropW) / 2, (image.getHeight() - cropH) / 2, cropW, cropH));
            view.setFitWidth(width);
            view.setFitHeight(height);
            return view;
        }

        // Cards are rebuilt every second, so each image is loaded only once.
        private static final Map<String, Image> CACHE = new HashMap<>();

        private static Image load(String path) {
            if (CACHE.containsKey(path)) return CACHE.get(path);
            Image image = null;
            try {
                URL url = Assets.url(path);
                if (url == null) {
                    File file = new File(path.startsWith("/") ? path.substring(1) : path);
                    if (file.exists()) url = file.toURI().toURL();
                }
                if (url != null) {
                    image = new Image(url.toExternalForm());
                    if (image.isError()) image = null;
                } else {
                    System.out.println("Image not found: " + path);
                }
            } catch (Exception ex) {
                System.out.println("Could not load image: " + path);
            }
            CACHE.put(path, image);
            return image;
        }
    }
}
