package interface_adapter.manage_favourites;

import entity.Recipe;
import use_case.manage_favourites.FavouritesInputBoundary;

/**
 * Command Interface Implementation: remove a recipe from favourites.
 * Its undo is the opposite action: add that same recipe back.
 */
public class RemoveFavouriteCommand implements FavouriteCommand {
    private final FavouritesInputBoundary favouritesInteractor;
    private final Recipe recipe;

    public RemoveFavouriteCommand(FavouritesInputBoundary favouritesInteractor, Recipe recipe) {
        this.favouritesInteractor = favouritesInteractor;
        this.recipe = recipe;
    }

    @Override
    public boolean execute() {
        boolean willChange = favouritesInteractor.isFavourite(recipe);
        favouritesInteractor.remove(recipe);
        return willChange;
    }

    @Override
    public void undo() {
        favouritesInteractor.add(recipe);
    }
}
