package interface_adapter.manage_favourites;

import entity.Recipe;
import use_case.manage_favourites.FavouritesInputBoundary;

/**
 * Command Interface Implementation: add a recipe to favourites.
 * Its undo is the opposite action: remove that same recipe.
 */
public class AddFavouriteCommand implements FavouriteCommand {
    private final FavouritesInputBoundary favouritesInteractor;
    private final Recipe recipe;

    public AddFavouriteCommand(FavouritesInputBoundary favouritesInteractor, Recipe recipe) {
        this.favouritesInteractor = favouritesInteractor;
        this.recipe = recipe;
    }

    @Override
    public boolean execute() {
        boolean willChange = !favouritesInteractor.isFavourite(recipe);
        favouritesInteractor.add(recipe);
        return willChange;
    }

    @Override
    public void undo() {
        favouritesInteractor.remove(recipe);
    }
}
