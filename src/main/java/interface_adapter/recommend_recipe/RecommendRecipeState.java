package interface_adapter.recommend_recipe;

import entity.Recipe;

import java.util.List;

public class RecommendRecipeState {

    // Stores the current recommendation results and error message.
    private List<Recipe> recipes = List.of();
    private String errorMessage = "";

    // Provides access to the recommendation results.
    public List<Recipe> getRecipes() {
        return recipes;
    }

    public void setRecipes(List<Recipe> recipes) {
        this.recipes = List.copyOf(recipes);
    }

    // Provides access to the current error message.
    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
