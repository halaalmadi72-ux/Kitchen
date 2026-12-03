package kitchenpanicmainpage;
import java.util.ArrayList;
import java.util.Arrays;

public class LevelConfig {

    private int levelNumber;
    private String levelName;
    private int duration;
    private int maxCustomers;
    private int customerPatience;
    private int targetOrders;
    private ArrayList<Recipe> recipes;

    public LevelConfig(int levelNumber,
                       String levelName,
                       int duration,
                       int maxCustomers,
                       int customerPatience,
                       int targetOrders,
                       Recipe... recipes) {

        this.levelNumber = levelNumber;
        this.levelName = levelName;
        this.duration = duration;
        this.maxCustomers = maxCustomers;
        this.customerPatience = customerPatience;
        this.targetOrders = targetOrders;

        this.recipes = new ArrayList<>(
                Arrays.asList(recipes));
    }

    public int getLevelNumber() {
        return levelNumber;
    }

    public String getLevelName() {
        return levelName;
    }

    public int getDuration() {
        return duration;
    }

    public int getMaxCustomers() {
        return maxCustomers;
    }

    public int getCustomerPatience() {
        return customerPatience;
    }

    public int getTargetOrders() {
        return targetOrders;
    }

    public ArrayList<Recipe> getRecipes() {
        return new ArrayList<>(recipes);
    }


    // Number of selectable ingredient compartments for this level.
    public int getUnlockedIngredientCount() {
        if (levelNumber == 1) return 7;
        if (levelNumber == 2) return 12;
        return 16;
    }

    // All levels start with three lives.
    public int getLives() {
        return 3;
    }

    // ==================== DIFFICULTY TUNING ====================
    // Each level gets noticeably harder: customers arrive faster, wait for
    // less time, dishes take longer to cook, cooked food spoils sooner and
    // the food-waste allowance shrinks.

    // Seconds between normal customer arrivals.
    public int getArrivalInterval() {
        return levelNumber == 1 ? 14 : levelNumber == 2 ? 10 : 8;
    }

    // Seconds the stove needs to cook a dish.
    public int getCookSeconds() {
        return levelNumber == 1 ? 3 : 4;
    }

    // Seconds a cooked dish stays fresh. After that it spoils and is wasted.
    public int getHoldSeconds() {
        return levelNumber == 1 ? 30 : levelNumber == 2 ? 20 : 14;
    }

    // How many ingredient portions the kitchen may waste before it is shut down.
    public int getWasteLimit() {
        return levelNumber == 1 ? 16 : levelNumber == 2 ? 12 : 10;
    }

    // Seconds between "festival rush" bursts of extra guests (0 = no rushes).
    public int getRushInterval() {
        return levelNumber == 3 ? 50 : 0;
    }

    // Chance that a new guest is a VIP (less patience, double points).
    public double getVipChance() {
        return levelNumber == 3 ? 0.20 : 0.0;
    }

    // Level 1 teaches the basics: the order bubble shows the ingredients
    // and the matching ingredient slots glow.
    public boolean showsIngredientHints() {
        return levelNumber == 1;
    }

    // Random variation applied to each guest's patience (+/- this fraction).
    public double getPatienceVariance() {
        return levelNumber == 1 ? 0.0 : 0.10;
    }
}
