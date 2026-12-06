package use_case.manage_favourites;

import entity.Recipe;

public class RemoveFavouriteInteractor {
    private final FavouritesDataAccessInterface dataAccess;
    private final FavouritesOutputBoundary presenter;

    public RemoveFavouriteInteractor(FavouritesDataAccessInterface dataAccess,
                                     FavouritesOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    public void execute(Recipe recipe) {
        // Empty-list alternative flow comes first.
        if (dataAccess.getAll().isEmpty()) {
            presenter.prepareFailView("You have no favourites to remove.");
            return;
        }
        if (recipe == null) {
            presenter.prepareFailView("Select a favourite to remove.");
            return;
        }
        if (!dataAccess.contains(recipe)) {
            presenter.prepareFailView(
                    "\"" + recipe.getTitle() + "\" is not in your favourites.");
            return;
        }

        dataAccess.remove(recipe);
        presenter.prepareSuccessView(new FavouritesOutputData(
                FavouritesOutputData.ACTION_REMOVED, recipe, dataAccess.getAll()));
    }
}
