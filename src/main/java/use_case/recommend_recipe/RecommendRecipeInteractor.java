package use_case.recommend_recipe;

import entity.Recipe;
import entity.DietaryPreferences;

import java.io.IOException;
import java.util.List;
import java.util.Comparator;

public class RecommendRecipeInteractor {

  // Defines the recommendation criteria.
  private static final int MAX_MISSING_INGREDIENTS = 2;
  private static final int MAX_RECOMMENDATIONS = 5;
  private static final double CALORIE_WEIGHT = 10.0;

  private final RecommendRecipeDataAccessInterface dataAccess;

  // Initializes the interactor with a data access object.
  public RecommendRecipeInteractor(
      RecommendRecipeDataAccessInterface dataAccess) {
    this.dataAccess = dataAccess;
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
  public List<Recipe> execute(RecommendRecipeInputData input)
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
}

