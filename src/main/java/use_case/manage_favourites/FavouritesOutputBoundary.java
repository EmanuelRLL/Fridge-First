package use_case.manage_favourites;

/**
 * THE OUTPUT BOUNDARY: What the interactor tells the presenter after add or remove.
 */
public interface FavouritesOutputBoundary {
    void prepareSuccessView(FavouritesOutputData outputData);

    void prepareFailView(String errorMessage);
}
