package kitchenpanicmainpage;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.*;
import javafx.stage.Stage;
public class Settings {
 public Scene createScene(Stage stage, Scene previousScene) {
  VBox box = new VBox(18); box.setAlignment(Pos.CENTER); box.setPadding(new Insets(35));
  Label title=new Label("SETTINGS"); title.setStyle("-fx-font-size:30;-fx-font-weight:bold;-fx-text-fill:#304b20;");
  Slider music=new Slider(0,100,SoundManager.getMusicVolume()*100), effects=new Slider(0,100,SoundManager.getEffectsVolume()*100);
  Label m=new Label(), e=new Label();
  music.setMaxWidth(380); effects.setMaxWidth(380); music.setStyle("-fx-accent:#54732d;"); effects.setStyle("-fx-accent:#54732d;");
  m.textProperty().bind(javafx.beans.binding.Bindings.format("Music volume: %.0f%%",music.valueProperty())); e.textProperty().bind(javafx.beans.binding.Bindings.format("Sound effects: %.0f%%",effects.valueProperty()));
  music.valueProperty().addListener((o,a,b)->SoundManager.setMusicVolume(b.doubleValue()/100)); effects.valueProperty().addListener((o,a,b)->SoundManager.setEffectsVolume(b.doubleValue()/100));
  CheckBox full=new CheckBox("Fullscreen"); full.setSelected(stage.isFullScreen()); full.selectedProperty().addListener((o,a,b)->{stage.setFullScreen(b); SoundManager.setFullscreen(b);});
  Button test=new Button("Test sound"), back=new Button("Back"); test.setOnAction(x->SoundManager.playEffect("/sounds/correct.wav")); back.setOnAction(x->stage.setScene(previousScene));
  for(Button b:new Button[]{test,back}) {b.setPrefSize(220,44);b.setStyle("-fx-background-color:#304b20;-fx-text-fill:#fff0cb;-fx-border-color:#d5a84b;-fx-border-width:2;-fx-background-radius:8;-fx-border-radius:8;");}
  box.getChildren().addAll(title,m,music,e,effects,full,test,back); return AccountArt.scene(box,false);
 }
}
