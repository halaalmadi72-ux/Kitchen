package kitchenpanicmainpage;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.*;
public class Leaderboard {
    public Scene createScene(Stage stage, Scene previousScene) {
        // TODO [VISUALS]: Add final leaderboard background and decorative table.
        VBox box = ScreenStyle.panel("LEADERBOARD");
        ListView<String> list = new ListView<>();
        list.setMaxSize(850, 500);
        try {
            List<String[]> rows = new ArrayList<>();
            for (String line : ScoreManager.getHistory()) {
                String[] p = line.split(",", -1);
                if (p.length != 6) continue;
                try { Integer.parseInt(p[2]); rows.add(p); } catch (NumberFormatException ignored) { }
            }
            rows.sort((a,b) -> Integer.compare(Integer.parseInt(b[2]), Integer.parseInt(a[2])));
            int rank=1;
            for (String[] p : rows) list.getItems().add((rank++) + ".    " + p[0].replaceFirst("^user-", "") + " | Level " + p[1] + " | Score " + p[2] + " | Stars " + p[3] + " | " + (Boolean.parseBoolean(p[4]) ? "Won" : "Lost"));
            if (rows.isEmpty()) list.getItems().add("No scores yet.");
        } catch (java.io.IOException ex) { list.getItems().add("Unable to load scores."); }
        Button back = new Button("Back");
        back.setOnAction(e -> stage.setScene(previousScene));
        box.getChildren().addAll(list, back);
        return AccountArt.scene(box, false);
    }
}