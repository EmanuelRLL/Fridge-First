package interface_adapter.manage_favourites;

/**
 * Command Interface: Representing one user action.
 * In this case: "add favourite" or "remove favourite".
 */
public interface FavouriteCommand {
    /**
     * Executes the action.
     *
     * @return true if the favourites list actually changed, and false when, for example,
     * the recipe was already a favourite recipe.
     */
    boolean execute();

    /**
     * Reverses what execute() did.
     */
    void undo();
}
