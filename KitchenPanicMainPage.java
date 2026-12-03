package kitchenpanicmainpage;

import java.io.File;
import java.net.URL;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;


public class KitchenPanicMainPage extends Application {
        
    private static final int WIDTH = 1200;
    private static final int HEIGHT = 800;

    // Game color palette
    private final String darkBrown = "#382318";
    private final String brown = "#65432D";
    private final String terracotta = "#AD6036";
    private final String cream = "#F5E6C8";
    private final String olive = "#667344";
    private final String gold = "#D6A64D";
    private final String green = "#3E5B2A";   // PLAY button
    private final String red = "#9E3B25";     // EXIT button

    // Image files (from the Kitchen_Panic_Assets folders)
    private static final String BACKGROUND_IMAGE =
            "02_background_and_logo/restaurant_background.png";
    private static final String LOGO_IMAGE =
            "02_background_and_logo/logo_kitchen_panic.png";
    private static final String MALE_CHEF_IMAGE =
            "01_characters/chef_boy/chef_boy_front.png";
    private static final String FEMALE_CHEF_IMAGE =
            "01_characters/chef_girl/chef_girl_front.png";

    @Override
    public void start(Stage stage) {

        StackPane root = new StackPane();

        // =====================================================
        // BACKGROUND IMAGE
        // Cozy traditional Saudi restaurant, cropped to fill
        // the whole 1200 x 800 window without stretching.
        // Falls back to a plain dark-brown fill if missing.
        // =====================================================

        Rectangle background = new Rectangle(WIDTH, HEIGHT);
        background.setFill(Color.web(darkBrown));
        root.getChildren().add(background);

        Image backgroundImage = loadImage(BACKGROUND_IMAGE);
        if (backgroundImage != null) {
            root.getChildren().add(createCoverImage(backgroundImage, WIDTH, HEIGHT));
        }

        // Dark overlay to keep menu text readable over the background
        Rectangle overlay = new Rectangle(WIDTH, HEIGHT);
        overlay.setFill(Color.rgb(25, 14, 8, 0.40));

        root.getChildren().add(overlay);

        // MAIN CONTENT
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(25, 55, 25, 55));

        // =====================================================
        // TOP SECTION - GAME LOGO
        // Transparent "Kitchen Panic - A Taste of Saudi Arabia"
        // logo. The logo already contains the subtitle, so the
        // text subtitle is only shown if the logo is missing.
        // =====================================================

        VBox logoSection = new VBox(5);
        logoSection.setAlignment(Pos.CENTER);

        Node logo = imageOrPlaceholder(
                LOGO_IMAGE, 0, 195,
                "GAME LOGO\nAdd logo_kitchen_panic.png here",
                550, 145, gold
        );
        logoSection.getChildren().add(logo);

        if (!(logo instanceof ImageView)) {
            Label subtitle = new Label("A TASTE OF SAUDI ARABIA");
            subtitle.setFont(Font.font("Georgia", FontWeight.BOLD, 19));
            subtitle.setTextFill(Color.web(cream));
            logoSection.getChildren().add(subtitle);
        }

        mainLayout.setTop(logoSection);

        // =====================================================
        // CENTER SECTION (matches the design board)
        // LEFT: MALE CHEF   CENTER: MENU BUTTONS   RIGHT: FEMALE CHEF
        // =====================================================

        HBox centerSection = new HBox(45);
        centerSection.setAlignment(Pos.CENTER);
        centerSection.setPadding(new Insets(10, 0, 0, 0));

        // CENTER - MENU BUTTONS
        // PLAY is the big green button, EXIT is red, the rest brown.
        VBox menuButtons = new VBox(12);
        menuButtons.setAlignment(Pos.CENTER);
        menuButtons.setPrefWidth(300);

        Button playButton = createMenuButton("PLAY", green, 270, 62, 24);
        Button levelsButton = createMenuButton("LEVELS", terracotta, 230, 46, 17);
        Button chefsButton = createMenuButton("CHEFS", terracotta, 230, 46, 17);
        Button settingsButton = createMenuButton("SETTINGS", terracotta, 230, 46, 17);
        Button howToPlayButton = createMenuButton("HOW TO PLAY", terracotta, 230, 46, 17);
        Button exitButton = createMenuButton("EXIT", red, 230, 46, 17);

        menuButtons.getChildren().addAll(
                playButton,
                levelsButton,
                settingsButton,
                howToPlayButton,
                exitButton
        );

        // =====================================================
        // MALE CHEF - LEFT character slot
        // Full-body front pose, transparent background.
        // =====================================================

        Node maleChef = imageOrPlaceholder(
                MALE_CHEF_IMAGE, 0, 420,
                "MALE CHEF\n\nAdd chef_boy_front.png",
                220, 420, olive
        );

        // =====================================================
        // FEMALE CHEF - RIGHT character slot
        // Full-body front pose, transparent background.
        // =====================================================

        Node femaleChef = imageOrPlaceholder(
                FEMALE_CHEF_IMAGE, 0, 420,
                "FEMALE CHEF\n\nAdd chef_girl_front.png",
                220, 420, terracotta
        );

        Label maleChoice=new Label(), femaleChoice=new Label();
        VBox maleSlot=new VBox(5,maleChef,maleChoice), femaleSlot=new VBox(5,femaleChef,femaleChoice);
        maleSlot.setAlignment(Pos.CENTER); femaleSlot.setAlignment(Pos.CENTER);
        Runnable refreshChef=()->{
            boolean male=ChefSelect.getSelectedChef().equals("male");
            maleChoice.setText(male?"✓ SELECTED":"SELECT CHEF"); femaleChoice.setText(male?"SELECT CHEF":"✓ SELECTED");
            maleChoice.setStyle("-fx-background-color: "+(male?green:terracotta)+"; -fx-text-fill: white; -fx-padding: 8 20; -fx-border-color: #d5a84b;");
            femaleChoice.setStyle("-fx-background-color: "+(!male?green:terracotta)+"; -fx-text-fill: white; -fx-padding: 8 20; -fx-border-color: #d5a84b;");
        };
        maleSlot.setCursor(javafx.scene.Cursor.HAND); femaleSlot.setCursor(javafx.scene.Cursor.HAND);
        maleSlot.setOnMouseClicked(e->{ChefSelect.setSelectedChef("male"); refreshChef.run();});
        femaleSlot.setOnMouseClicked(e->{ChefSelect.setSelectedChef("female"); refreshChef.run();});
        refreshChef.run();
        centerSection.getChildren().addAll(maleSlot,menuButtons,femaleSlot);

        mainLayout.setCenter(centerSection);

        // =====================================================
        // BOTTOM SECTION - GAME INFORMATION
        // =====================================================

        Label footer = new Label(
                "A delicious adventure through Saudi Arabia!"
        );

        footer.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        footer.setTextFill(Color.web(cream));

        HBox footerSection = new HBox(footer);
        footerSection.setAlignment(Pos.CENTER);
        footerSection.setPadding(new Insets(15, 0, 5, 0));

        mainLayout.setBottom(footerSection);

        root.getChildren().add(mainLayout);

        // =====================================================
        // SCENE
        // =====================================================

        Scene scene = new Scene(root, WIDTH, HEIGHT);

        // Pause menu "Main Menu" button inside the game returns here.
        GameEngine.setMainMenuAction(s -> s.setScene(scene));

        // =====================================================
        // BUTTON ACTIONS
        // =====================================================

        // PLAY and LEVELS open the level selection screen (SelectLevel.java).
        playButton.setOnAction(e ->
                new SelectLevel(scene).start(stage)
        );

        levelsButton.setOnAction(e ->
                new SelectLevel(scene).start(stage)
        );

        chefsButton.setOnAction(e ->
                stage.setScene(new ChefSelect().createScene(stage, scene))
        );

        settingsButton.setOnAction(e ->
                stage.setScene(new Settings().createScene(stage, scene))
        );

        howToPlayButton.setOnAction(e ->
                stage.setScene(new HowToPlay().createScene(stage, scene))
        );

        exitButton.setOnAction(e -> {
            SoundManager.stopMusic();
            stage.close();
        });

        // =====================================================
        // WINDOW
        // The game starts on the Sign In screen; after a
        // successful sign in, Login opens this main menu.
        // =====================================================

        SoundManager.playMusic("/sounds/music.mp3");

        stage.setTitle("Kitchen Panic: A Taste of Saudi Arabia");
        stage.setScene(new Login().createScene(stage, scene));
        stage.setResizable(false);
        stage.show();
        stage.setFullScreen(SoundManager.getFullscreen());
    }

    // =====================================================
    // IMAGE LOADING
    // Images live in the asset folders at the project root
    // (01_characters, 02_background_and_logo, ...).
    // First looks on the classpath (if the folders are copied
    // into src/), then in the project folder itself.
    // Returns null if the image can't be found, so the page
    // still opens with a placeholder instead of crashing.
    // =====================================================

    private Image loadImage(String path) {
        try {
            URL url = Assets.url("/" + path);
            if (url == null) {
                File file = new File(path);
                if (file.exists()) {
                    url = file.toURI().toURL();
                }
            }
            if (url == null) {
                System.out.println("Image not found: " + path);
                return null;
            }
            Image image = new Image(url.toExternalForm());
            return image.isError() ? null : image;
        } catch (Exception ex) {
            System.out.println("Could not load image: " + path);
            return null;
        }
    }

    // Shows the image at the given size (0 = keep proportions),
    // or a labelled placeholder box if the image is missing.
    private Node imageOrPlaceholder(
            String path,
            double fitWidth,
            double fitHeight,
            String placeholderText,
            double placeholderWidth,
            double placeholderHeight,
            String placeholderColor
    ) {

        Image image = loadImage(path);

        if (image == null) {
            return createPlaceholder(
                    placeholderText,
                    placeholderWidth,
                    placeholderHeight,
                    placeholderColor
            );
        }

        ImageView view = new ImageView(image);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        if (fitWidth > 0) view.setFitWidth(fitWidth);
        if (fitHeight > 0) view.setFitHeight(fitHeight);
        view.setEffect(new DropShadow(18, Color.rgb(0, 0, 0, 0.55)));
        return view;
    }

    // Crops the image to the window's shape and fills it
    // completely (like CSS "background-size: cover").
    private ImageView createCoverImage(Image image, double width, double height) {

        double targetRatio = width / height;
        double imageRatio = image.getWidth() / image.getHeight();

        double cropWidth = image.getWidth();
        double cropHeight = image.getHeight();

        if (imageRatio > targetRatio) {
            cropWidth = image.getHeight() * targetRatio;
        } else {
            cropHeight = image.getWidth() / targetRatio;
        }

        double x = (image.getWidth() - cropWidth) / 2;
        double y = (image.getHeight() - cropHeight) / 2;

        ImageView view = new ImageView(image);
        view.setViewport(new Rectangle2D(x, y, cropWidth, cropHeight));
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setSmooth(true);
        return view;
    }

    // =====================================================
    // REUSABLE IMAGE PLACEHOLDER
    // Only used when an image file is missing.
    // =====================================================

    private StackPane createPlaceholder(
            String text,
            double width,
            double height,
            String color
    ) {

        Rectangle rectangle = new Rectangle(width, height);
        rectangle.setArcWidth(25);
        rectangle.setArcHeight(25);
        rectangle.setFill(Color.web(color));
        rectangle.setStroke(Color.web(gold));
        rectangle.setStrokeWidth(3);

        Label label = new Label(text);
        label.setTextFill(Color.WHITE);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        label.setWrapText(true);
        label.setAlignment(Pos.CENTER);
        label.setMaxWidth(width - 20);

        StackPane placeholder = new StackPane(
                rectangle,
                label
        );

        return placeholder;
    }

    // =====================================================
    // REUSABLE MENU BUTTON
    // =====================================================

    private Button createMenuButton(String text) {
        return createMenuButton(text, terracotta, 230, 46, 17);
    }

    private Button createMenuButton(String text, String color,
                                    double width, double height, double fontSize) {

        Button button = new Button(text);

        button.setPrefWidth(width);
        button.setPrefHeight(height);

        button.setFont(Font.font(
                "Georgia",
                FontWeight.BOLD,
                fontSize
        ));

        button.setTextFill(Color.web(cream));

        String normal =
                "-fx-background-color: " + color + ";" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: " + gold + ";" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 12;" +
                "-fx-cursor: hand;";

        button.setStyle(normal);

        // Hover effect: slightly brighter
        button.setOnMouseEntered(e -> button.setStyle(normal + "-fx-opacity: 0.85;"));
        button.setOnMouseExited(e -> button.setStyle(normal));

        return button;
    }


    

    public static void main(String[] args) {
        launch(args);
    }
    
}
