package use_case.manage_pantry;

public class RemoveIngredientInputData {
    private final String ingredientName;

    public RemoveIngredientInputData(String ingredientName) {
        this.ingredientName = ingredientName;
    }

    String getIngredientName() {
        return ingredientName;
    }
}
