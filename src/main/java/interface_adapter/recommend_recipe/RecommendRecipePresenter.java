package interface_adapter.recommend_recipe;

import use_case.recommend_recipe.RecommendRecipeOutputBoundary;
import use_case.recommend_recipe.RecommendRecipeOutputData;

import java.util.List;

public class RecommendRecipePresenter
        implements RecommendRecipeOutputBoundary {

    private final RecommendRecipeViewModel viewModel;

    // Initializes the presenter with the view model.
    public RecommendRecipePresenter(
            RecommendRecipeViewModel viewModel) {
        this.viewModel = viewModel;
    }

    // Updates the state with successful recommendation results.
    @Override
    public void prepareSuccessView(
            RecommendRecipeOutputData output) {

        RecommendRecipeState state = viewModel.getState();

        state.setRecipes(output.getRecipes());
        state.setErrorMessage("");

        viewModel.firePropertyChanged();
    }

    // Updates the state with an error message.
    @Override
    public void prepareFailView(String errorMessage) {

        RecommendRecipeState state = viewModel.getState();

        state.setRecipes(List.of());
        state.setErrorMessage(errorMessage);

        viewModel.firePropertyChanged();
    }
}
