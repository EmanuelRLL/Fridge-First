package use_case.manage_favourites;

import entity.Recipe;

import java.util.ArrayList;
import java.util.List;

public class FavouritesOutputData {
    public static final String ACTION_ADDED = "ADDED";
    public static final String ACTION_REMOVED = "REMOVED";

    private final String action;
    private final Recipe changed;
    private final List<Recipe> favourites;

    public FavouritesOutputData(String action, Recipe changed, List<Recipe> favourites) {
        this.action = action;
        this.changed = changed;
        this.favourites = new ArrayList<>(favourites);
    }

    public String getAction() {
        return action;
    }

    public Recipe getChanged() {
        return changed;
    }

    public List<Recipe> getFavourites() {
        return new ArrayList<>(favourites);
    }
}
