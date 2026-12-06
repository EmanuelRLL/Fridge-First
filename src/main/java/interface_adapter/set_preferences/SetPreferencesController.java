package interface_adapter.set_preferences;

import use_case.set_preferences.SetPreferencesInputBoundary;
import use_case.set_preferences.SetPreferencesInputData;

import java.util.Set;

public class SetPreferencesController {
    private final SetPreferencesInputBoundary interactor;

    public SetPreferencesController(SetPreferencesInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(Set<String> allergies, boolean vegan, String min, String max) {
        interactor.execute(new SetPreferencesInputData(allergies, vegan, min, max));
    }
}
