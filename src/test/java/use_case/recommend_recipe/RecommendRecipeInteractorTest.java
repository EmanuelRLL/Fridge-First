package use_case.recommend_recipe;

import entity.DietaryPreferences;
import entity.Ingredient;
import entity.Pantry;
import entity.Recipe;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class RecommendRecipeInteractorTest {

    // Creates a sample recipe for testing.
    private Recipe createRecipe(int id, double calories, int missingCount) {

        List<Ingredient> missing = new ArrayList<>();

        for (int i = 0; i < missingCount; i++) {
            missing.add(new Ingredient("ingredient" + i));
        }

        return new Recipe(
                id, "Recipe " + id, calories,
                missing, missing, List.of(), false
        );
    }

    // Creates an interactor without calling the real API.
    private RecommendRecipeInteractor createInteractor(
            List<Recipe> candidates) {

        return new RecommendRecipeInteractor(
                pantry -> candidates,
                new RecommendRecipeOutputBoundary() {
                    @Override
                    public void prepareSuccessView(
                            RecommendRecipeOutputData output) {
                    }

                    @Override
                    public void prepareFailView(String message) {
                    }
                }
        );
    }

    // Creates standard input data for testing.
    private RecommendRecipeInputData createInput() {

        Pantry pantry = new Pantry();
        pantry.add(new Ingredient("chicken"));

        DietaryPreferences preferences =
                new DietaryPreferences(Set.of(), false, 350, 650);

        return new RecommendRecipeInputData(
                pantry, preferences, 500);
    }

    // Tests whether recipes are ranked by their scores.
    @Test
    void testRecipeRanking() throws Exception {

        List<Recipe> candidates = List.of(
                createRecipe(1, 400, 0),
                createRecipe(2, 480, 1),
                createRecipe(3, 450, 0)
        );

        List<Recipe> results = createInteractor(candidates)
                .recommendRecipes(createInput());

        assertEquals(3, results.get(0).getId());
        assertEquals(2, results.get(1).getId());
        assertEquals(1, results.get(2).getId());
    }

    // Tests whether invalid recipes are excluded.
    @Test
    void testFiltering() throws Exception {

        List<Recipe> candidates = List.of(
                createRecipe(1, 500, 0),
                createRecipe(2, 500, 3),
                createRecipe(3, 900, 0),
                createRecipe(4, 200, 0)
        );

        List<Recipe> results = createInteractor(candidates)
                .recommendRecipes(createInput());

        assertEquals(1, results.size());
        assertEquals(1, results.get(0).getId());
    }

    // Tests whether recommendations are limited to five recipes.
    @Test
    void testRecommendationLimit() throws Exception {

        List<Recipe> candidates = new ArrayList<>();

        for (int i = 1; i <= 10; i++) {
            candidates.add(createRecipe(i, 500, 0));
        }

        List<Recipe> results = createInteractor(candidates)
                .recommendRecipes(createInput());

        assertEquals(5, results.size());
    }

    // Tests whether recipes without calorie data are excluded.
    @Test
    void testMissingCalories() throws Exception {

        Recipe recipe = new Recipe(
                1, "Unknown Calories", null,
                List.of(), List.of(), List.of(), false
        );

        List<Recipe> results = createInteractor(List.of(recipe))
                .recommendRecipes(createInput());

        assertTrue(results.isEmpty());
    }

    // Tests allergy and vegan restrictions.
    @Test
    void testDietaryRestrictions() throws Exception {

        List<Recipe> candidates = List.of(
                new Recipe(1, "Peanut Salad", 500.0,
                        List.of(new Ingredient("peanut")),
                        List.of(), List.of(), true),

                new Recipe(2, "Chicken Salad", 500.0,
                        List.of(new Ingredient("chicken")),
                        List.of(), List.of(), false),

                new Recipe(3, "Vegan Salad", 500.0,
                        List.of(new Ingredient("tomato")),
                        List.of(), List.of(), true)
        );

        Pantry pantry = new Pantry();
        pantry.add(new Ingredient("tomato"));

        DietaryPreferences preferences =
                new DietaryPreferences(Set.of("peanut"), true, 350, 650);

        RecommendRecipeInputData input =
                new RecommendRecipeInputData(pantry, preferences, 500);

        List<Recipe> results = createInteractor(candidates)
                .recommendRecipes(input);

        assertEquals(1, results.size());
        assertEquals(3, results.get(0).getId());
    }

    // Tests whether an empty candidate list is handled correctly.
    @Test
    void testNoMatchingRecipes() throws Exception {

        List<Recipe> results = createInteractor(List.of())
                .recommendRecipes(createInput());

        assertTrue(results.isEmpty());
    }

    // Tests whether API failures produce an error message.
    @Test
    void testApiFailure() {

        RecommendRecipeDataAccessInterface failingDataAccess =
                pantry -> {
                    throw new java.io.IOException("API failure");
                };

        RecommendRecipeOutputBoundary presenter =
                new RecommendRecipeOutputBoundary() {

                    @Override
                    public void prepareSuccessView(
                            RecommendRecipeOutputData output) {
                        fail("Expected an error message");
                    }

                    @Override
                    public void prepareFailView(String message) {
                        assertEquals(
                                "API request failed: API failure",
                                message);
                    }
                };

        RecommendRecipeInteractor interactor =
                new RecommendRecipeInteractor(
                        failingDataAccess, presenter);

        interactor.execute(createInput());
    }
}
