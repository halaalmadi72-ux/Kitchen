package kitchenpanicmainpage;


import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Core gameplay for all three levels.
 *
 * Kitchen layout, station positions and the main menu are unchanged. What this
 * class adds on top of the original game:
 *  - a food-waste system (wasted ingredient portions, spoilage, put-back, zero-waste bonus),
 *  - difficulty that scales per level (see LevelConfig),
 *  - Saudi heritage content (level introductions, recipe book, results screen),
 *  - a more polished HUD, customer cards, feedback animations, pause and results screens.
 */
public class GameEngine {

    private static final int MAX_BOWL = 6;

    private LevelConfig config;

    private Stage stage;
    private Scene previousScene;

    private int lives;
    private int score;
    private int timeLeft;
    private int completedOrders;
    private int cookingTime;
    private int cookTotal;
    private int holdLeft;

    private boolean paused;
    private boolean gameEnded;
    private boolean cooking;
    private boolean cooked;
    private boolean introShowing;

    // ---- food-waste tracking (the heart of the game's message) ----
    private int wastedUnits;     // ingredient portions thrown away or spoiled
    private int usedUnits;       // ingredient portions that left the bowl
    private int wrongDishes;
    private int trashedDishes;
    private int spoiledDishes;
    private int streak;
    private int bestStreak;
    private int orderPoints;     // points earned from served orders
    private final Map<String, Integer> servedCount = new LinkedHashMap<>();

    private ArrayList<Customer> customers = new ArrayList<>();
    private ArrayList<String> selectedIngredients = new ArrayList<>();

    private Customer selectedCustomer;
    private final Map<Customer, String> portraits = new java.util.WeakHashMap<>();
    private static final String[] PEOPLE = {"saudi_man","teen_girl_abaya","little_boy","grandma","grandpa","woman_green_hijab","boy_hoodie","girl_white_hijab","little_girl_braids"};
    private static final String[] INGREDIENT_IDS = {"rice","chicken","tomatoes","spices","crushed_wheat","yogurt","onions","milk","dough","eggs","minced_meat","green_onions","whole_wheat_flour","dates","honey","ghee"};

    private Random random = new Random();
    private Timeline timer;
    private StackPane gameRoot;
    private Pane roomPane;
    private VBox pauseOverlay;
    private StackPane introOverlay;
    private StackPane bookOverlay;
    private int arrivalDelay;
    private int rushCountdown;
    private final java.util.Set<Customer> animated = new java.util.HashSet<>();
    private static java.util.function.Consumer<Stage> mainMenuAction;
    public static void setMainMenuAction(java.util.function.Consumer<Stage> action) { mainMenuAction = action; }

    // HUD
    private HBox heartsBox;
    private ImageView heartFull;
    private ImageView heartEmpty;
    private Label scoreLabel;
    private Label timerLabel;
    private Label ordersLabel;
    private Label wasteLabel;
    private ProgressBar wasteBar;
    private HBox streakChip;
    private Label streakLabel;
    private Label messageLabel;

    private HBox customerArea;
    private Pane ingredientArea;
    private final Map<String, Button> slotButtons = new HashMap<>();
    private final Map<String, ImageView> slotBadges = new HashMap<>();
    private final Map<String, Boolean> slotHints = new HashMap<>();
    private final java.util.ArrayDeque<Recipe> orderBag = new java.util.ArrayDeque<>();
    private Recipe lastOrder;
    private StackPane bowlArt;
    private ImageView stoveArt;

    private Group steamGroup;
    private final java.util.List<Animation> steamAnims = new ArrayList<>();
    private ProgressBar cookBar;
    private Timeline cookAnim;
    private VBox freshBox;
    private ProgressBar freshBar;
    private Button cookButton;
    private Button serveButton;
    private Button trashButton;
    private Button pauseButton;

    public GameEngine(LevelConfig config) {
        this.config = config;
    }

    // ==================== CREATE GAME SCENE ====================

    public Scene createScene(Stage stage, Scene previousScene) {

        this.stage = stage;
        this.previousScene = previousScene;

        resetGame();

        final double W = 1507, H = 991;
        Pane room = new Pane(); room.setPrefSize(W, H); room.setMinSize(W, H); room.setMaxSize(W, H);
        roomPane = room;
        String region = config.getLevelNumber() == 1 ? "najdi" : config.getLevelNumber() == 2 ? "hejazi" : "festival";
        place(room, art("/08_level_backgrounds/" + region + ".jpg", W, H), 0, 0);

        // Live HUD and controls cover the baked-in sample values of the background art.
        HBox hud = createHUD(); hud.setPrefSize(1495, 55); place(room, hud, 6, 5);
        customerArea = new HBox(12); customerArea.setAlignment(Pos.BOTTOM_CENTER);
        customerArea.setPrefSize(1120, 252); customerArea.setMinSize(1120, 252); place(room, customerArea, 193, 68);
        ingredientArea = new Pane(); boolean festival = config.getLevelNumber() == 3;
        ingredientArea.setPrefSize(festival ? 950 : 910, festival ? 255 : 248);
        createIngredientButtons(); place(room, ingredientArea, festival ? 280 : 299, festival ? 452 : 440);

        stoveArt = art("/05_kitchen_stations/stove_off.png", 220, 104); place(room, stoveArt, 480, 327);
        buildSteam(); place(room, steamGroup, 575, 330);
        cookBar = new ProgressBar(0); cookBar.getStyleClass().add("kp-bar"); cookBar.setPrefSize(170, 16);
        cookBar.setStyle("-fx-accent: #f0a53a;"); cookBar.setVisible(false); cookBar.setMouseTransparent(true);
        place(room, cookBar, 500, 306);
        stoveArt.setOnMouseClicked(e -> cookDish()); stoveArt.setCursor(javafx.scene.Cursor.HAND);

        bowlArt = new StackPane(); bowlArt.setPrefSize(120, 80); bowlArt.setMouseTransparent(true); place(room, bowlArt, 1100, 737);
        buildFreshness(); place(room, freshBox, 1085, 820);

        messageLabel = new Label();
        messageLabel.setPrefWidth(600); messageLabel.setMinWidth(600); messageLabel.setMaxWidth(600);
        messageLabel.setAlignment(Pos.CENTER);
        say("Welcome, chef!", "info");
        place(room, messageLabel, 453, 850);

        Button bin = new Button(); bin.setPrefSize(100, 130); bin.setOpacity(0); bin.setFocusTraversable(false);
        bin.setOnAction(e -> discardDish()); bin.setTooltip(new Tooltip("Trash the bowl (Delete)")); place(room, bin, 98, 400);
        HBox controls = createControls(); controls.setPrefSize(W, 103); place(room, controls, 0, 888);

        Group scaled = new Group(room);
        gameRoot = new StackPane(scaled); gameRoot.setStyle("-fx-background-color:#382318;" + GameUI.FONT);
        Scene scene = new Scene(gameRoot, 1200, 790);
        java.net.URL css = Assets.url("/style.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
        javafx.beans.binding.DoubleBinding scale = javafx.beans.binding.Bindings.createDoubleBinding(
                () -> Math.min(gameRoot.getWidth() / W, gameRoot.getHeight() / H), gameRoot.widthProperty(), gameRoot.heightProperty());
        scaled.scaleXProperty().bind(scale); scaled.scaleYProperty().bind(scale);

        scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, e -> {
            if (gameEnded) return;
            if (introShowing) {
                if (e.getCode() == javafx.scene.input.KeyCode.ENTER || e.getCode() == javafx.scene.input.KeyCode.SPACE) { startLevel(); e.consume(); }
                return;
            }
            if (bookOverlay != null) {
                if (e.getCode() == javafx.scene.input.KeyCode.ESCAPE) { closeRecipes(); e.consume(); }
                return;
            }
            switch (e.getCode()) {
                case ESCAPE: togglePause(); break;
                case C: cookDish(); break;
                case S: serveDish(); break;
                case DELETE: case BACK_SPACE: discardDish(); break;
                default: return;
            }
            e.consume();
        });

        addCustomer();
        arrivalDelay = nextArrivalDelay();
        rushCountdown = config.getRushInterval();

        updateCustomers();
        updateHUD();
        updatePreparation();
        buildIntro();

        // Start only when this scene is displayed; detach listener on exit.
        javafx.beans.value.ChangeListener<Scene> listener = new javafx.beans.value.ChangeListener<Scene>() {
            public void changed(javafx.beans.value.ObservableValue<? extends Scene> obs, Scene oldScene, Scene newScene) {
                if (newScene == scene) { startTimer(); SoundManager.playMusic("/sounds/" + region + ".mp3"); }
                if (oldScene == scene && newScene != scene) {
                    if (timer != null) timer.stop();
                    if (cookAnim != null) cookAnim.stop();
                    for (Animation a : steamAnims) a.stop();
                    SoundManager.playMusic("/sounds/music.mp3");
                    stage.sceneProperty().removeListener(this);
                }
            }
        };
        stage.sceneProperty().addListener(listener);

        return scene;
    }

    private Scene restartScene() {
        switch (config.getLevelNumber()) {
            case 1: return new NajdiLevel().createScene(stage, previousScene);
            case 2: return new HejaziLevel().createScene(stage, previousScene);
            default: return new FestivalLevel().createScene(stage, previousScene);
        }
    }

    // ==================== RESET GAME ====================

    private void resetGame() {

        if (timer != null) {
            timer.stop();
        }

        lives = config.getLives();
        score = 0;
        wastedUnits = 0;
        usedUnits = 0;
        wrongDishes = 0;
        trashedDishes = 0;
        spoiledDishes = 0;
        streak = 0;
        bestStreak = 0;
        orderPoints = 0;
        servedCount.clear();
        animated.clear();
        timeLeft = config.getDuration();
        completedOrders = 0;
        cookingTime = 0;
        holdLeft = 0;

        paused = false;
        gameEnded = false;
        cooking = false;
        cooked = false;
        introShowing = true;

        customers.clear();
        orderBag.clear(); lastOrder = null;
        selectedIngredients.clear();

        selectedCustomer = null;
    }

    // ==================== FOOD-WASTE HELPERS ====================

    private int wastePercent() {
        return Math.min(100, (int) Math.round(wastedUnits * 100.0 / config.getWasteLimit()));
    }

    private boolean wasteLimitReached() {
        return wastedUnits >= config.getWasteLimit();
    }

    /** Records ingredient portions that were thrown away, spoiled or served wrongly. */
    private void addWaste(int units) {
        wastedUnits += units;
        usedUnits += units;
        streak = 0;
    }

    // ==================== GAME HUD ====================

    private HBox createHUD() {

        // Level title + difficulty tag
        Label levelName = new Label(config.getLevelName().toUpperCase(Locale.ROOT));
        levelName.setStyle(GameUI.FONT + "-fx-text-fill: #fff0d2; -fx-font-size: 21px; -fx-font-weight: bold;"
                + "-fx-effect: dropshadow(gaussian, #1f120a, 3, 0.8, 0, 2);");
        int lvl = config.getLevelNumber();
        String tagColour = lvl == 1 ? "#4f8a3b" : lvl == 2 ? "#c58a1e" : "#b2412f";
        Label tag = new Label(Heritage.difficulty(lvl));
        tag.setStyle(GameUI.FONT + "-fx-background-color: " + tagColour + "; -fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold;"
                + "-fx-background-radius: 9; -fx-padding: 2 9;");
        HBox title = new HBox(10, levelName, tag); title.setAlignment(Pos.CENTER_LEFT); title.setMinWidth(310);

        // Hearts
        heartFull = GameUI.icon("/07_ui/hearts_stars/heart_full.png", 32, 28);
        heartEmpty = GameUI.icon("/07_ui/hearts_stars/heart_empty.png", 32, 28);
        heartsBox = new HBox(4); heartsBox.setAlignment(Pos.CENTER);
        for (int i = 0; i < config.getLives(); i++) heartsBox.getChildren().add(GameUI.icon("/07_ui/hearts_stars/heart_full.png", 32, 28));
        HBox heartsChip = chip(heartsBox);

        scoreLabel = chipLabel(); timerLabel = chipLabel(); ordersLabel = chipLabel();
        HBox scoreChip = chip(GameUI.icon("/07_ui/coins_score/coin.png", 28, 28), scoreLabel); scoreChip.setMinWidth(150);
        HBox timeChip = chip(GameUI.icon("/07_ui/coins_score/stopwatch.png", 25, 28), timerLabel); timeChip.setMinWidth(112);
        HBox ordersChip = chip(GameUI.icon("/07_ui/icons/icon_check.png", 26, 26), ordersLabel); ordersChip.setMinWidth(128);

        streakLabel = chipLabel(); streakLabel.setStyle(streakLabel.getStyle() + "-fx-text-fill: #ffd86b;");
        streakChip = chip(streakLabel); streakChip.setMinWidth(120); streakChip.setOpacity(0);

        // Food-waste meter
        wasteLabel = new Label("Food waste");
        wasteLabel.setStyle(GameUI.FONT + "-fx-text-fill: #fff0d2; -fx-font-size: 13px; -fx-font-weight: bold;");
        wasteBar = new ProgressBar(0); wasteBar.getStyleClass().add("kp-bar"); wasteBar.setPrefSize(120, 16);
        HBox wasteChip = chip(GameUI.icon("/05_kitchen_stations/trash_can.png", 24, 28), wasteLabel, wasteBar);
        wasteChip.setSpacing(8); wasteChip.setMinWidth(300);
        Tooltip.install(wasteChip, new Tooltip("Food waste: ingredient portions thrown away or served wrongly.\nIf the bar fills up, the kitchen is closed!"));

        pauseButton = new Button(); pauseButton.setFocusTraversable(false);
        pauseButton.setGraphic(GameUI.icon("/07_ui/icons/icon_pause.png", 36, 36));
        pauseButton.setStyle("-fx-background-color: transparent; -fx-padding: 0; -fx-cursor: hand;");
        pauseButton.setTooltip(new Tooltip("Pause (Esc)"));
        pauseButton.hoverProperty().addListener((o, a, b) -> { pauseButton.setScaleX(b ? 1.1 : 1); pauseButton.setScaleY(b ? 1.1 : 1); });
        pauseButton.setOnAction(e -> togglePause());

        HBox hud = new HBox(16);
        hud.setAlignment(Pos.CENTER);
        hud.setPadding(new Insets(6, 14, 6, 14));
        hud.getChildren().addAll(title, heartsChip, scoreChip, timeChip, ordersChip, streakChip, wasteChip, pauseButton);
        hud.setStyle("-fx-background-color: linear-gradient(to bottom, #7b4b2d, #4a2b19);"
                + "-fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: #c99443; -fx-border-width: 2;"
                + "-fx-effect: dropshadow(gaussian, rgba(20,10,5,0.6), 10, 0.2, 0, 3);");
        return hud;
    }

    private HBox chip(Node... nodes) {
        HBox c = new HBox(8, nodes);
        c.setAlignment(Pos.CENTER);
        c.setPadding(new Insets(3, 14, 3, 12));
        c.setStyle("-fx-background-color: rgba(30,16,8,0.45); -fx-background-radius: 16;"
                + "-fx-border-color: rgba(227,166,56,0.45); -fx-border-radius: 16; -fx-border-width: 1;");
        return c;
    }

    private Label chipLabel() {
        Label l = new Label();
        l.setStyle(GameUI.FONT + "-fx-text-fill: #fff6e0; -fx-font-size: 18px; -fx-font-weight: bold;");
        return l;
    }

    // ==================== KITCHEN LAYOUT ====================

    private void place(Pane pane, Node node, double x, double y) {
        node.setLayoutX(x); node.setLayoutY(y); pane.getChildren().add(node);
    }
    private ImageView art(String path, double w, double h) {
        ImageView v = AccountArt.image(path, w, h); v.setPreserveRatio(false); return v;
    }

    private String unlockLevelName(int index) {
        return index < 12 ? "Hejazi Kitchen" : "Saudi Food Festival";
    }

    private void createIngredientButtons() {
        double w = ingredientArea.getPrefWidth(), h = ingredientArea.getPrefHeight();
        for (int i = 0; i < INGREDIENT_IDS.length; i++) {
            final String id = INGREDIENT_IDS[i]; final int index = i; boolean enabled = i < config.getUnlockedIngredientCount();
            double cx = w * (0.105 + (i % 8) * 0.113), cy = h * (i < 8 ? 0.245 : 0.65);
            double bw = w * .105, bh = h * .36;
            Button hit = new Button(); hit.setPrefSize(bw, bh); hit.setMinSize(bw, bh); hit.setFocusTraversable(false);
            hit.setTooltip(new Tooltip(Heritage.displayName(id) + (enabled ? "" : "\nUnlocks in " + unlockLevelName(index))));
            hit.setOnAction(e -> { if (enabled) addIngredient(id); else say(Heritage.displayName(id) + " unlocks in " + unlockLevelName(index) + ".", "warn"); });
            slotButtons.put(id, hit);
            slotHints.put(id, Boolean.FALSE);
            hit.hoverProperty().addListener((o, a, b) -> styleSlot(id));
            styleSlot(id);
            place(ingredientArea, hit, cx - w * .0525, cy - h * .18);

            ImageView badge = GameUI.icon("/07_ui/icons/icon_check.png", 26, 26);
            badge.setMouseTransparent(true); badge.setVisible(false);
            badge.setEffect(new DropShadow(4, Color.web("#1f120a")));
            place(ingredientArea, badge, cx + w * .0525 - 30, cy - h * .18 - 2);
            slotBadges.put(id, badge);

            if (!enabled) {
                Rectangle veil = new Rectangle(bw, bh, Color.rgb(40, 24, 14, 0.55));
                veil.setArcWidth(16); veil.setArcHeight(16); veil.setMouseTransparent(true);
                place(ingredientArea, veil, cx - w * .0525, cy - h * .18);
                ImageView lock = GameUI.icon("/07_ui/icons/icon_lock_closed.png", 26, 32);
                lock.setMouseTransparent(true);
                place(ingredientArea, lock, cx - 13, cy - 16);
            }
        }
    }

    private void styleSlot(String id) {
        Button b = slotButtons.get(id);
        if (b == null) return;
        boolean hint = Boolean.TRUE.equals(slotHints.get(id));
        String s = "-fx-padding: 0; -fx-cursor: hand; -fx-background-radius: 14;";
        if (hint) {
            s += "-fx-background-color: rgba(255,224,120,0.20); -fx-border-color: #ffd54a; -fx-border-width: 3; -fx-border-radius: 14;";
            b.setEffect(GameUI.glow("#ffd54a", 14));
        } else {
            s += b.isHover() ? "-fx-background-color: rgba(255,244,214,0.20);" : "-fx-background-color: transparent;";
            b.setEffect(null);
        }
        b.setStyle(s);
    }

    /** Refreshes the check marks on added ingredients and the Level 1 hint glow. */
    private void refreshSlots() {
        Recipe wanted = selectedCustomer == null ? null : selectedCustomer.getOrder();
        int unlocked = config.getUnlockedIngredientCount();
        for (int i = 0; i < INGREDIENT_IDS.length; i++) {
            String id = INGREDIENT_IDS[i];
            boolean added = selectedIngredients.contains(id);
            ImageView badge = slotBadges.get(id);
            if (badge != null) badge.setVisible(added);
            boolean hint = config.showsIngredientHints() && wanted != null && !added && i < unlocked
                    && !cooking && !cooked && wanted.getIngredients().contains(id);
            if (!Boolean.valueOf(hint).equals(slotHints.get(id))) { slotHints.put(id, hint); styleSlot(id); }
        }
    }

    private void addIngredient(String ingredient) {

        if (paused || gameEnded || cooking || cooked || introShowing) {
            return;
        }

        String nice = Heritage.displayName(ingredient);

        // Clicking an ingredient again puts it back: nothing is wasted.
        if (selectedIngredients.contains(ingredient)) {
            selectedIngredients.remove(ingredient);
            SoundManager.playEffect("/sounds/select.wav");
            say("Put back " + nice + ". Nothing wasted!", "info");
            updatePreparation();
            return;
        }
        if (selectedIngredients.size() >= MAX_BOWL) {
            say("The bowl is full! Put an ingredient back or trash the bowl.", "warn");
            return;
        }
        selectedIngredients.add(ingredient);
        SoundManager.playEffect("/sounds/select.wav");

        updatePreparation();
        say(nice + " added.  (Click it again to put it back.)", "info");
    }

    // ==================== STOVE ART ====================

    private void buildSteam() {
        steamGroup = new Group();
        steamGroup.setMouseTransparent(true);
        steamGroup.setVisible(false);
        for (int i = 0; i < 4; i++) {
            Circle puff = new Circle(10 + (i % 2) * 3, Color.rgb(255, 250, 236, 0.55));
            puff.setCenterX(i * 34 - 50); puff.setCenterY(0);
            puff.setEffect(new javafx.scene.effect.GaussianBlur(6));
            steamGroup.getChildren().add(puff);
            // One independent endless animation per puff.
            Timeline rise = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(puff.translateYProperty(), 10), new KeyValue(puff.opacityProperty(), 0.9)),
                    new KeyFrame(Duration.millis(1500), new KeyValue(puff.translateYProperty(), -42), new KeyValue(puff.opacityProperty(), 0.0)));
            rise.setCycleCount(Animation.INDEFINITE);
            rise.setDelay(Duration.millis(i * 330));
            steamAnims.add(rise);
        }
    }

    private void setSteam(boolean on) {
        for (Animation a : steamAnims) {
            if (on) a.play(); else a.pause();
        }
    }

    private void buildFreshness() {
        Label l = new Label("FRESHNESS");
        l.setStyle(GameUI.FONT + "-fx-text-fill: #fff0d2; -fx-font-size: 11px; -fx-font-weight: bold;"
                + "-fx-effect: dropshadow(gaussian, #1f120a, 3, 0.9, 0, 1);");
        freshBar = new ProgressBar(1); freshBar.getStyleClass().add("kp-bar"); freshBar.setPrefSize(130, 14);
        freshBox = new VBox(2, l, freshBar);
        freshBox.setAlignment(Pos.CENTER);
        freshBox.setMouseTransparent(true);
        freshBox.setVisible(false);
    }

    // ==================== CUSTOMER MANAGEMENT ====================

    private void addCustomer() {

        if (customers.size() >= config.getMaxCustomers()) {
            return;
        }

        if (orderBag.isEmpty()) {
            ArrayList<Recipe> recipes = config.getRecipes();
            java.util.Collections.shuffle(recipes, random);
            if (recipes.size() > 1 && recipes.get(0) == lastOrder) java.util.Collections.swap(recipes, 0, 1);
            orderBag.addAll(recipes);
        }
        Recipe order = orderBag.removeFirst(); lastOrder = order;

        boolean vip = random.nextDouble() < config.getVipChance();
        double patience = config.getCustomerPatience();
        double v = config.getPatienceVariance();
        if (v > 0) patience *= 1 - v + random.nextDouble() * 2 * v;
        if (vip) patience *= 0.6;

        Customer customer = new Customer(order, (int) Math.round(patience), vip);

        customers.add(customer);
        SoundManager.playEffect("/sounds/arrival.wav");
    }

    private double customerCenterX(int index) {
        int n = Math.max(1, customers.size());
        double total = n * 250 + (n - 1) * 12;
        double start = 193 + (1120 - total) / 2;
        return start + index * 262 + 125;
    }

    private void updateCustomers() {
        customerArea.getChildren().clear();
        for (Customer customer : customers) {
            String person = portraits.computeIfAbsent(customer, c -> PEOPLE[random.nextInt(PEOPLE.length)]);
            String dish = customer.getOrder().getName().toLowerCase(Locale.ROOT);
            double progress = customer.getPatienceProgress();
            boolean selected = customer == selectedCustomer;

            Label name = new Label(customer.getOrder().getName());
            name.setStyle(GameUI.FONT + "-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #382318;");
            ProgressBar patience = new ProgressBar(progress);
            patience.getStyleClass().add("kp-bar");
            patience.setPrefSize(150, 14);
            patience.setStyle("-fx-accent: " + (progress < 0.25 ? "#c9473a" : progress < 0.55 ? "#e0a22f" : "#6aa44c") + ";");

            VBox nameBox = new VBox(1, name);
            nameBox.setAlignment(Pos.CENTER_LEFT);
            if (config.showsIngredientHints()) {
                HBox stickers = new HBox(2);
                for (String ing : customer.getOrder().getIngredients()) {
                    ImageView s = GameUI.icon("/04_ingredients/stickers/" + ing + ".png", 26, 22);
                    Tooltip.install(s, new Tooltip(Heritage.displayName(ing)));
                    stickers.getChildren().add(s);
                }
                nameBox.getChildren().add(stickers);
            }
            HBox orderLine = new HBox(8, AccountArt.image("/03_dishes/" + dish + "/" + dish + "_plate_top.png", 48, 42), nameBox);
            orderLine.setAlignment(Pos.CENTER);
            VBox bubble = new VBox(5);
            if (customer.isVip()) {
                Label vip = new Label("VIP  ×2 POINTS");
                vip.setStyle(GameUI.FONT + "-fx-background-color: #e3a638; -fx-text-fill: #3b2410; -fx-font-size: 10px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 1 8;");
                bubble.getChildren().add(vip);
            }
            bubble.getChildren().addAll(orderLine, patience);
            bubble.setAlignment(Pos.CENTER);
            bubble.setPadding(new Insets(7, 12, 8, 12));
            bubble.setMinWidth(205);
            String border = selected ? "#62a744" : customer.isVip() ? "#e3a638" : "#b47b38";
            bubble.setStyle("-fx-background-color: linear-gradient(to bottom, #fffaea, #fbe9c0); -fx-background-radius: 16; -fx-border-radius: 16; -fx-border-width: "
                    + (selected ? 4 : 2.5) + "; -fx-border-color: " + border + ";"
                    + "-fx-effect: dropshadow(gaussian, " + (selected ? "rgba(98,167,68,0.85)" : "rgba(30,16,8,0.55)") + ", " + (selected ? 16 : 8) + ", 0.25, 0, 3);");
            Polygon tail = new Polygon(0, 0, 18, 0, 9, 11);
            tail.setFill(Color.web("#fbe9c0"));
            ImageView portrait = AccountArt.image("/01_characters/" + person + "/" + person + "_front.png", 165, 155);
            if (progress < 0.25) portrait.setEffect(GameUI.glow("#d03a2a", 20));
            VBox guest = new VBox(0, bubble, tail, portrait);
            guest.setAlignment(Pos.BOTTOM_CENTER);
            guest.setPrefWidth(250);
            guest.setMinWidth(250);
            guest.setCursor(javafx.scene.Cursor.HAND);
            guest.setOnMouseClicked(e -> {
                if (paused || gameEnded || introShowing || !customers.contains(customer)) return;
                selectedCustomer = customer;
                if (cooked) serveDish();
                else { say("Preparing " + customer.getOrder().getName() + " for this guest.", "info"); updateCustomers(); }
            });
            customerArea.getChildren().add(guest);
            if (animated.add(customer)) { FadeTransition fade = new FadeTransition(Duration.millis(350), guest); fade.setFromValue(0); fade.setToValue(1); fade.play(); }
        }
        refreshSlots();
    }

    // ==================== GAME CONTROLS ====================

    private HBox createControls() {

        cookButton = GameUI.artButton("Cook  [C]", "green", 172, 70);
        serveButton = GameUI.artButton("Serve  [S]", "green", 172, 70);
        trashButton = GameUI.artButton("Trash  [Del]", "red", 172, 70);
        Button recipes = GameUI.artButton("Recipe Book", "brown", 172, 70);

        cookButton.setOnAction(e -> cookDish());
        serveButton.setOnAction(e -> serveDish());
        trashButton.setOnAction(e -> discardDish());
        recipes.setOnAction(e -> showRecipes());

        HBox controls = new HBox(34);
        controls.setAlignment(Pos.CENTER);
        controls.getChildren().addAll(recipes, cookButton, serveButton, trashButton);
        controls.setPadding(new Insets(10, 5, 8, 5));
        controls.setStyle("-fx-background-color: linear-gradient(to bottom, #4a2c1a, #2c1a10); -fx-border-color: #c99443; -fx-border-width: 2 0 0 0;");
        return controls;
    }

    // ==================== MESSAGES ====================

    /** Shows a short message. kind: "info", "ok", "warn" or "bad". */
    private void say(String text, String kind) {
        if (messageLabel == null) return;
        String bg, border, fg;
        switch (kind) {
            case "ok":   bg = "#e3f2cf"; border = "#5f9b3c"; fg = "#1f3f12"; break;
            case "warn": bg = "#ffe9b8"; border = "#d49a32"; fg = "#5a3600"; break;
            case "bad":  bg = "#ffd9cf"; border = "#b74736"; fg = "#5e1a10"; break;
            default:     bg = "#fff0d2"; border = "#b8884a"; fg = "#382318"; break;
        }
        messageLabel.setText(text);
        messageLabel.setStyle(GameUI.FONT + "-fx-background-color: " + bg + "; -fx-text-fill: " + fg + "; -fx-font-size: 14px; -fx-font-weight: bold;"
                + "-fx-padding: 7 14; -fx-background-radius: 14; -fx-border-radius: 14; -fx-border-width: 2; -fx-border-color: " + border + ";"
                + "-fx-effect: dropshadow(gaussian, rgba(20,10,5,0.5), 6, 0.2, 0, 2);");
    }

    // ==================== RECIPE BOOK ====================

    private StackPane makeOverlay(Node card) {
        StackPane o = new StackPane(card);
        o.setAlignment(Pos.CENTER);
        o.setStyle("-fx-background-color: rgba(28,16,9,0.82);");
        StackPane.setAlignment(card, Pos.CENTER);
        return o;
    }

    private Label sectionTitle(String text) {
        Label l = new Label(text);
        l.setStyle(GameUI.FONT + "-fx-text-fill: #8a5a22; -fx-font-size: 12px; -fx-font-weight: bold; -fx-letter-spacing: 1;");
        return l;
    }

    private String cardStyle() {
        return "-fx-background-color: linear-gradient(to bottom, #fff4d9, #f1d5a0); -fx-background-radius: 22; -fx-border-radius: 22;"
                + "-fx-border-color: #9c602b; -fx-border-width: 5; -fx-effect: dropshadow(gaussian, #1a0d06, 24, 0.35, 0, 6);";
    }

    private Label banner(String text, double size) {
        Label l = new Label(text);
        l.setStyle(GameUI.FONT + "-fx-background-color: #304b20; -fx-border-color: #d5a84b; -fx-border-width: 3; -fx-background-radius: 10; -fx-border-radius: 10;"
                + "-fx-text-fill: #fff3d1; -fx-font-size: " + size + "px; -fx-font-weight: bold; -fx-padding: 7 34;");
        return l;
    }

    private void showRecipes() {
        if (gameEnded || paused || introShowing || bookOverlay != null) return;
        paused = true; if (timer != null) timer.pause(); if (cookAnim != null) cookAnim.pause();
        updatePreparation();

        VBox book = new VBox(10);
        book.setPadding(new Insets(10, 6, 10, 6));
        for (Recipe recipe : config.getRecipes()) {
            String d = recipe.getName().toLowerCase(Locale.ROOT);
            Label title = new Label(recipe.getName());
            title.setStyle(GameUI.FONT + "-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #304b20;");
            Label region = new Label(Heritage.region(recipe.getName()));
            region.setStyle(GameUI.FONT + "-fx-background-color: #e3a638; -fx-text-fill: #3b2410; -fx-font-size: 10px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 2 8;");
            HBox head = new HBox(10, title, region); head.setAlignment(Pos.CENTER_LEFT);
            Label story = new Label(Heritage.story(recipe.getName()));
            story.setWrapText(true); story.setMaxWidth(500);
            story.setStyle(GameUI.FONT + "-fx-font-size: 12px; -fx-text-fill: #4a3220;");
            HBox ings = new HBox(8); ings.setAlignment(Pos.CENTER_LEFT);
            for (String ing : recipe.getIngredients()) {
                VBox cell = new VBox(1, GameUI.icon("/04_ingredients/stickers/" + ing + ".png", 40, 34), smallLabel(Heritage.displayName(ing)));
                cell.setAlignment(Pos.CENTER); cell.setMinWidth(70);
                ings.getChildren().add(cell);
            }
            VBox info = new VBox(5, head, story, ings);
            HBox row = new HBox(14, AccountArt.image("/03_dishes/" + d + "/" + d + "_plate_top.png", 92, 82), info);
            row.setAlignment(Pos.CENTER_LEFT); row.setPadding(new Insets(10, 14, 10, 12));
            row.setStyle("-fx-background-color: #fff9ea; -fx-background-radius: 14; -fx-border-color: #c99b55; -fx-border-radius: 14; -fx-border-width: 2;");
            book.getChildren().add(row);
        }
        ScrollPane pages = new ScrollPane(book);
        pages.setFitToWidth(true); pages.setPrefViewportWidth(690); pages.setPrefViewportHeight(config.getRecipes().size() > 2 ? 400 : 290);
        pages.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        pages.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        Label rule = new Label("Tip: add every ingredient once, cook, then serve. Wrong dishes waste food!");
        rule.setStyle(GameUI.FONT + "-fx-font-size: 12px; -fx-text-fill: #6b4423; -fx-font-style: italic;");
        Button close = GameUI.artButton("Close", "green", 160, 62);
        close.setOnAction(e -> closeRecipes());
        VBox card = new VBox(12, banner("RECIPE BOOK  ·  A TASTE OF SAUDI ARABIA", 19), pages, rule, close);
        card.setAlignment(Pos.CENTER); card.setPadding(new Insets(20, 26, 20, 26)); card.setMaxSize(760, Region.USE_PREF_SIZE);
        card.setStyle(cardStyle());
        bookOverlay = makeOverlay(card);
        GameUI.fadeIn(bookOverlay, 180);
        gameRoot.getChildren().add(bookOverlay);
    }

    private Label smallLabel(String text) {
        Label l = new Label(text);
        l.setStyle(GameUI.FONT + "-fx-font-size: 10px; -fx-text-fill: #4a3220; -fx-font-weight: bold;");
        return l;
    }

    private void closeRecipes() {
        if (bookOverlay == null) return;
        gameRoot.getChildren().remove(bookOverlay);
        bookOverlay = null;
        if (!gameEnded) { paused = false; if (timer != null) timer.play(); if (cookAnim != null && cooking) cookAnim.play(); updatePreparation(); }
    }

    // ==================== LEVEL INTRODUCTION ====================

    private String clock(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    private void buildIntro() {
        int lvl = config.getLevelNumber();
        Label tag = new Label("LEVEL " + lvl + "  ·  " + Heritage.difficulty(lvl));
        tag.setStyle(GameUI.FONT + "-fx-text-fill: #ffd98a; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label title = new Label(config.getLevelName().toUpperCase(Locale.ROOT));
        title.setStyle(GameUI.FONT + "-fx-text-fill: #fff3d1; -fx-font-size: 32px; -fx-font-weight: bold; -fx-effect: dropshadow(gaussian, #1f120a, 4, 0.8, 0, 2);");
        Label sub = new Label(Heritage.levelRegion(lvl));
        sub.setStyle(GameUI.FONT + "-fx-text-fill: #f3dfb0; -fx-font-size: 14px;");
        VBox head = new VBox(3, tag, title, sub); head.setAlignment(Pos.CENTER); head.setPadding(new Insets(16, 30, 16, 30));
        head.setStyle("-fx-background-color: linear-gradient(to bottom, #3f6029, #26401a); -fx-background-radius: 14; -fx-border-color: #d5a84b; -fx-border-width: 3; -fx-border-radius: 14;");

        Label story = new Label(Heritage.levelStory(lvl));
        story.setWrapText(true); story.setMaxWidth(700); story.setStyle(GameUI.FONT + "-fx-font-size: 13px; -fx-text-fill: #3b2616; -fx-line-spacing: 2;");

        // Menu column
        VBox menu = new VBox(7); menu.setMinWidth(330);
        menu.getChildren().add(sectionTitle("TODAY'S MENU"));
        for (Recipe r : config.getRecipes()) {
            String d = r.getName().toLowerCase(Locale.ROOT);
            Label n = new Label(r.getName()); n.setStyle(GameUI.FONT + "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #304b20;");
            Label rg = new Label(Heritage.region(r.getName())); rg.setStyle(GameUI.FONT + "-fx-font-size: 10px; -fx-text-fill: #7a5a34;");
            HBox row = new HBox(10, AccountArt.image("/03_dishes/" + d + "/" + d + "_plate_top.png", 42, 38), new VBox(0, n, rg));
            row.setAlignment(Pos.CENTER_LEFT); row.setPadding(new Insets(3, 10, 3, 8));
            row.setStyle("-fx-background-color: #fff9ea; -fx-background-radius: 10; -fx-border-color: #d6b57c; -fx-border-radius: 10;");
            menu.getChildren().add(row);
        }

        // Goals column
        VBox goals = new VBox(8); goals.setMinWidth(330);
        goals.getChildren().add(sectionTitle("YOUR GOALS"));
        goals.getChildren().add(goalRow("/07_ui/icons/icon_check.png", "Serve " + config.getTargetOrders() + " correct orders within " + clock(config.getDuration()) + "."));
        goals.getChildren().add(goalRow("/07_ui/hearts_stars/heart_full.png", "Keep your " + config.getLives() + " hearts. Wrong dishes and guests who leave cost one."));
        goals.getChildren().add(goalRow("/05_kitchen_stations/trash_can.png", "Waste fewer than " + config.getWasteLimit() + " ingredient portions or the kitchen closes."));
        String extra = lvl == 1 ? "Glowing ingredients show what each order needs."
                : lvl == 2 ? "No ingredient hints now. Check the Recipe Book!"
                : "Festival rushes bring extra guests. VIPs pay double but wait less.";
        goals.getChildren().add(goalRow("/07_ui/coins_score/stopwatch.png", extra));

        HBox columns = new HBox(24, menu, goals); columns.setAlignment(Pos.TOP_CENTER);

        Label rules = new Label("Cooked dishes spoil after " + config.getHoldSeconds() + "s.   Click an added ingredient to put it back (no waste).   Wrong dish = food wasted.");
        rules.setWrapText(true); rules.setMaxWidth(690); rules.setAlignment(Pos.CENTER);
        rules.setStyle(GameUI.FONT + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #7a3b12; -fx-background-color: #ffe9b8; -fx-background-radius: 10; -fx-padding: 8 14; -fx-border-color: #d49a32; -fx-border-radius: 10;");

        Button start = GameUI.artButton("Start Cooking", "green", 230, 72);
        start.setOnAction(e -> startLevel());
        Label hint = new Label("Press Enter to begin");
        hint.setStyle(GameUI.FONT + "-fx-font-size: 11px; -fx-text-fill: #7a5a34;");

        VBox card = new VBox(12, head, story, columns, rules, start, hint);
        card.setAlignment(Pos.CENTER); card.setPadding(new Insets(20, 30, 16, 30)); card.setMaxSize(790, Region.USE_PREF_SIZE);
        card.setStyle(cardStyle());
        introOverlay = makeOverlay(card);
        gameRoot.getChildren().add(introOverlay);
    }

    private HBox goalRow(String iconPath, String text) {
        Label l = new Label(text);
        l.setWrapText(true); l.setMaxWidth(290);
        l.setStyle(GameUI.FONT + "-fx-font-size: 12px; -fx-text-fill: #3b2616;");
        HBox row = new HBox(10, GameUI.icon(iconPath, 28, 28), l);
        row.setAlignment(Pos.CENTER_LEFT); row.setMinHeight(34);
        return row;
    }

    private void startLevel() {
        if (!introShowing) return;
        introShowing = false;
        if (introOverlay != null) {
            StackPane o = introOverlay; introOverlay = null;
            FadeTransition f = new FadeTransition(Duration.millis(250), o);
            f.setFromValue(1); f.setToValue(0); f.setOnFinished(e -> gameRoot.getChildren().remove(o)); f.play();
        }
        say("Select a guest, add ingredients, cook, then serve!", "info");
    }

    // ==================== COOKING ====================

    private void cookDish() {

        if (paused || gameEnded || cooking || cooked || introShowing) {
            return;
        }

        if (selectedIngredients.isEmpty()) {
            say("Add ingredients first!", "warn");
            return;
        }

        cooking = true;
        cookTotal = config.getCookSeconds();
        cookingTime = cookTotal;
        SoundManager.playEffect("/sounds/cook.wav");
        say("Cooking...", "info");

        cookBar.setProgress(0);
        if (cookAnim != null) cookAnim.stop();
        cookAnim = new Timeline(new KeyFrame(Duration.seconds(cookTotal), new KeyValue(cookBar.progressProperty(), 1, Interpolator.LINEAR)));
        cookAnim.play();

        updatePreparation();
    }

    private void finishCooking() {

        cooking = false;
        cooked = true;
        holdLeft = config.getHoldSeconds();
        if (cookAnim != null) cookAnim.stop();
        SoundManager.playEffect("/sounds/ready.wav");

        say("Ready! Select a guest and serve it while it's hot.", "ok");
        freshBar.setProgress(1);
        updatePreparation();
        GameUI.pulse(bowlArt);
    }

    /** A cooked dish that is not served in time goes cold and is thrown away. */
    private void spoilDish() {
        int units = selectedIngredients.size();
        spoiledDishes++;
        addWaste(units);
        SoundManager.playEffect("/sounds/trash.wav");
        GameUI.floatText(roomPane, "Spoiled!  -" + units + " wasted", 1010, 690, "#ffb35c");
        say("The dish went cold and was thrown away. Serve food while it's fresh!", "bad");
        clearPreparation();
        updateHUD();
        checkEnd();
    }

    // ==================== SERVING ====================

    private void serveDish() {

        if (paused || gameEnded || introShowing) {
            return;
        }

        if (selectedCustomer == null) {
            say("Select a guest first!", "warn");
            return;
        }

        if (!cooked) {
            say("Cook the dish first!", "warn");
            return;
        }

        Customer guest = selectedCustomer;
        int index = customers.indexOf(guest);
        double gx = customerCenterX(Math.max(0, index));
        int units = selectedIngredients.size();
        boolean correct = guest.getOrder().isCorrect(selectedIngredients);

        if (correct) {

            streak++;
            bestStreak = Math.max(bestStreak, streak);
            int speed = (int) Math.round(50.0 * guest.getPatienceProgress());
            int combo = Math.min(5, streak - 1) * 10;
            int gained = (100 + speed + combo) * (guest.isVip() ? 2 : 1);
            score += gained;
            orderPoints += gained;
            usedUnits += units;
            completedOrders++;
            servedCount.merge(guest.getOrder().getName(), 1, Integer::sum);
            SoundManager.playEffect("/sounds/correct.wav");

            GameUI.floatText(roomPane, "+" + gained, gx - 40, 150, "#ffe27a");
            if (combo > 0) GameUI.floatText(roomPane, "Streak x" + streak, gx - 55, 190, "#9be07a");
            say("Delicious! +" + gained + " points" + (speed >= 40 ? "  (lightning fast!)" : "") + (guest.isVip() ? "  VIP bonus!" : ""), "ok");

        } else {

            lives--;
            wrongDishes++;
            addWaste(units);

            say("Wrong dish! " + units + " ingredients wasted and a heart lost.", "bad");
            SoundManager.playEffect("/sounds/wrong.wav");
            GameUI.floatText(roomPane, "Wrong dish!", gx - 65, 150, "#ff8a75");
            GameUI.floatText(roomPane, "-" + units + " wasted", gx - 60, 190, "#ffb35c");
            GameUI.shake(roomPane);
        }

        guest.setServed(true);

        customers.remove(guest);
        selectedCustomer = null;

        clearPreparation();

        updateHUD();

        if (lives <= 0 || wasteLimitReached()) {
            checkEnd();
            return;
        }

        if (completedOrders >= config.getTargetOrders()) {
            endGame(true, "");
            return;
        }

        updateCustomers();
    }

    // ==================== TRASH ====================

    private void discardDish() {

        if (paused || gameEnded || introShowing) {
            return;
        }

        if (selectedIngredients.isEmpty()) {
            say("The bowl is already empty.", "info");
            return;
        }

        int units = selectedIngredients.size();
        trashedDishes++;
        addWaste(units);
        clearPreparation();
        updateHUD();
        SoundManager.playEffect("/sounds/trash.wav");
        GameUI.floatText(roomPane, "-" + units + " wasted", 90, 370, "#ffb35c");
        say("You threw away " + units + " ingredient" + (units == 1 ? "" : "s") + ". That's food waste! Put items back instead.", "bad");
        checkEnd();
    }

    private void clearPreparation() {

        selectedIngredients.clear();

        cooking = false;
        cooked = false;
        cookingTime = 0;
        holdLeft = 0;
        if (cookAnim != null) cookAnim.stop();

        updatePreparation();
    }

    private void updatePreparation() {

        bowlArt.getChildren().clear();

        FlowPane contents = new FlowPane(2, 2); contents.setAlignment(Pos.CENTER); contents.setMaxSize(170, 65);
        Recipe finished = null;
        if (cooked) for (Recipe r : config.getRecipes()) if (r.isCorrect(selectedIngredients)) { finished = r; break; }
        if (finished != null) { String d = finished.getName().toLowerCase(Locale.ROOT); bowlArt.getChildren().add(AccountArt.image("/03_dishes/" + d + "/" + d + "_plate_top.png", 100, 70)); }
        else { for (String id : selectedIngredients) contents.getChildren().add(AccountArt.image("/04_ingredients/stickers/" + id + ".png", 28, 24)); bowlArt.getChildren().add(contents); }
        ImageView active = AccountArt.image("/05_kitchen_stations/stove_" + (cooking ? "on" : "off") + ".png", 170, 105); stoveArt.setImage(active.getImage());

        steamGroup.setVisible(cooking);
        setSteam(cooking && !paused);
        cookBar.setVisible(cooking);
        freshBox.setVisible(cooked);
        cookButton.setDisable(
                paused || cooking || cooked ||
                selectedIngredients.isEmpty()
        );

        serveButton.setDisable(paused || !cooked);
        trashButton.setDisable(paused);

        ingredientArea.setDisable(
                paused || cooking || cooked
        );
        refreshSlots();
    }

    private void updateFreshness() {
        double f = Math.max(0, holdLeft / (double) config.getHoldSeconds());
        freshBar.setProgress(f);
        freshBar.setStyle("-fx-accent: " + (f > 0.5 ? "#6aa44c" : f > 0.25 ? "#e0a22f" : "#c9473a") + ";");
    }

    // ==================== GAME TIMER ====================

    private int nextArrivalDelay() {
        int base = config.getArrivalInterval();
        return Math.max(3, base + random.nextInt(5) - 2);
    }

    private void startTimer() {
        if (timer != null) timer.stop();

        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> tick()));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    private void tick() {

        if (paused || gameEnded || introShowing) {
            return;
        }

        timeLeft--;
        if (timeLeft > 0 && timeLeft <= 10) SoundManager.playEffect("/sounds/tick.wav");

        if (cooking) {

            cookingTime--;

            if (cookingTime <= 0) {
                finishCooking();
            } else {
                updatePreparation();
            }

        } else if (cooked) {

            holdLeft--;
            if (holdLeft == 5) { say("Serve it now or the dish will spoil!", "warn"); SoundManager.playEffect("/sounds/tick.wav"); }
            if (holdLeft <= 0) spoilDish(); else updateFreshness();
            if (gameEnded) return;
        }

        updatePatience();
        if (gameEnded) return;

        if (--arrivalDelay <= 0 && lives > 0) {
            addCustomer();
            arrivalDelay = nextArrivalDelay();
            updateCustomers();
        }
        if (config.getRushInterval() > 0 && --rushCountdown <= 0 && lives > 0) {
            rushCountdown = config.getRushInterval();
            int before = customers.size();
            addCustomer(); addCustomer();
            if (customers.size() > before) { say("Festival rush! More guests have arrived.", "warn"); updateCustomers(); }
        }
        updateHUD();
        checkEnd();
    }

    private void checkEnd() {
        if (gameEnded) return;
        if (lives <= 0) endGame(false, "lives");
        else if (wasteLimitReached()) endGame(false, "waste");
        else if (timeLeft <= 0) endGame(false, "time");
    }

    // ==================== CUSTOMER PATIENCE ====================

    private void updatePatience() {

        ArrayList<Customer> expiredCustomers =
                new ArrayList<>();

        for (Customer customer : customers) {

            customer.decreasePatience();

            if (customer.isExpired()) {
                expiredCustomers.add(customer);
            }
        }

        for (Customer customer : expiredCustomers) {

            if (lives <= 0 || wasteLimitReached()) {
                break;
            }

            lives--;
            streak = 0;

            double gx = customerCenterX(Math.max(0, customers.indexOf(customer)));
            GameUI.floatText(roomPane, "Left!  -1 ♥", gx - 55, 150, "#ff8a75");
            GameUI.shake(roomPane);

            if (selectedCustomer == customer) {
                selectedCustomer = null;
            }

            customers.remove(customer);

            say("A guest got tired of waiting and left. Heart lost!", "bad");
        }

        updateCustomers();
        updateHUD();
        if (lives <= 0) checkEnd();
    }

    // ==================== UPDATE HUD ====================

    private void updateHUD() {

        for (int i = 0; i < heartsBox.getChildren().size(); i++) {
            ImageView h = (ImageView) heartsBox.getChildren().get(i);
            javafx.scene.image.Image img = (i < lives ? heartFull : heartEmpty).getImage();
            if (img != null && h.getImage() != img) { h.setImage(img); if (i >= lives) GameUI.pulse(h); }
        }

        int pct = wastePercent();
        wasteLabel.setText("Waste " + pct + "%");
        wasteBar.setProgress(pct / 100.0);
        wasteBar.setStyle("-fx-accent:" + (pct < 40 ? "#80b54c" : pct < 75 ? "#e8ae39" : "#c94c38") + ";");

        scoreLabel.setText(String.valueOf(score));

        timerLabel.setText(
                String.format(
                        "%02d:%02d",
                        timeLeft / 60,
                        timeLeft % 60
                )
        );
        timerLabel.setStyle(GameUI.FONT + "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + (timeLeft <= 10 ? "#ff7b66" : "#fff6e0") + ";");

        ordersLabel.setText(completedOrders + " / " + config.getTargetOrders());

        streakChip.setOpacity(streak >= 2 ? 1 : 0);
        streakLabel.setText("Streak x" + streak);
    }

    // ==================== PAUSE ====================

    private void togglePause() {

        if (gameEnded || introShowing || bookOverlay != null) {
            return;
        }

        paused = !paused;

        if (paused) {

            if (timer != null) timer.pause();
            if (cookAnim != null) cookAnim.pause();
            Button resume = GameUI.artButton("Resume", "green", 230, 70);
            Button restart = GameUI.artButton("Restart", "brown", 230, 70);
            Button exit = GameUI.artButton(mainMenuAction == null ? "Level Select" : "Main Menu", "red", 230, 70);
            resume.setOnAction(e -> togglePause());
            restart.setOnAction(e -> stage.setScene(restartScene()));
            exit.setOnAction(e -> { if (mainMenuAction != null) mainMenuAction.accept(stage); else stage.setScene(previousScene); });

            Label tip = new Label("Waste tip: " + Heritage.tip(random.nextInt(Heritage.tipCount())));
            tip.setWrapText(true); tip.setMaxWidth(380); tip.setAlignment(Pos.CENTER);
            tip.setStyle(GameUI.FONT + "-fx-font-size: 12px; -fx-text-fill: #4a3220; -fx-font-style: italic; -fx-text-alignment: center;");
            VBox panel = new VBox(14, banner("KITCHEN PAUSED", 24), resume, restart, exit, tip);
            panel.setAlignment(Pos.CENTER); panel.setPadding(new Insets(28, 34, 24, 34)); panel.setMaxSize(470, Region.USE_PREF_SIZE);
            panel.setStyle(cardStyle());
            pauseOverlay = new VBox(panel);
            pauseOverlay.setAlignment(Pos.CENTER);
            pauseOverlay.setStyle("-fx-background-color: rgba(28,16,9,0.82);");
            GameUI.fadeIn(pauseOverlay, 160);
            gameRoot.getChildren().add(pauseOverlay);

            say("Game paused", "info");

        } else {

            gameRoot.getChildren().remove(pauseOverlay);
            if (timer != null) timer.play();
            if (cookAnim != null && cooking) cookAnim.play();

            say("Back to cooking!", "info");
        }

        customerArea.setDisable(paused);

        updatePreparation();
    }

    // ==================== LEVEL RESULTS ====================

    private void endGame(boolean won, String reason) {

        if (gameEnded) {
            return;
        }

        gameEnded = true;

        if (timer != null) timer.stop();
        if (cookAnim != null) cookAnim.stop();
        for (Animation a : steamAnims) a.stop();

        // Raw ingredients can be returned; prepared food cannot be recovered.
        if (!selectedIngredients.isEmpty()) {
            if (cooking || cooked) {
                addWaste(selectedIngredients.size());
                trashedDishes++;
            }
            selectedIngredients.clear();
        }
        if (wasteLimitReached()) { won = false; reason = "waste"; }

        // ---- bonuses ----
        int limit = config.getWasteLimit();
        int ecoBonus = 0, timeBonus = 0, stars = 0;
        if (won) {
            if (wastedUnits == 0) ecoBonus = 250;
            else if (wastedUnits <= limit * 0.25) ecoBonus = 120;
            else if (wastedUnits <= limit * 0.50) ecoBonus = 60;
            timeBonus = timeLeft * 3;
            score += ecoBonus + timeBonus;
            stars = 1;
            if (wastedUnits <= limit * 0.50) stars++;
            if (wastedUnits <= limit * 0.20 && lives >= 2) stars++;
        }
        final int fStars = stars, fEco = ecoBonus, fTime = timeBonus;

        String saveWarning = "";
        try { if (won) LevelProgress.completeLevel(config.getLevelNumber()); }
        catch (java.io.IOException ex) { saveWarning = "Progress could not be saved. "; }
        try { ScoreManager.saveScore(config.getLevelNumber(), score, stars, won); }
        catch (java.io.IOException ex) { saveWarning += "Score could not be saved."; }
        SoundManager.playEffect(won ? "/sounds/victory.wav" : "/sounds/gameover.wav");

        // ---- header ----
        Label title = banner(won ? "LEVEL COMPLETE!" : "KITCHEN CLOSED", 28);
        if (!won) title.setStyle(title.getStyle().replace("#304b20", "#7d2a1c"));
        String why = won ? config.getLevelName() + " cleared. Well cooked, chef!"
                : reason.equals("lives") ? "You ran out of hearts."
                : reason.equals("waste") ? "Too much food was wasted: " + wastedUnits + " portions (the limit was " + limit + ")."
                : "Time ran out before you served enough orders.";
        Label subtitle = new Label(why);
        subtitle.setStyle(GameUI.FONT + "-fx-font-size: 14px; -fx-text-fill: #4a3220; -fx-font-weight: bold;");

        // ---- stars ----
        HBox starRow = new HBox(8); starRow.setAlignment(Pos.CENTER);
        for (int i = 0; i < 3; i++) {
            boolean earned = i < fStars;
            ImageView star = GameUI.icon("/07_ui/hearts_stars/star_" + (earned ? "full" : "empty") + ".png", 62, 62);
            starRow.getChildren().add(star);
            if (earned) {
                star.setScaleX(0); star.setScaleY(0);
                ScaleTransition st = new ScaleTransition(Duration.millis(380), star);
                st.setToX(1); st.setToY(1); st.setDelay(Duration.millis(400 + i * 300)); st.setInterpolator(Interpolator.EASE_OUT);
                st.play();
            }
        }

        // ---- left column: score ----
        VBox scoreCol = new VBox(7); scoreCol.setMinWidth(320);
        scoreCol.getChildren().add(sectionTitle("SCORE"));
        scoreCol.getChildren().add(statRow("Orders served", completedOrders + " / " + config.getTargetOrders()));
        scoreCol.getChildren().add(statRow("Order points", String.valueOf(orderPoints)));
        scoreCol.getChildren().add(statRow("Best streak", "x" + bestStreak));
        if (won) {
            scoreCol.getChildren().add(statRow("Eco bonus", "+" + fEco));
            scoreCol.getChildren().add(statRow("Time bonus", "+" + fTime));
        }
        Label total = new Label(String.valueOf(score));
        total.setStyle(GameUI.FONT + "-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: #8a5a10;");
        HBox totalRow = new HBox(10, GameUI.icon("/07_ui/coins_score/coin.png", 40, 40), total); totalRow.setAlignment(Pos.CENTER_LEFT);
        scoreCol.getChildren().add(totalRow);

        // ---- right column: food-waste report ----
        int goodUnits = Math.max(0, usedUnits - wastedUnits);
        int efficiency = usedUnits == 0 ? 100 : (int) Math.round(goodUnits * 100.0 / usedUnits);
        VBox wasteCol = new VBox(7); wasteCol.setMinWidth(340);
        wasteCol.getChildren().add(sectionTitle("FOOD WASTE REPORT"));
        String rating = Heritage.wasteRating(wastedUnits, limit);
        Label ratingLabel = new Label(rating);
        String rc = wastedUnits == 0 ? "#3f7d2c" : wastedUnits <= limit * 0.25 ? "#4f8a3b" : wastedUnits <= limit * 0.6 ? "#b8801e" : "#b2412f";
        ratingLabel.setStyle(GameUI.FONT + "-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + rc + ";");
        wasteCol.getChildren().add(ratingLabel);
        ProgressBar eff = new ProgressBar(efficiency / 100.0); eff.getStyleClass().add("kp-bar"); eff.setPrefSize(330, 16);
        eff.setStyle("-fx-accent: " + (efficiency >= 80 ? "#6aa44c" : efficiency >= 50 ? "#e0a22f" : "#c9473a") + ";");
        wasteCol.getChildren().addAll(statRow("Food used well", efficiency + "%"), eff);
        wasteCol.getChildren().add(statRow("Portions cooked or used", String.valueOf(usedUnits)));
        wasteCol.getChildren().add(statRow("Portions wasted", wastedUnits + " / " + limit));
        wasteCol.getChildren().add(statRow("Wrong dishes served", String.valueOf(wrongDishes)));
        wasteCol.getChildren().add(statRow("Bowls thrown away", String.valueOf(trashedDishes)));
        wasteCol.getChildren().add(statRow("Dishes spoiled", String.valueOf(spoiledDishes)));

        HBox columns = new HBox(30, scoreCol, wasteCol); columns.setAlignment(Pos.TOP_CENTER);

        // ---- heritage + tip ----
        int tipIndex = spoiledDishes > 0 ? 2 : wrongDishes > 0 ? 1 : trashedDishes > 0 ? 0 : random.nextInt(Heritage.tipCount());
        Label tip = new Label("Waste tip: " + Heritage.tip(tipIndex));
        tip.setWrapText(true); tip.setMaxWidth(700); tip.setAlignment(Pos.CENTER);
        tip.setStyle(GameUI.FONT + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #1f3f12; -fx-background-color: #e3f2cf; -fx-background-radius: 10; -fx-padding: 8 14; -fx-border-color: #5f9b3c; -fx-border-radius: 10;");

        VBox card = new VBox(11, title, subtitle, starRow, columns, tip);
        if (!servedCount.isEmpty()) {
            HBox dishes = new HBox(10); dishes.setAlignment(Pos.CENTER);
            for (Map.Entry<String, Integer> en : servedCount.entrySet()) {
                String d = en.getKey().toLowerCase(Locale.ROOT);
                Label n = new Label(en.getKey() + " x" + en.getValue());
                n.setStyle(GameUI.FONT + "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #304b20;");
                Label r = new Label(Heritage.region(en.getKey()).split(" \u00B7 ")[0]); r.setStyle(GameUI.FONT + "-fx-font-size: 9px; -fx-text-fill: #7a5a34;");
                n.setMinWidth(Region.USE_PREF_SIZE); r.setMinWidth(Region.USE_PREF_SIZE);
                HBox chipBox = new HBox(6, AccountArt.image("/03_dishes/" + d + "/" + d + "_plate_top.png", 34, 30), new VBox(0, n, r));
                chipBox.setAlignment(Pos.CENTER_LEFT); chipBox.setPadding(new Insets(3, 10, 3, 6));
                chipBox.setStyle("-fx-background-color: #fff9ea; -fx-background-radius: 10; -fx-border-color: #d6b57c; -fx-border-radius: 10;");
                dishes.getChildren().add(chipBox);
            }
            card.getChildren().add(card.getChildren().size() - 1, new VBox(4, centered(sectionTitle("SAUDI DISHES YOU SERVED")), dishes));
        }

        // ---- buttons ----
        Button retry = GameUI.artButton("Retry", won ? "brown" : "green", 180, 66);
        Button back = GameUI.artButton("Level Select", "brown", 180, 66);
        retry.setOnAction(e -> stage.setScene(restartScene()));
        back.setOnAction(e -> { Object menu = previousScene == null ? null : previousScene.getProperties().get("mainMenu"); if (menu instanceof Scene) new SelectLevel((Scene) menu).start(stage); else if (previousScene != null) stage.setScene(previousScene); });
        HBox buttons = new HBox(18); buttons.setAlignment(Pos.CENTER);
        if (won && config.getLevelNumber() < 3 && LevelProgress.isUnlocked(config.getLevelNumber() + 1)) {
            Button next = GameUI.artButton("Next Level", "green", 180, 66);
            next.setOnAction(e -> stage.setScene(config.getLevelNumber() == 1
                ? new HejaziLevel().createScene(stage, previousScene)
                : new FestivalLevel().createScene(stage, previousScene)));
            buttons.getChildren().addAll(next, retry, back);
        } else {
            buttons.getChildren().addAll(retry, back);
        }
        card.getChildren().add(buttons);
        if (!saveWarning.isEmpty()) {
            Label warn = new Label(saveWarning);
            warn.setStyle(GameUI.FONT + "-fx-text-fill: #b74736; -fx-font-size: 11px;");
            card.getChildren().add(warn);
        }
        card.setAlignment(Pos.CENTER); card.setPadding(new Insets(18, 34, 16, 34)); card.setMaxSize(800, Region.USE_PREF_SIZE);
        card.setStyle(cardStyle());

        double w = stage.getScene() != null ? stage.getScene().getWidth() : 1200;
        double h = stage.getScene() != null ? stage.getScene().getHeight() : 800;
        StackPane root = new StackPane();
        ImageView bg = AccountArt.image("/02_background_and_logo/restaurant_background.png", w, h);
        bg.setPreserveRatio(false); bg.fitWidthProperty().bind(root.widthProperty()); bg.fitHeightProperty().bind(root.heightProperty());
        root.getChildren().addAll(bg, new Group(card));
        // Scale the card down on small windows so it always fits.
        Group wrapper = (Group) root.getChildren().get(1);
        javafx.beans.binding.DoubleBinding fit = javafx.beans.binding.Bindings.createDoubleBinding(
                () -> Math.min(1.0, Math.min(root.getWidth() / 860.0, root.getHeight() / (card.getHeight() + 20))),
                root.widthProperty(), root.heightProperty(), card.heightProperty());
        wrapper.scaleXProperty().bind(fit); wrapper.scaleYProperty().bind(fit);
        Scene results = new Scene(root, w, h);
        java.net.URL css = Assets.url("/style.css");
        if (css != null) results.getStylesheets().add(css.toExternalForm());
        stage.setScene(results);
    }

    private Node centered(Node n) {
        HBox b = new HBox(n); b.setAlignment(Pos.CENTER); return b;
    }

    private HBox statRow(String label, String value) {
        Label l = new Label(label); l.setStyle(GameUI.FONT + "-fx-font-size: 13px; -fx-text-fill: #4a3220;");
        Label v = new Label(value); v.setStyle(GameUI.FONT + "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2b1a10;");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox row = new HBox(l, spacer, v); row.setAlignment(Pos.CENTER_LEFT); row.setMinWidth(300);
        return row;
    }
}
