package use_case.recommend_recipe;

public interface RecommendRecipeOutputBoundary {

    // Presents successful recommendation results.
    void prepareSuccessView(RecommendRecipeOutputData output);

    // Presents an error message.
    void prepareFailView(String errorMessage);
}
