package entity;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DietaryPreferencesTest {

    @Test
    void validRangeAccepted() {
        assertTrue(new DietaryPreferences(
                Set.of(), false, 0, 2000).isValidRange());
    }

    @Test
    void minAboveMaxRejected() {
        assertFalse(new DietaryPreferences(
                Set.of(), false, 800, 200).isValidRange());
    }

    @Test
    void negativeRejected() {
        assertFalse(new DietaryPreferences(
                Set.of(), false, -1, 200).isValidRange());
    }

    @Test
    void allergiesAreTrimmedAndLowercased() {
        var p = new DietaryPreferences(
                Set.of(" Peanut "), false, 0, 100);

        assertEquals(Set.of("peanut"), p.getAllergies());
    }

    @Test
    void peanutCatchesPeanutButter() {
        var p = new DietaryPreferences(
                Set.of("Peanut"), false, 0, 2000);

        assertTrue(p.isAllergicTo(
                new Ingredient("peanut butter")));
    }

    @Test
    void unrelatedIngredientIsNotAllergen() {
        var p = new DietaryPreferences(
                Set.of("peanut"), false, 0, 2000);

        assertFalse(p.isAllergicTo(
                new Ingredient("tomato")));
    }

    @Test
    void restrictionsAreACopy() {
        var p = new DietaryPreferences(
                Set.of("peanut"), false, 0, 100);

        p.getRestrictions().clear();

        assertEquals(Set.of("peanut"), p.getRestrictions());
    }

    @Test
    void unknownCaloriesAreAllowed() {
        var p = new DietaryPreferences(
                Set.of(), false, 100, 500);

        Recipe recipe = new Recipe(
                1,
                "x",
                null,
                List.of(),
                List.of(),
                List.of(),
                false
        );

        assertTrue(p.allowsCalories(recipe));
    }

    @Test
    void caloriesOutsideRangeRejected() {
        var p = new DietaryPreferences(
                Set.of(), false, 100, 500);

        Recipe recipe = new Recipe(
                1,
                "x",
                900.0,
                List.of(),
                List.of(),
                List.of(),
                false
        );

        assertFalse(p.allowsCalories(recipe));
    }

    @Test
    void caloriesOnBoundariesAllowed() {
        var p = new DietaryPreferences(
                Set.of(), false, 100, 500);

        Recipe recipe1 = new Recipe(
                1,
                "x",
                100.0,
                List.of(),
                List.of(),
                List.of(),
                false
        );

        Recipe recipe2 = new Recipe(
                2,
                "y",
                500.0,
                List.of(),
                List.of(),
                List.of(),
                false
        );

        assertTrue(p.allowsCalories(recipe1));
        assertTrue(p.allowsCalories(recipe2));
    }
}
