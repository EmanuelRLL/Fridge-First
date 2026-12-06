package data_access;

import entity.DietaryPreferences;
import use_case.set_preferences.PreferencesDataAccessInterface;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

/**
 * Saves and retrieves dietary preferences using a properties file.
 */
public class FilePreferencesDataAccessObject
        implements PreferencesDataAccessInterface {

    private final String filePath;

    public FilePreferencesDataAccessObject(String filePath) {
        this.filePath = filePath;
    }

    /**
     * Saves dietary preferences to the file.
     */
    @Override
    public void savePreferences(DietaryPreferences preferences) {

        Properties properties = new Properties();

        properties.setProperty("allergies",
                String.join(",", preferences.getAllergies()));

        properties.setProperty("vegan",
                String.valueOf(preferences.isVegan()));

        properties.setProperty("minCalories",
                String.valueOf(preferences.getMinCalories()));

        properties.setProperty("maxCalories",
                String.valueOf(preferences.getMaxCalories()));

        // Write the preferences to the file.
        try (FileOutputStream output = new FileOutputStream(filePath)) {
            properties.store(output, "Dietary Preferences");
        } catch (IOException e) {
            throw new RuntimeException("Failed to save preferences", e);
        }
    }

    /**
     * Loads previously saved dietary preferences.
     */
    @Override
    public DietaryPreferences getPreferences() {

        File file = new File(filePath);

        // No preferences have been saved yet.
        if (!file.exists()) {
            return null;
        }

        Properties properties = new Properties();

        // Read the saved preferences from the file.
        try (FileInputStream input = new FileInputStream(file)) {
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load preferences", e);
        }

        // Reconstruct the set of allergies.
        Set<String> allergies = new HashSet<>();
        String savedAllergies = properties.getProperty("allergies", "");

        if (!savedAllergies.isBlank()) {
            for (String allergy : savedAllergies.split(",")) {
                allergies.add(allergy.trim());
            }
        }

        boolean vegan = Boolean.parseBoolean(
                properties.getProperty("vegan"));

        int minCalories = Integer.parseInt(
                properties.getProperty("minCalories"));

        int maxCalories = Integer.parseInt(
                properties.getProperty("maxCalories"));

        // Reconstruct the DietaryPreferences entity.
        return new DietaryPreferences(
                allergies, vegan, minCalories, maxCalories);
    }
}
