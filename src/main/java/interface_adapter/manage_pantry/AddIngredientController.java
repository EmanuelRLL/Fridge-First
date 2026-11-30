package interface_adapter.manage_pantry;

import use_case.manage_pantry.AddIngredientInputBoundary;
import use_case.manage_pantry.AddIngredientInputData;

public class AddIngredientController {
    private final AddIngredientInputBoundary addIngredientInteractor;

    public AddIngredientController(AddIngredientInputBoundary addIngredientInteractor) {
        this.addIngredientInteractor = addIngredientInteractor;
    }

    public void execute(String ingredientName) {
        AddIngredientInputData inputData = new AddIngredientInputData(ingredientName);
        addIngredientInteractor.execute(inputData);
    }
}
