package use_case.set_preferences;

import java.util.Set;

public class SetPreferencesOutputData {
    private final Set<String> allergies;
    private final boolean vegan;
    private final int minCalories;
    private final int maxCalories;

    public SetPreferencesOutputData(Set<String> allergies, boolean vegan,
                                    int minCalories, int maxCalories) {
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

    public int getMinCalories() {
        return minCalories;
    }

    public int getMaxCalories() {
        return maxCalories;
    }
}
