package use_case.set_preferences;

import entity.DietaryPreferences;

public interface PreferencesDataAccessInterface {
    DietaryPreferences getPreferences();

    void savePreferences(DietaryPreferences preferences);
}
