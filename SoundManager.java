package kitchenpanicmainpage;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;
public class SoundManager {
    private static final java.util.prefs.Preferences prefs=java.util.prefs.Preferences.userNodeForPackage(SoundManager.class);
    private static double musicVolume=prefs.getDouble("music",0.5), effectsVolume=prefs.getDouble("effects",0.7);
    private static String currentPath;
    public static void setFullscreen(boolean value){prefs.putBoolean("fullscreen",value);}
    public static boolean getFullscreen(){return prefs.getBoolean("fullscreen",false);}
    private static MediaPlayer music;
    public static double getMusicVolume() { return musicVolume; }
    public static double getEffectsVolume() { return effectsVolume; }
    public static void setMusicVolume(double value) { musicVolume = Math.max(0,Math.min(1,value)); prefs.putDouble("music",musicVolume); if(music != null) music.setVolume(musicVolume); }
    public static void setEffectsVolume(double value) { effectsVolume = Math.max(0,Math.min(1,value)); prefs.putDouble("effects",effectsVolume); }
    public static void playMusic(String path) {
        URL url = Assets.url(path);
        if (url == null) { path = "/sounds/music.mp3"; url = Assets.url(path); }
        if(music != null && path.equals(currentPath)) return;
        stopMusic(); if(url == null) return;
        try { music = new MediaPlayer(new Media(url.toExternalForm())); music.setVolume(musicVolume); music.setCycleCount(MediaPlayer.INDEFINITE); music.play(); currentPath=path; } catch(RuntimeException ex) { System.err.println(ex.getMessage()); }
    }
    public static void stopMusic() { currentPath=null; if(music != null) { music.stop(); music.dispose(); music = null; } }
    public static void playEffect(String path) {
        URL url = Assets.url(path); if(url == null) return;
        try { AudioClip clip = new AudioClip(url.toExternalForm()); clip.play(effectsVolume); } catch(RuntimeException ex) { System.err.println(ex.getMessage()); }
    }
}
