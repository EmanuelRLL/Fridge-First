package view;

import entity.Ingredient;
import entity.Recipe;
import interface_adapter.recommend_recipe.RecommendRecipeViewModel;

import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.util.List;

public class RecommendRecipeView extends JPanel {

    // Stores the components used to display recommendations.
    private final RecommendRecipeViewModel viewModel;

    private final DefaultListModel<String> listModel =
            new DefaultListModel<>();

    private final JList<String> recipeList =
            new JList<>(listModel);

    private final JTextArea detailsArea = new JTextArea();

    private final JLabel statusLabel = new JLabel();

    private List<Recipe> recipes = List.of();

    // Initializes the recommendation panel.
    public RecommendRecipeView(
            RecommendRecipeViewModel viewModel) {

        this.viewModel = viewModel;

        setLayout(new BorderLayout(10, 10));

        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);

        recipeList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(recipeList),
                new JScrollPane(detailsArea)
        );

        splitPane.setResizeWeight(0.4);

        add(statusLabel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);

        // Updates the view when recommendation results change.
        viewModel.addPropertyChangeListener(event ->
                SwingUtilities.invokeLater(this::updateRecipes));

        // Displays details when the user selects a recipe.
        recipeList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                showRecipeDetails();
            }
        });

        updateRecipes();
    }

    // Displays the ranked recipe recommendations.
    private void updateRecipes() {

        recipes = viewModel.getState().getRecipes();

        listModel.clear();
        detailsArea.setText("");

        for (Recipe recipe : recipes) {
            listModel.addElement(
                    recipe.getTitle()
                            + " | " + recipe.getCalories() + " kcal"
                            + " | Missing: "
                            + recipe.getMissingIngredientCount()
            );
        }

        String error = viewModel.getState().getErrorMessage();

        if (!error.isEmpty()) {
            statusLabel.setText(error);
        } else {
            statusLabel.setText(
                    "Recommended recipes: " + recipes.size());
        }
    }

    // Displays ingredients and instructions for the selected recipe.
    private void showRecipeDetails() {

        Recipe recipe = getSelectedRecipe();

        if (recipe == null) {
            detailsArea.setText("");
            return;
        }

        StringBuilder text = new StringBuilder();

        text.append(recipe.getTitle()).append("\n");
        text.append("Calories: ")
                .append(recipe.getCalories()).append(" kcal\n\n");

        text.append("Ingredients:\n");

        for (Ingredient ingredient : recipe.getIngredients()) {
            text.append("- ")
                    .append(ingredient.getName()).append("\n");
        }

        text.append("\nMissing ingredients:\n");

        if (recipe.getMissingIngredients().isEmpty()) {
            text.append("None\n");
        }

        for (Ingredient ingredient : recipe.getMissingIngredients()) {
            text.append("- ")
                    .append(ingredient.getName()).append("\n");
        }

        text.append("\nCooking instructions:\n");

        int step = 1;

        for (String instruction : recipe.getInstructions()) {
            text.append(step++).append(". ")
                    .append(instruction).append("\n");
        }

        if (recipe.getInstructions().isEmpty()) {
            text.append("Instructions unavailable.");
        }

        detailsArea.setText(text.toString());
        detailsArea.setCaretPosition(0);
    }

    // Returns the selected recipe for use by other features.
    public Recipe getSelectedRecipe() {

        int index = recipeList.getSelectedIndex();

        if (index < 0 || index >= recipes.size()) {
            return null;
        }

        return recipes.get(index);
    }
}
