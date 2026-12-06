package use_case.set_preferences;

import entity.DietaryPreferences;

public class SetPreferencesInteractor implements SetPreferencesInputBoundary {
    private final PreferencesDataAccessInterface dataAccess;
    private final SetPreferencesOutputBoundary presenter;

    public SetPreferencesInteractor(PreferencesDataAccessInterface dataAccess,
                                    SetPreferencesOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(SetPreferencesInputData in) {
        int min;
        int max;
        try {
            min = Integer.parseInt(in.getMinCalories().trim());
            max = Integer.parseInt(in.getMaxCalories().trim());
        } catch (NumberFormatException e) {
            presenter.prepareFailView("Calories must be whole numbers.");
            return;
        }

        DietaryPreferences prefs =
                new DietaryPreferences(in.getAllergies(), in.isVegan(), min, max);

        if (!prefs.isValidRange()) {
            presenter.prepareFailView(
                    "Calories can't be negative, and min can't be greater than max.");
            return;
        }

        dataAccess.savePreferences(prefs);
        presenter.prepareSuccessView(new SetPreferencesOutputData(
                prefs.getAllergies(), prefs.isVegan(),
                prefs.getMinCalories(), prefs.getMaxCalories()));
    }
}
