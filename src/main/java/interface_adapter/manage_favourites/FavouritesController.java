package interface_adapter.manage_favourites;

import entity.Recipe;
import use_case.manage_favourites.FavouritesInputBoundary;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Controller for the favourite recipes implementation, utilizing a Command design pattern!
 */
public class FavouritesController {
    private final FavouritesInputBoundary favouritesInteractor;
    private final Deque<FavouriteCommand> history = new ArrayDeque<>();

    public FavouritesController(FavouritesInputBoundary favouritesInteractor) {
        this.favouritesInteractor = favouritesInteractor;
    }

    public void addFavourite(Recipe recipe) {
        run(new AddFavouriteCommand(favouritesInteractor, recipe));
    }

    public void removeFavourite(Recipe recipe) {
        run(new RemoveFavouriteCommand(favouritesInteractor, recipe));
    }

    /**
     * Undoes the most recent add or remove. Does nothing if there is nothing to undo.
     */
    public void undo() {
        if (!history.isEmpty()) {
            history.pop().undo();
        }
    }

    /**
     * Returns true if it's even possible to undo.
     */
    public boolean canUndo() {
        return !history.isEmpty();
    }

    private void run(FavouriteCommand command) {
        if (command.execute()) {
            history.push(command);
        }
    }
}
