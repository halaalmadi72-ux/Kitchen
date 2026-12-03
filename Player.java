package kitchenpanicmainpage;

public class Player {
    private final String username;
    private String displayName;
    public Player(String username, String displayName) { this.username = username; this.displayName = displayName; }
    public String getUsername() { return username; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String name) { displayName = name; }
}
