package use_case.manage_pantry;

import entity.Ingredient;
import entity.Pantry;

import java.util.ArrayList;
import java.util.List;

public class AddIngredientInteractor implements AddIngredientInputBoundary {
    private final ManagePantryDataAccessInterface pantryDataAccessObject;
    private final AddIngredientOutputBoundary addIngredientPresenter;

    public AddIngredientInteractor(ManagePantryDataAccessInterface pantryDataAccessObject,
                                   AddIngredientOutputBoundary addIngredientPresenter) {
        this.pantryDataAccessObject = pantryDataAccessObject;
        this.addIngredientPresenter = addIngredientPresenter;
    }

    @Override
    public void execute(AddIngredientInputData inputData) {
        String ingredientName = inputData.getIngredientName();
        if (ingredientName == null || ingredientName.trim().isEmpty()) {
            addIngredientPresenter.prepareFailView("Ingredient name can't be empty.");
            return;
        }
        Ingredient ingredient = new Ingredient(ingredientName);
        Pantry currentPantry = pantryDataAccessObject.getPantry();
        if (!currentPantry.add(ingredient)) {
            addIngredientPresenter.prepareFailView(
                    ingredient.getName() + " is already in your pantry.");
            return;
        }
        pantryDataAccessObject.savePantry(currentPantry);
        List<String> names = new ArrayList<>();
        for (Ingredient i : currentPantry.getIngredients()) {
            names.add(i.getName());
        }
        AddIngredientOutputData outputData =
                new AddIngredientOutputData(ingredient.getName(), names);
        addIngredientPresenter.prepareSuccessView(outputData);
    }
}
