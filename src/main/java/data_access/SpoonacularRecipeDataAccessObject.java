package data_access;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import entity.Ingredient;
import entity.Pantry;
import entity.Recipe;
import use_case.recommend_recipe.RecommendRecipeDataAccessInterface;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SpoonacularRecipeDataAccessObject implements RecommendRecipeDataAccessInterface {

    private static final String BASE_URL =
            "https://api.spoonacular.com/recipes";

    private final String apiKey;
    private final HttpClient client;

    public SpoonacularRecipeDataAccessObject() {
        this.apiKey = loadApiKey();
        this.client = HttpClient.newHttpClient();
    }

    private String loadApiKey() {
        try {
            for (String line : Files.readAllLines(Path.of(".env"))) {
                if (line.startsWith("SPOONACULAR_API_KEY=")) {
                    String key = line.substring(
                            "SPOONACULAR_API_KEY=".length()).trim();

                    if (!key.isEmpty()) {
                        return key;
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Could not read .env file", e);
        }

        throw new IllegalStateException("API key not found");
    }

    // Sends an HTTP request and returns the response as JSON.
    private JsonElement sendRequest(String endpoint)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .header("x-api-key", apiKey)
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {

            System.err.println("Status code: " + response.statusCode());
            System.err.println("Response: " + response.body());

            throw new IOException(
                    "Spoonacular API error: " + response.statusCode());
        }

        return JsonParser.parseString(response.body());
    }

    // Converts pantry ingredients into a comma-separated string.
    private String getIngredientQuery(Pantry pantry) {
        return pantry.getIngredients().stream()
                .map(Ingredient::getName)
                .collect(Collectors.joining(","));
    }

    // Retrieves up to 20 recipes based on available pantry ingredients.
    public JsonArray findRecipesByIngredients(Pantry pantry)
            throws IOException, InterruptedException {

        String ingredients = getIngredientQuery(pantry);

        if (ingredients.isBlank()) {
            return new JsonArray();
        }

        // Builds the API request URL.
        String endpoint = "/findByIngredients"
                + "?ingredients="
                + URLEncoder.encode(ingredients, StandardCharsets.UTF_8)
                + "&number=20"
                + "&ranking=2"
                + "&ignorePantry=false";

        return sendRequest(endpoint).getAsJsonArray();
    }

    // Retrieves detailed recipe and nutrition information in bulk.
    private JsonArray getRecipeInformationBulk(JsonArray candidates)
            throws IOException, InterruptedException {

        if (candidates.isEmpty()) {
            return new JsonArray();
        }

        List<String> ids = new ArrayList<>();

        // Collects recipe IDs from the search results.
        for (JsonElement candidate : candidates) {
            int id = candidate.getAsJsonObject()
                    .get("id").getAsInt();

            ids.add(String.valueOf(id));
        }

        // Builds the request URL with nutrition information enabled.
        String endpoint = "/informationBulk"
                + "?ids=" + String.join(",", ids)
                + "&includeNutrition=true";

        return sendRequest(endpoint).getAsJsonArray();
    }

    // Extracts calories per serving from the nutrition data.
    private Double extractCalories(JsonObject recipe) {

        if (!recipe.has("nutrition")) {
            return null;
        }

        JsonArray nutrients = recipe
                .getAsJsonObject("nutrition")
                .getAsJsonArray("nutrients");

        for (JsonElement element : nutrients) {
            JsonObject nutrient = element.getAsJsonObject();

            if (nutrient.get("name").getAsString().equals("Calories")) {
                return nutrient.get("amount").getAsDouble();
            }
        }

        return null;
    }

    // Converts a JSON array of ingredients into Ingredient objects.
    private List<Ingredient> extractIngredients(JsonArray array) {

        List<Ingredient> ingredients = new ArrayList<>();

        for (JsonElement element : array) {
            JsonObject ingredient = element.getAsJsonObject();

            String name = ingredient.get("name").getAsString();

            ingredients.add(new Ingredient(name));
        }

        return ingredients;
    }

    // Extracts cooking instructions from the recipe details.
    private List<String> extractInstructions(JsonObject recipe) {

        List<String> instructions = new ArrayList<>();

        if (!recipe.has("analyzedInstructions")) {
            return instructions;
        }

        JsonArray sections =
                recipe.getAsJsonArray("analyzedInstructions");

        for (JsonElement section : sections) {

            JsonArray steps = section.getAsJsonObject()
                    .getAsJsonArray("steps");

            for (JsonElement step : steps) {
                instructions.add(step.getAsJsonObject()
                        .get("step").getAsString());
            }
        }

        return instructions;
    }

    // Combines search results and recipe details using recipe IDs.
    private List<Recipe> convertToRecipes(
            JsonArray candidates, JsonArray details) {

        List<Recipe> recipes = new ArrayList<>();

        for (JsonElement candidate : candidates) {
            JsonObject searchResult = candidate.getAsJsonObject();
            int id = searchResult.get("id").getAsInt();

            for (JsonElement detail : details) {
                JsonObject recipeDetail = detail.getAsJsonObject();

                if (recipeDetail.get("id").getAsInt() == id) {
                    recipes.add(createRecipe(searchResult, recipeDetail));
                    break;
                }
            }
        }

        return recipes;
    }

    // Creates a Recipe object from the combined API data.
    private Recipe createRecipe(
            JsonObject searchResult, JsonObject detail) {

        int id = detail.get("id").getAsInt();
        String title = detail.get("title").getAsString();
        Double calories = extractCalories(detail);

        List<Ingredient> ingredients = extractIngredients(
                detail.getAsJsonArray("extendedIngredients"));

        List<Ingredient> missingIngredients = extractIngredients(
                searchResult.getAsJsonArray("missedIngredients"));

        List<String> instructions = extractInstructions(detail);

        boolean vegan = detail.has("vegan")
                && detail.get("vegan").getAsBoolean();

        return new Recipe(
                id,
                title,
                calories,
                ingredients,
                missingIngredients,
                instructions,
                vegan
        );
    }

    // Searches recipes and returns a list of Recipe objects.
    public List<Recipe> getRecipes(Pantry pantry)
            throws IOException, InterruptedException {

        JsonArray candidates = findRecipesByIngredients(pantry);

        JsonArray details = getRecipeInformationBulk(candidates);

        return convertToRecipes(candidates, details);
    }
}
