package interface_adapter.manage_pantry;

import java.util.ArrayList;
import java.util.List;

public class PantryViewModel {
    public static final String VIEW_NAME = "pantry";

    private final List<PantryViewModelListener> listeners = new ArrayList<>();

    private List<String> ingredients = new ArrayList<>();
    private String message = "";
    private String error = "";

    public List<String> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<String> ingredients) {
        this.ingredients = ingredients;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public void addListener(PantryViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (PantryViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
