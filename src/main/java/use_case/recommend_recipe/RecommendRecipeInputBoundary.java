package use_case.recommend_recipe;

import java.io.IOException;

public interface RecommendRecipeInputBoundary {

    // Defines the entry point for recipe recommendations.
    void execute(RecommendRecipeInputData input)
            throws IOException, InterruptedException;
}
