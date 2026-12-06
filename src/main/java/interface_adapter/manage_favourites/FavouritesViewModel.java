package interface_adapter.manage_favourites;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class FavouritesViewModel {
    public static final String PROPERTY = "state";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final FavouritesState state = new FavouritesState();

    public FavouritesState getState() {
        return state;
    }

    public void firePropertyChanged() {
        support.firePropertyChange(PROPERTY, null, state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
