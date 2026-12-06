package use_case.recommend_recipe;

import entity.DietaryPreferences;
import entity.Pantry;

public class RecommendRecipeInputData {

    // Stores the input data for recipe recommendations.
    private final Pantry pantry;
    private final DietaryPreferences preferences;
    private final double targetCalories;

    // Initializes the recommendation input data.
    public RecommendRecipeInputData(
            Pantry pantry,
            DietaryPreferences preferences,
            double targetCalories) {

        this.pantry = pantry;
        this.preferences = preferences;
        this.targetCalories = targetCalories;
    }

    // Provides access to the input data.
    public Pantry getPantry() {
        return pantry;
    }

    public DietaryPreferences getPreferences() {
        return preferences;
    }

    public double getTargetCalories() {
        return targetCalories;
    }
}
