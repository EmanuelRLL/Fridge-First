package interface_adapter.recommend_recipe;

import entity.DietaryPreferences;
import entity.Pantry;
import use_case.recommend_recipe.RecommendRecipeInputBoundary;
import use_case.recommend_recipe.RecommendRecipeInputData;

import java.io.IOException;

public class RecommendRecipeController {

    private final RecommendRecipeInputBoundary interactor;

    // Initializes the controller with the recommendation use case.
    public RecommendRecipeController(
            RecommendRecipeInputBoundary interactor) {
        this.interactor = interactor;
    }

    // Passes user inputs to the recommendation use case.
    public void execute(
            Pantry pantry,
            DietaryPreferences preferences,
            double targetCalories)
            throws IOException, InterruptedException {

        RecommendRecipeInputData input =
                new RecommendRecipeInputData(
                        pantry, preferences, targetCalories);

        interactor.execute(input);
    }
}
