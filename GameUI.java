package kitchenpanicmainpage;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/**
 * Small shared helpers for the in-game look: art-based buttons, floating
 * score text, shake / pulse animations and the common colour palette.
 */
public final class GameUI {

    private GameUI() {}

    // ==================== PALETTE ====================

    public static final String DARK_BROWN = "#382318";
    public static final String BROWN      = "#65402a";
    public static final String CREAM      = "#fff0d2";
    public static final String PAPER      = "#fff8e8";
    public static final String GOLD       = "#e3a638";
    public static final String GREEN      = "#304b20";
    public static final String LEAF       = "#65934b";
    public static final String AMBER      = "#d49a32";
    public static final String RED        = "#b74736";

    public static final String FONT = "-fx-font-family: 'Verdana';";

    // ==================== IMAGES ====================

    public static ImageView icon(String path, double w, double h) {
        return AccountArt.image(path, w, h);
    }

    // ==================== BUTTONS ====================

    /**
     * A button drawn with the project's own button artwork.
     * colour is "brown", "green" or "red".
     */
    public static Button artButton(String text, String colour, double w, double h) {
        Button b = new Button(text);
        b.setPrefSize(w, h);
        b.setMinSize(w, h);
        b.setMaxSize(w, h);
        b.setFocusTraversable(false);
        b.setCursor(javafx.scene.Cursor.HAND);

        java.net.URL u = Assets.url("/07_ui/buttons/button_" + colour + "_large.png");
        String bg;
        if (u != null) {
            bg = "-fx-background-color: transparent; -fx-background-image: url('" + u.toExternalForm() + "');"
               + "-fx-background-size: 100% 100%; -fx-background-repeat: no-repeat; -fx-background-position: center;";
        } else {
            String fill = colour.equals("green") ? "#54732d, #233e16" : colour.equals("red") ? "#c4553f, #7d2a1c" : "#a65b22, #713916";
            bg = "-fx-background-color: linear-gradient(to bottom," + fill + "); -fx-background-radius: 12;"
               + "-fx-border-color: " + GOLD + "; -fx-border-width: 2; -fx-border-radius: 12;";
        }
        b.setStyle(bg + FONT + "-fx-background-insets: 0; -fx-padding: 0 8 2 8; -fx-text-fill: #fff4d6;"
                + "-fx-font-size: 16px; -fx-font-weight: bold;");

        ColorAdjust hover = new ColorAdjust(0, 0.08, 0.10, 0);
        ColorAdjust off = new ColorAdjust(0, -0.85, -0.15, 0);
        b.hoverProperty().addListener((o, was, now) -> {
            if (b.isDisabled()) return;
            b.setEffect(now ? hover : null);
            b.setScaleX(now ? 1.04 : 1.0);
            b.setScaleY(now ? 1.04 : 1.0);
        });
        b.pressedProperty().addListener((o, was, now) -> {
            if (b.isDisabled()) return;
            double s = now ? 0.96 : (b.isHover() ? 1.04 : 1.0);
            b.setScaleX(s);
            b.setScaleY(s);
        });
        b.disabledProperty().addListener((o, was, now) -> {
            b.setEffect(now ? off : null);
            b.setOpacity(now ? 0.78 : 1.0);
            b.setScaleX(1.0);
            b.setScaleY(1.0);
        });
        return b;
    }

    // ==================== FLOATING TEXT ====================

    /** Text that floats upward and fades out (score gains, lost hearts, waste). */
    public static void floatText(Pane pane, String text, double x, double y, String colour) {
        if (pane == null) return;
        Label l = new Label(text);
        l.setStyle(FONT + "-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: " + colour + ";"
                + "-fx-effect: dropshadow(gaussian, #2a160b, 5, 0.9, 0, 2);");
        l.setMouseTransparent(true);
        l.setLayoutX(x);
        l.setLayoutY(y);
        pane.getChildren().add(l);

        TranslateTransition up = new TranslateTransition(Duration.millis(1300), l);
        up.setByY(-70);
        up.setInterpolator(Interpolator.EASE_OUT);
        FadeTransition fade = new FadeTransition(Duration.millis(1300), l);
        fade.setFromValue(1);
        fade.setToValue(0);
        fade.setDelay(Duration.millis(500));
        ScaleTransition pop = new ScaleTransition(Duration.millis(220), l);
        pop.setFromX(0.6); pop.setFromY(0.6); pop.setToX(1.0); pop.setToY(1.0);
        ParallelTransition all = new ParallelTransition(up, fade, pop);
        all.setOnFinished(e -> pane.getChildren().remove(l));
        all.play();
    }

    // ==================== SMALL ANIMATIONS ====================

    public static void shake(Node n) {
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(n.translateXProperty(), 0)),
                new KeyFrame(Duration.millis(50), new KeyValue(n.translateXProperty(), -9)),
                new KeyFrame(Duration.millis(110), new KeyValue(n.translateXProperty(), 9)),
                new KeyFrame(Duration.millis(170), new KeyValue(n.translateXProperty(), -6)),
                new KeyFrame(Duration.millis(230), new KeyValue(n.translateXProperty(), 6)),
                new KeyFrame(Duration.millis(290), new KeyValue(n.translateXProperty(), 0)));
        t.play();
    }

    public static void pulse(Node n) {
        ScaleTransition s = new ScaleTransition(Duration.millis(160), n);
        s.setFromX(1); s.setFromY(1); s.setToX(1.25); s.setToY(1.25);
        s.setAutoReverse(true);
        s.setCycleCount(2);
        s.play();
    }

    public static void fadeIn(Node n, int millis) {
        n.setOpacity(0);
        FadeTransition f = new FadeTransition(Duration.millis(millis), n);
        f.setFromValue(0);
        f.setToValue(1);
        f.play();
    }

    public static DropShadow glow(String colour, double radius) {
        DropShadow d = new DropShadow(radius, Color.web(colour));
        d.setSpread(0.35);
        return d;
    }
}
