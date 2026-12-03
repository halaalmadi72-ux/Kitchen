package kitchenpanicmainpage;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
public class Profile {
    public Scene createScene(Stage stage, Scene previousScene) {
        // TODO [VISUALS]: /images/profileBackground.png and player avatar.
        VBox box = ScreenStyle.panel("MY PROFILE"); Button back = new Button("Back"); back.setOnAction(e -> stage.setScene(previousScene));
        Player player = PlayerManager.getCurrentPlayer();
        if (player == null) { box.getChildren().addAll(new Label("Please sign in first."),back); return AccountArt.scene(box, false); }
        TextField name = new TextField(player.getDisplayName()); name.setMaxWidth(320);
        Label message = new Label(); Button save = new Button("Save Changes"); Button logout = new Button("Sign Out");
        save.setOnAction(e -> { try { PlayerManager.updateProfile(name.getText()); message.setText("Profile saved!"); } catch(Exception ex) { message.setText(ex.getMessage()); } });
        logout.setOnAction(e -> { PlayerManager.logout(); stage.setScene(new Login().createScene(stage, previousScene)); });
        int total=0, stars=0, level=1;
        try { for(String line:ScoreManager.getHistory()) { String[] r=line.split(","); if(r.length==6 && r[0].equals("user-"+player.getUsername())) { total+=Integer.parseInt(r[2]); stars+=Integer.parseInt(r[3]); if(Boolean.parseBoolean(r[4])) level=Math.max(level,Integer.parseInt(r[1])); } } } catch(Exception ignored) {}
        Button leaderboard=new Button("Leaderboard"); leaderboard.setOnAction(e->stage.setScene(new Leaderboard().createScene(stage,stage.getScene())));
        box.getChildren().addAll(AccountArt.image("/01_characters/chef_boy/chef_boy_front.png",130,160),new Label("Total score: "+total+"     Stars: "+stars+"     Level: "+level),leaderboard);
        box.getChildren().addAll(new Label("Username: " + player.getUsername()),new Label("Display name"),name,save,logout,back,message); return AccountArt.scene(box, false);
    }
}
