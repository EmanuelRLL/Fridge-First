package use_case.manage_pantry;

public class AddIngredientInputData {
    private final String ingredientName;

    public AddIngredientInputData(String ingredientName) {
        this.ingredientName = ingredientName;
    }

    String getIngredientName() {
        return ingredientName;
    }
}
