package entity;

import java.util.List;

public class Recipe {
    private final int id;
    private final String title;
    private final Double calories;
    private final List<Ingredient> ingredients;
    private final List<Ingredient> missingIngredients;
    private final List<String> instructions;
    private final boolean vegan;

    public Recipe(int id, String title,
                  Double calories,
                  List<Ingredient> ingredients,
                  List<Ingredient> missingIngredients,
                  List<String> instructions,
                  boolean vegan) {

        this.id = id;
        this.title = title;
        this.calories = calories;
        this.ingredients = List.copyOf(ingredients);
        this.missingIngredients = List.copyOf(missingIngredients);
        this.instructions = List.copyOf(instructions);
        this.vegan = vegan;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Double getCalories() {
        return calories;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public List<Ingredient> getMissingIngredients() {
        return missingIngredients;
    }

    public int getMissingIngredientCount() {
        return missingIngredients.size();
    }

    public List<String> getInstructions() {
        return instructions;
    }

    public boolean isVegan() {
        return vegan;
    }

    public boolean hasCalories() {
        return calories != null;
    }

    // Compares recipes based on their unique Spoonacular IDs.
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Recipe)) {
            return false;
        }

        Recipe other = (Recipe) obj;
        return this.id == other.id;
    }

    // Generates a hash code based on the recipe ID.
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
