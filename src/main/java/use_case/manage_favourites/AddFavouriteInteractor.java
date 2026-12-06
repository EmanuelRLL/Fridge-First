package use_case.manage_favourites;

import entity.Recipe;

public class AddFavouriteInteractor {
    private final FavouritesDataAccessInterface dataAccess;
    private final FavouritesOutputBoundary presenter;

    public AddFavouriteInteractor(FavouritesDataAccessInterface dataAccess,
                                  FavouritesOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    public void execute(Recipe recipe) {
        if (recipe == null) {
            presenter.prepareFailView("Select a recipe first.");
            return;
        }
        if (dataAccess.contains(recipe)) {
            presenter.prepareFailView(
                    "\"" + recipe.getTitle() + "\" is already in your favourites.");
            return;
        }

        dataAccess.save(recipe);
        presenter.prepareSuccessView(new FavouritesOutputData(
                FavouritesOutputData.ACTION_ADDED, recipe, dataAccess.getAll()));
    }
}
