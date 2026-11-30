package use_case.manage_pantry;

public interface AddIngredientOutputBoundary {
    void prepareSuccessView(AddIngredientOutputData outputData);

    void prepareFailView(String errorMessage);
}
