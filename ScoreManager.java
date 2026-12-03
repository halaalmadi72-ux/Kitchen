package kitchenpanicmainpage;

import java.nio.file.*;
import java.io.*;
import java.time.Instant;
import java.util.*;
public class ScoreManager {
    private static final Path FILE=Paths.get("game-data","scores.csv");
    public static void saveScore(int level,int score,int stars,boolean won) throws IOException {
        Player p=PlayerManager.getCurrentPlayer(); String user=p==null?"guest":"user-"+p.getUsername();
        Files.createDirectories(FILE.getParent());
        if(!Files.exists(FILE)) Files.write(FILE,Collections.singletonList("player,level,score,stars,won,time"));
        Files.write(FILE,Collections.singletonList(user+","+level+","+score+","+stars+","+won+","+Instant.now()),StandardOpenOption.APPEND);
    }
    public static List<String> getHistory() throws IOException { return Files.exists(FILE)?Files.readAllLines(FILE):new ArrayList<>(); }
}
