package use_case.manage_pantry;

import entity.Ingredient;
import entity.Pantry;

import java.util.ArrayList;
import java.util.List;

public class RemoveIngredientInteractor implements RemoveIngredientInputBoundary {
    private final ManagePantryDataAccessInterface pantryDataAccessObject;
    private final RemoveIngredientOutputBoundary removeIngredientPresenter;

    public RemoveIngredientInteractor(ManagePantryDataAccessInterface pantryDataAccessObject,
                                      RemoveIngredientOutputBoundary removeIngredientPresenter) {
        this.pantryDataAccessObject = pantryDataAccessObject;
        this.removeIngredientPresenter = removeIngredientPresenter;
    }

    @Override
    public void execute(RemoveIngredientInputData inputData) {
        String ingredientName = inputData.getIngredientName();
        if (ingredientName == null || ingredientName.trim().isEmpty()) {
            removeIngredientPresenter.prepareFailView("Ingredient name can't be empty.");
            return;
        }
        Ingredient ingredient = new Ingredient(ingredientName);
        Pantry currentPantry = pantryDataAccessObject.getPantry();
        if (!currentPantry.remove(ingredient)) {
            removeIngredientPresenter.prepareFailView(
                    ingredient.getName() + " is not in your pantry.");
            return;
        }
        pantryDataAccessObject.savePantry(currentPantry);
        List<String> names = new ArrayList<>();
        for (Ingredient i : currentPantry.getIngredients()) {
            names.add(i.getName());
        }
        RemoveIngredientOutputData outputData =
                new RemoveIngredientOutputData(ingredient.getName(), names);
        removeIngredientPresenter.prepareSuccessView(outputData);
    }
}
