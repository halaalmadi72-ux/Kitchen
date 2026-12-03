package kitchenpanicmainpage;
import javafx.scene.Scene;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.geometry.*;
import javafx.scene.control.*;
import java.util.*;
public final class AccountArt {
    private static final Map<String,Image> CACHE = new HashMap<>();
    public static ImageView image(String path,double w,double h) {
        ImageView v = new ImageView();
        java.net.URL u=Assets.url(path);
        if(u!=null) v.setImage(CACHE.computeIfAbsent(path,k->new Image(u.toExternalForm())));
        v.setFitWidth(w); v.setFitHeight(h); v.setPreserveRatio(true); return v;
    }
    private static void styleAccount(VBox panel) {
        for(javafx.scene.Node node:panel.getChildren()) {
            if(node instanceof TextField){ TextField f=(TextField)node; f.setPrefHeight(42); f.setMaxWidth(370); f.setStyle("-fx-background-color: #fff0d2; -fx-border-color: #a87b45; -fx-border-radius: 7; -fx-background-radius: 7; -fx-font-size: 15;"); }
            else if(node instanceof Button){ Button b=(Button)node; b.setPrefSize(320,48); boolean primary=b.isDefaultButton(); b.setStyle("-fx-background-color: linear-gradient(to bottom,"+(primary?"#54732d,#233e16":"#ad652c,#6b2b13")+"); -fx-border-color: #d5a84b; -fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8; -fx-text-fill: #fff3d1; -fx-font-weight: bold; -fx-font-size: 17;"); }
            else if(node instanceof Label && node==panel.getChildren().get(0)){ ((Label)node).setStyle("-fx-background-color: #304b20; -fx-border-color: #d5a84b; -fx-border-width: 3; -fx-background-radius: 9; -fx-border-radius: 9; -fx-text-fill: #fff3d1; -fx-font-size: 25; -fx-font-weight: bold; -fx-padding: 7 35;"); }
        }
    }
    public static Scene scene(VBox panel, boolean chefs) {
        StackPane root=new StackPane();
        ImageView bg=image("/02_background_and_logo/restaurant_background.png",1200,800);
        bg.setPreserveRatio(false); bg.fitWidthProperty().bind(root.widthProperty()); bg.fitHeightProperty().bind(root.heightProperty());
        root.getChildren().add(bg);
        panel.setMaxSize(chefs?500:920,Region.USE_PREF_SIZE);
        panel.setStyle("-fx-background-color: linear-gradient(to bottom,#fff0cb,#e9bd7e); -fx-background-radius: 22; -fx-border-radius: 22; -fx-border-color: #9c602b; -fx-border-width: 5; -fx-effect: dropshadow(gaussian,#39210e,18,0.3,0,4);");
        if(chefs){ panel.setSpacing(10); panel.setPadding(new Insets(20,32,24,32)); panel.getChildren().addListener((javafx.collections.ListChangeListener<javafx.scene.Node>) change -> styleAccount(panel)); styleAccount(panel); }
        if(chefs){
            ImageView left=image("/01_characters/chef_boy/chef_boy_front.png",370,590), right=image("/01_characters/chef_girl/chef_girl_front.png",370,590);
            StackPane.setAlignment(left,Pos.BOTTOM_LEFT); StackPane.setAlignment(right,Pos.BOTTOM_RIGHT);
            root.getChildren().addAll(left,right);
            VBox center=new VBox(0,image("/02_background_and_logo/logo_kitchen_panic.png",350,210),panel); center.setAlignment(Pos.CENTER); center.setMaxWidth(500); center.setMaxHeight(Region.USE_PREF_SIZE); root.getChildren().add(center);
        } else root.getChildren().add(panel);
        Scene scene=new Scene(root,1200,800); java.net.URL css=Assets.url("/style.css"); if(css!=null)scene.getStylesheets().add(css.toExternalForm()); return scene;
    }
}
