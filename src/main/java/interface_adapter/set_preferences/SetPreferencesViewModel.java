package interface_adapter.set_preferences;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class SetPreferencesViewModel {
    public static final String PROPERTY = "state";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private SetPreferencesState state = new SetPreferencesState();

    public SetPreferencesState getState() {
        return state;
    }

    public void setState(SetPreferencesState state) {
        this.state = state;
    }

    public void firePropertyChanged() {
        support.firePropertyChange(PROPERTY, null, state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
