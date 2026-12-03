package kitchenpanicmainpage;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
public class Login {
    public Scene createScene(Stage stage, Scene mainMenu) {
        // TODO [VISUALS]: /images/loginBackground.png, final title and buttons.
        VBox box = ScreenStyle.panel("SIGN IN");
        TextField user = new TextField(); user.setPromptText("Username"); user.setMaxWidth(320);
        PasswordField pass = new PasswordField(); pass.setPromptText("Password"); pass.setMaxWidth(320);
        Label message = new Label(); Button signIn = new Button("Sign In"); Button register = new Button("Create Account");
        Scene scene = AccountArt.scene(box, true);
        signIn.setDefaultButton(true);
        signIn.setOnAction(e -> { try {
            if (PlayerManager.login(user.getText(), pass.getText())) { pass.clear(); stage.setScene(mainMenu); }
            else message.setText("Incorrect username or password.");
        } catch (Exception ex) { message.setText("Unable to sign in: " + ex.getMessage()); } });
        register.setOnAction(e -> stage.setScene(new Register().createScene(stage, scene)));
        box.getChildren().addAll(new Label("Welcome back, chef!"), user, pass, signIn, register, message); return scene;
    }
}
