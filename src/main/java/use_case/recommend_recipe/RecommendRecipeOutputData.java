package use_case.recommend_recipe;

import entity.Recipe;

import java.util.List;

public class RecommendRecipeOutputData {

    // Stores the ranked recipe recommendations.
    private final List<Recipe> recipes;

    // Initializes the recommendation results.
    public RecommendRecipeOutputData(List<Recipe> recipes) {
        this.recipes = List.copyOf(recipes);
    }

    // Returns the recommended recipes.
    public List<Recipe> getRecipes() {
        return recipes;
    }
}
