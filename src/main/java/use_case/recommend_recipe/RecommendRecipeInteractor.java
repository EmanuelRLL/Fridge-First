package use_case.recommend_recipe;

import entity.DietaryPreferences;
import entity.Recipe;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;

public class RecommendRecipeInteractor implements RecommendRecipeInputBoundary {

    // Defines the recommendation criteria.
    private static final int MAX_MISSING_INGREDIENTS = 2;
    private static final int MAX_RECOMMENDATIONS = 5;
    private static final double CALORIE_WEIGHT = 10.0;

    private final RecommendRecipeDataAccessInterface dataAccess;
    private final RecommendRecipeOutputBoundary presenter;

    // Initializes the interactor with data access and presenter.
    public RecommendRecipeInteractor(
            RecommendRecipeDataAccessInterface dataAccess,
            RecommendRecipeOutputBoundary presenter) {

        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    // Checks whether a recipe satisfies the user's requirements.
    private boolean isValidRecipe(
            Recipe recipe, DietaryPreferences preferences) {

        if (!recipe.hasCalories()) {
            return false;
        }

        if (recipe.getMissingIngredientCount()
                > MAX_MISSING_INGREDIENTS) {
            return false;
        }

        if (!preferences.allowsCalories(recipe)) {
            return false;
        }

        if (preferences.isVegan() && !recipe.isVegan()) {
            return false;
        }

        // Excludes recipes containing known allergens.
        return recipe.getIngredients().stream()
                .noneMatch(preferences::isAllergicTo);
    }

    // Calculates a ranking score based on missing ingredients
    // and the difference from the target calories.
    private double calculateScore(
            Recipe recipe, double targetCalories) {

        double calorieDifference =
                Math.abs(recipe.getCalories() - targetCalories)
                        / targetCalories;

        return recipe.getMissingIngredientCount()
                + CALORIE_WEIGHT * calorieDifference;
    }

    // Retrieves, filters, ranks and selects the top five recipes.
    public List<Recipe> recommendRecipes(RecommendRecipeInputData input)
            throws IOException, InterruptedException {

        double targetCalories = input.getTargetCalories();

        if (!Double.isFinite(targetCalories)
                || targetCalories <= 0) {
            throw new IllegalArgumentException(
                    "Invalid target calories");
        }

        if (input.getPantry().getIngredients().isEmpty()) {
            return List.of();
        }

        List<Recipe> candidates =
                dataAccess.getRecipes(input.getPantry());

        return candidates.stream()
                .filter(recipe -> isValidRecipe(
                        recipe, input.getPreferences()))
                .sorted(Comparator
                        .comparingDouble((Recipe recipe) ->
                                calculateScore(recipe, targetCalories))
                        .thenComparingInt(
                                Recipe::getMissingIngredientCount))
                .limit(MAX_RECOMMENDATIONS)
                .toList();
    }

    // Executes recommendations and sends the results to the presenter.
    @Override
    public void execute(RecommendRecipeInputData input) {

        if (input.getPantry().getIngredients().isEmpty()) {
            presenter.prepareFailView("Please add ingredients to your pantry.");
            return;
        }

        try {
            List<Recipe> recipes = recommendRecipes(input);

            if (recipes.isEmpty()) {
                presenter.prepareFailView("No matching recipes found.");
                return;
            }

            presenter.prepareSuccessView(
                    new RecommendRecipeOutputData(recipes));

        } catch (IOException e) {
            e.printStackTrace();

            presenter.prepareFailView(
                    "API request failed: " + e.getMessage()
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            presenter.prepareFailView("Request interrupted. Please try again.");

        } catch (IllegalArgumentException e) {
            presenter.prepareFailView(e.getMessage());
        }
    }
}

