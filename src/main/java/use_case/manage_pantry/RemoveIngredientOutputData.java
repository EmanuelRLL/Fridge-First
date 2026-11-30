package use_case.manage_pantry;

import java.util.List;

public class RemoveIngredientOutputData {
    private final String ingredientName;
    private final List<String> pantryIngredients;

    public RemoveIngredientOutputData(String ingredientName, List<String> pantryIngredients) {
        this.ingredientName = ingredientName;
        this.pantryIngredients = pantryIngredients;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public List<String> getPantryIngredients() {
        return pantryIngredients;
    }
}
