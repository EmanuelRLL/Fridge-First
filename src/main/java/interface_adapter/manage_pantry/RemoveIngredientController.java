package interface_adapter.manage_pantry;

import use_case.manage_pantry.RemoveIngredientInputBoundary;
import use_case.manage_pantry.RemoveIngredientInputData;

public class RemoveIngredientController {
    private final RemoveIngredientInputBoundary removeIngredientInteractor;
    public RemoveIngredientController(RemoveIngredientInputBoundary removeIngredientInteractor) {
        this.removeIngredientInteractor = removeIngredientInteractor;
    }
    
    public void execute(String ingredientName){
        RemoveIngredientInputData inputData = new RemoveIngredientInputData(ingredientName);
        removeIngredientInteractor.execute(inputData);
    }
}
