package kitchenpanicmainpage;

import java.util.Locale;

/**
 * Educational content for Kitchen Panic: Saudi culinary heritage and
 * food-waste awareness. Keeping all the text here makes it easy for the
 * team to review, correct or translate it in one place.
 */
public final class Heritage {

    private Heritage() {}

    // ==================== DISHES ====================

    public static String region(String dish) {
        switch (key(dish)) {
            case "kabsa":    return "Najd · Central Arabia";
            case "jareesh":  return "Najd · Central Arabia";
            case "saleeg":   return "Hejaz · Western Arabia";
            case "mutabbag": return "Hejaz · Western Arabia";
            case "areeka":   return "Hejaz & Najd";
            default:         return "Saudi Arabia";
        }
    }

    public static String story(String dish) {
        switch (key(dish)) {
            case "kabsa":
                return "Fragrant spiced rice cooked with chicken or lamb and tomatoes. "
                     + "Served on a large shared platter, it is widely seen as the Kingdom's signature dish.";
            case "jareesh":
                return "Crushed wheat simmered slowly until creamy, with yogurt or milk and "
                     + "topped with onions. A comforting favourite at family gatherings and in Ramadan.";
            case "saleeg":
                return "Creamy white rice cooked in milk and broth and served with chicken. "
                     + "A Hejazi classic that is often compared to a risotto.";
            case "mutabbag":
                return "A folded, pan-fried pastry stuffed with spiced minced meat, eggs and green onions. "
                     + "A beloved street-food snack, especially in Ramadan.";
            case "areeka":
                return "A warm, sweet dish of crumbled whole-wheat bread mixed with dates, ghee and honey, "
                     + "traditionally enjoyed as a filling dessert or breakfast.";
            default:
                return "A traditional dish from Saudi Arabia.";
        }
    }

    // ==================== LEVEL INTRODUCTIONS ====================

    public static String levelRegion(int level) {
        return level == 1 ? "Najd · The heart of Arabia"
             : level == 2 ? "Hejaz · Makkah, Madinah & Jeddah"
             : "Every region · One festive table";
    }

    public static String levelStory(int level) {
        if (level == 1) {
            return "Najd lies at the centre of the Kingdom and is known for hearty, slow-cooked, "
                 + "grain-based dishes. Welcome to your first shift: learn the kitchen, take orders "
                 + "and cook Kabsa and Jareesh with care.";
        }
        if (level == 2) {
            return "For centuries the Hejaz has welcomed pilgrims and traders from all over the world, "
                 + "and its food reflects that. More guests, less patience and more ingredients "
                 + "wait for you here.";
        }
        return "Dishes from across the Kingdom meet at one big festival. Five recipes, all sixteen "
             + "ingredients, rush-hour crowds and VIP guests. Cook with skill and waste almost nothing.";
    }

    public static String difficulty(int level) {
        return level == 1 ? "EASY" : level == 2 ? "MEDIUM" : "HARD";
    }

    // ==================== FOOD-WASTE TIPS ====================

    private static final String[] TIPS = {
        "Cook only what has been ordered. Every extra portion that is thrown away wastes food, water and effort.",
        "Check the recipe before you cook. A wrong dish wastes every ingredient inside it.",
        "Serve hot food quickly. A dish that goes cold and unserved ends up in the bin.",
        "Plan your portions. Saudi hospitality is generous, but generosity does not have to mean waste.",
        "Store leftovers safely and eat them within a day or two instead of throwing them away.",
        "Food that is still good can be shared. Food banks and charities collect surplus meals for families in need.",
        "Use the ingredients you already have first, and buy only what you will actually use.",
        "A plate you can finish is better than a huge plate left half-eaten."
    };

    public static String tip(int index) {
        return TIPS[Math.floorMod(index, TIPS.length)];
    }

    public static int tipCount() {
        return TIPS.length;
    }

    // ==================== WASTE RATING ====================

    // fraction = wasted portions / the level's waste limit
    public static String wasteRating(int wastedUnits, int limit) {
        if (wastedUnits <= 0) return "Zero-Waste Hero";
        double f = (double) wastedUnits / limit;
        if (f <= 0.25) return "Smart Chef";
        if (f <= 0.60) return "Getting There";
        return "Wasteful Kitchen";
    }

    public static String displayName(String ingredientId) {
        String[] words = ingredientId.split("_");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(w.substring(0, 1).toUpperCase(Locale.ROOT)).append(w.substring(1));
        }
        return sb.toString();
    }

    private static String key(String dish) {
        return dish == null ? "" : dish.toLowerCase(Locale.ROOT);
    }
}
