package interface_adapter.set_preferences;

import use_case.set_preferences.SetPreferencesOutputBoundary;
import use_case.set_preferences.SetPreferencesOutputData;

public class setPreferencesPresenter implements SetPreferencesOutputBoundary {
    private final SetPreferencesViewModel viewModel;

    public setPreferencesPresenter(SetPreferencesViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SetPreferencesOutputData d) {
        SetPreferencesState s = viewModel.getState();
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
        SetPreferencesState s = viewModel.getState();
        s.setMessage("");
        s.setError(error);
        viewModel.firePropertyChanged();
    }
}
