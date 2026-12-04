package data_access;

import entity.Ingredient;
import entity.Recipe;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.manage_favourites.FavouritesDataAccessInterface;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Saves favourite recipes to a JSON file, The format is:
 * { "favourites": [ { "id": ..., "title": "...", "calories": ...,
 *     "ingredients": ["..."], "missingIngredients": ["..."],
 *     "instructions": ["..."], "vegan": ... } ] }
 */
public class JsonFavouritesDataAccessObject implements FavouritesDataAccessInterface {
    private static final String FAVOURITES_KEY = "favourites";
    private final Path filePath;
    // The keys are recipe ids, keeps the order recipes were added in.
    private final Map<Integer, Recipe> favouritesMap = new LinkedHashMap<>();

    public JsonFavouritesDataAccessObject(String filePath) {
        this.filePath = Paths.get(filePath);
        load();
    }

    @Override
    public void save(Recipe recipe) {
        favouritesMap.put(recipe.getId(), recipe);
        writeFile();
    }

    @Override
    public List<Recipe> getAll() {
        return new ArrayList<>(favouritesMap.values());
    }

    @Override
    public boolean contains(Recipe recipe) {
        return favouritesMap.containsKey(recipe.getId());
    }

    @Override
    public void remove(Recipe recipe) {
        favouritesMap.remove(recipe.getId());
        writeFile();
    }

    private void load() {
        if (!Files.exists(filePath)) {
            return;
        }
        try {
            JSONObject root = new JSONObject(Files.readString(filePath));
            JSONArray recipes = root.optJSONArray(FAVOURITES_KEY);
            if (recipes == null) {
                return;
            }
            for (int i = 0; i < recipes.length(); i++) {
                Recipe recipe = toRecipe(recipes.getJSONObject(i));
                favouritesMap.put(recipe.getId(), recipe);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not read favourites file: " + filePath, e);
        }
    }

    private void writeFile() {
        JSONArray recipesJSONArray = new JSONArray();
        for (Recipe recipe : favouritesMap.values()) {
            recipesJSONArray.put(toJson(recipe));
        }
        JSONObject root = new JSONObject();
        root.put(FAVOURITES_KEY, recipesJSONArray);
        try {
            Files.writeString(filePath, root.toString(2));
        } catch (IOException exception) {
            throw new RuntimeException("Could not save favourites file: " + filePath, exception);
        }
    }
    /**
        Helper to turn a Recipe object into a valid JSONObject.
     */
    private JSONObject toJson(Recipe recipe) {
        JSONObject recipeJSONObject = new JSONObject();
        recipeJSONObject.put("id", recipe.getId());
        recipeJSONObject.put("title", recipe.getTitle());
        if (recipe.hasCalories()) {
            recipeJSONObject.put("calories", recipe.getCalories());
        }
        recipeJSONObject.put("ingredients", ingredientNames(recipe.getIngredients()));
        recipeJSONObject.put("missingIngredients", ingredientNames(recipe.getMissingIngredients()));
        recipeJSONObject.put("instructions", new JSONArray(recipe.getInstructions()));
        recipeJSONObject.put("vegan", recipe.isVegan());
        return recipeJSONObject;
    }

    /**
     Helper to turn a JSONObject into a valid Recipe.
     */
    private Recipe toRecipe(JSONObject json) {
        Double calories;
        if (json.has("calories")) {
            calories = json.getDouble("calories");
        } else {
            calories = null;
        }
        List<String> instructions = new ArrayList<>();
        JSONArray steps = json.optJSONArray("instructions");
        if (steps != null) {
            for (int i = 0; i < steps.length(); i++) {
                instructions.add(steps.getString(i));
            }
        }
        return new Recipe(
                json.getInt("id"),
                json.getString("title"),
                calories,
                ingredients(json.optJSONArray("ingredients")),
                ingredients(json.optJSONArray("missingIngredients")),
                instructions,
                json.optBoolean("vegan", false));
    }

    /**
     * Helper: Get the ingredients' names in a list of ingredients, and return them in a JSONArray.
     */
    private JSONArray ingredientNames(List<Ingredient> ingredients) {
        JSONArray names = new JSONArray();
        for (Ingredient ingredient : ingredients) {
            names.put(ingredient.getName());
        }
        return names;
    }

    /**
     * Helper: Get a list of ingredients from a JSONArray of their names.
     */
    private List<Ingredient> ingredients(JSONArray names) {
        List<Ingredient> result = new ArrayList<>();
        if (names != null) {
            for (int i = 0; i < names.length(); i++) {
                result.add(new Ingredient(names.getString(i)));
            }
        }
        return result;
    }
}
