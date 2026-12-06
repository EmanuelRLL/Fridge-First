package use_case.recommend_recipe;

import entity.Pantry;
import entity.Recipe;

import java.io.IOException;
import java.util.List;

public interface RecommendRecipeDataAccessInterface {

    // Defines the method for retrieving candidate recipes.
    List<Recipe> getRecipes(Pantry pantry)
            throws IOException, InterruptedException;
}
