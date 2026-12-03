package kitchenpanicmainpage;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
public class Register {
    public Scene createScene(Stage stage, Scene previousScene) {
        // TODO [VISUALS]: /images/registerBackground.png and final controls.
        VBox box = ScreenStyle.panel("CREATE ACCOUNT");
        TextField user = new TextField(); user.setPromptText("Username"); user.setMaxWidth(320);
        TextField name = new TextField(); name.setPromptText("Display name"); name.setMaxWidth(320);
        PasswordField pass = new PasswordField(); pass.setPromptText("Password (8+ characters)"); pass.setMaxWidth(320);
        PasswordField confirm = new PasswordField(); confirm.setPromptText("Confirm password"); confirm.setMaxWidth(320);
        Label message = new Label(); Button create = new Button("Create Account"); Button back = new Button("Back to Sign In");
        create.setDefaultButton(true);
        create.setOnAction(e -> { try {
            if (!pass.getText().equals(confirm.getText())) { message.setText("Passwords do not match."); return; }
            PlayerManager.register(user.getText(), name.getText(), pass.getText()); pass.clear(); confirm.clear(); stage.setScene(previousScene);
        } catch (Exception ex) { message.setText(ex.getMessage()); } });
        back.setOnAction(e -> stage.setScene(previousScene));
        box.getChildren().addAll(name,user,pass,confirm,create,back,message); return AccountArt.scene(box, true);
    }
}
