package kitchenpanicmainpage;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// TODO [TESTING]: This class is temporary and is only used
// to test the Chef Select screen independently.
// Remove this file once the actual main menu is connected.
// Do not use this class as the final game's entry point.

public class TestChefSelect extends Application {

    @Override
    public void start(Stage primaryStage) {

        // Temporary button representing the main menu's
        // Chef Selection button.

        Button chefs = new Button("CHEFS");

        // Temporary main menu layout.
        // TODO [TESTING]: No visual assets are required here.
        // The actual main menu is handled separately.

        VBox pane = new VBox(20);
        pane.setAlignment(Pos.CENTER);
        pane.getChildren().add(chefs);

        Scene mainMenu = new Scene(pane, 1200, 800);

        ChefSelect chefSelect = new ChefSelect();

        // TODO [INTEGRATION]: Transfer this navigation logic
        // to the CHEFS button in the actual main menu class.
        // Use the shared Stage and actual main menu Scene.

        chefs.setOnAction(e -> {

            primaryStage.setScene(
                chefSelect.createScene(primaryStage, mainMenu)
            );
        });

        // Temporary window configuration for testing.

        primaryStage.setTitle("Kitchen Panic");
        primaryStage.setScene(mainMenu);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
