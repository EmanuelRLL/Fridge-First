package use_case.set_preferences;

import java.util.Set;

public class SetPreferencesInputData {
    private final Set<String> allergies;
    private final boolean vegan;
    private final String minCalories;
    private final String maxCalories;

    public SetPreferencesInputData(Set<String> allergies, boolean vegan,
                                   String minCalories, String maxCalories) {
        this.allergies = allergies;
        this.vegan = vegan;
        this.minCalories = minCalories;
        this.maxCalories = maxCalories;
    }

    public Set<String> getAllergies() {
        return allergies;
    }

    public boolean isVegan() {
        return vegan;
    }

    public String getMinCalories() {
        return minCalories;
    }

    public String getMaxCalories() {
        return maxCalories;
    }

}
