package interface_adapter.set_preferences;

import use_case.set_preferences.setPreferencesInputBoundary;
import use_case.set_preferences.setPreferencesInputData;

import java.util.Set;

public class setPreferencesController {
    private final setPreferencesInputBoundary interactor;

    public setPreferencesController(setPreferencesInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(Set<String> allergies, boolean vegan, String min, String max) {
        interactor.execute(new setPreferencesInputData(allergies, vegan, min, max));
    }
}
