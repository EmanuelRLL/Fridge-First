package interface_adapter.manage_pantry;

import use_case.manage_pantry.RemoveIngredientOutputBoundary;
import use_case.manage_pantry.RemoveIngredientOutputData;

public class RemoveIngredientPresenter implements RemoveIngredientOutputBoundary {
    private final PantryViewModel pantryViewModel;

    public RemoveIngredientPresenter(PantryViewModel pantryViewModel) {
        this.pantryViewModel = pantryViewModel;
    }

    @Override
    public void prepareSuccessView(RemoveIngredientOutputData outputData) {
        pantryViewModel.setIngredients(outputData.getPantryIngredients());
        pantryViewModel.setMessage("Removed " + outputData.getIngredientName() + ".");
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
