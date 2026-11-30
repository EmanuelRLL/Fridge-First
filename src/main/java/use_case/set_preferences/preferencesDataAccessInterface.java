package use_case.set_preferences;

import entity.DietaryPreferences;

public interface preferencesDataAccessInterface {
    DietaryPreferences getPreferences();
    void savePreferences(DietaryPreferences preferences);
}
