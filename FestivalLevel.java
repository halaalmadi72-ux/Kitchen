package kitchenpanicmainpage;

import javafx.scene.Scene;
import javafx.stage.Stage;
public class FestivalLevel {
    public Scene createScene(Stage stage, Scene previousScene) {

        Recipe kabsa = new Recipe("Kabsa", "rice", "chicken", "tomatoes", "spices");
        Recipe jareesh = new Recipe("Jareesh", "crushed_wheat", "yogurt", "onions");
        Recipe saleeg = new Recipe("Saleeg", "rice", "chicken", "milk");
        Recipe mutabbag = new Recipe("Mutabbag", "dough", "eggs", "minced_meat", "green_onions");
        Recipe areeka = new Recipe("Areeka", "whole_wheat_flour", "dates", "honey", "ghee");

        Scene scene = new GameEngine(new LevelConfig(3, "Saudi Food Festival", 150, 4, 32, 9,
            kabsa, jareesh, saleeg, mutabbag, areeka)).createScene(stage, previousScene);

        // VISUALS: restaurant background with a warm festival tint,
        // Saudi green and gold palette, and all five dishes and their
        // 16 ingredient pictures (see the Visuals helper at the bottom of HejaziLevel.java).
        return scene;
    }
}
