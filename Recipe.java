package kitchenpanicmainpage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Recipe {

    private String name;
    private ArrayList<String> ingredients;

    public Recipe(String name, String... ingredients) {
        this.name = name;
        this.ingredients = new ArrayList<>(
                Arrays.asList(ingredients));
    }

    public String getName() {
        return name;
    }

    public ArrayList<String> getIngredients() {
        return new ArrayList<>(ingredients);
    }

    // Checks ingredients regardless of selection order.
    // Missing, extra or duplicate ingredients are incorrect.
    public boolean isCorrect(List<String> selectedIngredients) {

        ArrayList<String> required =
                new ArrayList<>(ingredients);

        ArrayList<String> selected =
                new ArrayList<>(selectedIngredients);

        Collections.sort(required);
        Collections.sort(selected);

        return required.equals(selected);
    }
}
