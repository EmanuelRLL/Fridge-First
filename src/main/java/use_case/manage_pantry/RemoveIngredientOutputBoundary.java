package use_case.manage_pantry;

public interface RemoveIngredientOutputBoundary {
    void prepareSuccessView(RemoveIngredientOutputData outputData);

    void prepareFailView(String errorMessage);
}
