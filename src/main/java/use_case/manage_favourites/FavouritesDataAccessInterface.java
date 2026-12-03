package use_case.manage_favourites;

import entity.Recipe;

import java.util.List;

/**
 * THE DATA ACCESS INTERFACE: How the favourites use case saves and loads favourite recipes.
 */
public interface FavouritesDataAccessInterface {
    void save(Recipe recipe);

    List<Recipe> getAll();

    boolean contains(Recipe recipe);

    void remove(Recipe recipe);
}
