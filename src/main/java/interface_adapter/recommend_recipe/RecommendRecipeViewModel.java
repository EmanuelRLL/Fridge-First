package interface_adapter.recommend_recipe;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class RecommendRecipeViewModel {

    private final RecommendRecipeState state =
            new RecommendRecipeState();

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    // Returns the current recommendation state.
    public RecommendRecipeState getState() {
        return state;
    }

    // Notifies the view when the recommendation state changes.
    public void firePropertyChanged() {
        support.firePropertyChange("state", null, state);
    }

    // Registers a listener for state changes.
    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
