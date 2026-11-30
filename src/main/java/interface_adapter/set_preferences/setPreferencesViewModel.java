package interface_adapter.set_preferences;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class setPreferencesViewModel {
    public static final String PROPERTY = "state";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private setPreferencesState state = new setPreferencesState();

    public setPreferencesState getState() {
        return state;
    }
    public void setState(setPreferencesState state) {
        this.state = state;
    }

    public void firePropertyChanged() {
        support.firePropertyChange(PROPERTY, null, state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
