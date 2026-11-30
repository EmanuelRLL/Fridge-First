package interface_adapter.set_preferences;

import use_case.set_preferences.setPreferencesOutputBoundary;
import use_case.set_preferences.setPreferencesOutputData;

public class setPreferencesPresenter implements setPreferencesOutputBoundary {
    private final setPreferencesViewModel viewModel;

    public setPreferencesPresenter(setPreferencesViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(setPreferencesOutputData d) {
        setPreferencesState s = viewModel.getState();
        s.setAllergies(d.getAllergies());
        s.setVegan(d.isVegan());
        s.setMinCalories(String.valueOf(d.getMinCalories()));
        s.setMaxCalories(String.valueOf(d.getMaxCalories()));
        s.setError("");
        s.setMessage("Preferences saved.");
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String error) {
        setPreferencesState s = viewModel.getState();
        s.setMessage("");
        s.setError(error);
        viewModel.firePropertyChanged();
    }
}
