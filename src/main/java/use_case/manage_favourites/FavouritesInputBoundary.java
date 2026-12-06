package use_case.manage_favourites;

import entity.Recipe;

/**
 * What the controller (and the commands) can ask the favourites use case to do.
 */
public interface FavouritesInputBoundary {
    void add(Recipe recipe);

    void remove(Recipe recipe);

    /**
     * Returns true if the recipe is already saved as a favourite.
     */
    boolean isFavourite(Recipe recipe);
}
