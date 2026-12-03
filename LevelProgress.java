package kitchenpanicmainpage;

import java.nio.file.*;
import java.io.*;
public class LevelProgress {
    private static Path file() { Player p=PlayerManager.getCurrentPlayer(); return Paths.get("game-data", "progress-"+(p==null?"guest": "user-"+p.getUsername())+".txt"); }
    public static int getHighestUnlocked() {
        try { Path f=file(); return Files.exists(f)?Math.max(1,Math.min(3,Integer.parseInt(new String(Files.readAllBytes(f),java.nio.charset.StandardCharsets.UTF_8).trim()))):1; }
        catch(IOException | NumberFormatException ex) { System.err.println(ex.getMessage()); return 1; }
    }
    public static final boolean TEST_ALL_LEVELS = false; // Set false before submission.
    public static boolean isUnlocked(int level) { return level>=1 && level<=3 && (TEST_ALL_LEVELS || level<=getHighestUnlocked()); }
    public static void completeLevel(int level) throws IOException {
        if(level<1 || level>3 || !isUnlocked(level)) return;
        Path f=file(); Files.createDirectories(f.getParent()); Files.write(f, String.valueOf(Math.max(getHighestUnlocked(),Math.min(3,level+1))).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
