package interface_adapter.manage_pantry;

import use_case.manage_pantry.AddIngredientOutputBoundary;
import use_case.manage_pantry.AddIngredientOutputData;

public class AddIngredientPresenter implements AddIngredientOutputBoundary {
    private final PantryViewModel pantryViewModel;

    public AddIngredientPresenter(PantryViewModel pantryViewModel) {
        this.pantryViewModel = pantryViewModel;
    }

    @Override
    public void prepareSuccessView(AddIngredientOutputData outputData) {
        pantryViewModel.setIngredients(outputData.getPantryIngredients());
        pantryViewModel.setMessage("Added " + outputData.getIngredientName() + ".");
        pantryViewModel.setError("");
        pantryViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        pantryViewModel.setMessage("");
        pantryViewModel.setError(errorMessage);
        pantryViewModel.notifyStateChanged();
    }
}
