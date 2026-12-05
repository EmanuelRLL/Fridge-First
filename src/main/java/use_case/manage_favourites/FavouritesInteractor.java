package use_case.manage_favourites;

import entity.Recipe;

public class FavouritesInteractor implements FavouritesInputBoundary {
    private final AddFavouriteInteractor addInteractor;
    private final RemoveFavouriteInteractor removeInteractor;
    private final FavouritesDataAccessInterface dataAccess;

    public FavouritesInteractor(AddFavouriteInteractor addInteractor,
                                RemoveFavouriteInteractor removeInteractor,
                                FavouritesDataAccessInterface dataAccess) {
        this.addInteractor = addInteractor;
        this.removeInteractor = removeInteractor;
        this.dataAccess = dataAccess;
    }

    @Override
    public void add(Recipe recipe) {
        addInteractor.execute(recipe);
    }

    @Override
    public void remove(Recipe recipe) {
        removeInteractor.execute(recipe);
    }

    @Override
    public boolean isFavourite(Recipe recipe) {
        return recipe != null && dataAccess.contains(recipe);
    }
}
