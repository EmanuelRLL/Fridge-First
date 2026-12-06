package interface_adapter.set_preferences;

import java.util.HashSet;
import java.util.Set;

public class SetPreferencesState {
    private Set<String> allergies = new HashSet<>();
    private boolean vegan = false;
    private String minCalories = "0";
    private String maxCalories = "3000";
    private String error = "";
    private String message = "";

    public Set<String> getAllergies() {
        return allergies;
    }

    public void setAllergies(Set<String> allergies) {
        this.allergies = allergies;
    }

    public boolean isVegan() {
        return vegan;
    }

    public void setVegan(boolean vegan) {
        this.vegan = vegan;
    }

    public String getMinCalories() {
        return minCalories;
    }

    public void setMinCalories(String minCalories) {
        this.minCalories = minCalories;
    }

    public String getMaxCalories() {
        return maxCalories;
    }

    public void setMaxCalories(String maxCalories) {
        this.maxCalories = maxCalories;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
