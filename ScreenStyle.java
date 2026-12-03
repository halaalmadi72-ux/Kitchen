package kitchenpanicmainpage;

import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
public class ScreenStyle {
    public static VBox panel(String title) {
        VBox box = new VBox(18); box.setAlignment(Pos.CENTER); box.setPadding(new Insets(30)); box.getStyleClass().add("game-panel");
        Label heading = new Label(title); heading.getStyleClass().add("game-title"); box.getChildren().add(heading); return box;
    }
    public static Scene scene(VBox box) {
        Scene scene = new Scene(box, 1200, 800);
        java.net.URL css = Assets.url("/style.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
        return scene;
    }
}
