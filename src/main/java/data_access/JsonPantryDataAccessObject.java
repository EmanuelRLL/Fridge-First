package data_access;

import entity.Ingredient;
import entity.Pantry;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.manage_pantry.ManagePantryDataAccessInterface;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Saves the pantry to a JSON file, for example:
 * { "pantry": ["milk", "eggs", "rice"] }
 */
public class JsonPantryDataAccessObject implements ManagePantryDataAccessInterface {
    private static final String PANTRY_KEY = "pantry";
    private final Path filePath;
    private final Pantry pantry = new Pantry();

    public JsonPantryDataAccessObject(String filePath) {
        this.filePath = Paths.get(filePath);
        load();
    }

    private void load() {
        if (!Files.exists(filePath)) {
            return;
        }
        try {
            JSONObject root = new JSONObject(Files.readString(filePath));
            JSONArray names = root.optJSONArray(PANTRY_KEY);
            if (names == null) {
                return;
            }
            for (int i = 0; i < names.length(); i++) {
                pantry.add(new Ingredient(names.getString(i)));
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not read pantry file: " + filePath, e);
        }
    }

    @Override
    public Pantry getPantry() {
        return pantry;
    }

    @Override
    public void savePantry(Pantry pantry) {
        JSONArray names = new JSONArray();
        for (Ingredient ingredient : pantry.getIngredients()) {
            names.put(ingredient.getName());
        }
        JSONObject root = new JSONObject();
        root.put(PANTRY_KEY, names);
        try {
            Files.writeString(filePath, root.toString(2));
        } catch (IOException e) {
            throw new RuntimeException("Could not save pantry file: " + filePath, e);
        }
    }
}
