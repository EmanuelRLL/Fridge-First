package app;

import data_access.FilePreferencesDataAccessObject;
import data_access.JsonFavouritesDataAccessObject;
import data_access.JsonPantryDataAccessObject;
import data_access.SpoonacularRecipeDataAccessObject;
import entity.DietaryPreferences;
import entity.Ingredient;
import entity.Recipe;
import interface_adapter.manage_favourites.FavouritesController;
import interface_adapter.manage_favourites.FavouritesPresenter;
import interface_adapter.manage_favourites.FavouritesViewModel;
import interface_adapter.manage_pantry.AddIngredientController;
import interface_adapter.manage_pantry.AddIngredientPresenter;
import interface_adapter.manage_pantry.PantryViewModel;
import interface_adapter.manage_pantry.RemoveIngredientController;
import interface_adapter.manage_pantry.RemoveIngredientPresenter;
import interface_adapter.recommend_recipe.RecommendRecipeController;
import interface_adapter.recommend_recipe.RecommendRecipePresenter;
import interface_adapter.recommend_recipe.RecommendRecipeViewModel;
import interface_adapter.set_preferences.SetPreferencesViewModel;
import interface_adapter.set_preferences.SetPreferencesController;
import interface_adapter.set_preferences.SetPreferencesPresenter;
import use_case.manage_favourites.AddFavouriteInteractor;
import use_case.manage_favourites.FavouritesInputBoundary;
import use_case.manage_favourites.FavouritesInteractor;
import use_case.manage_favourites.RemoveFavouriteInteractor;
import use_case.manage_pantry.AddIngredientInputBoundary;
import use_case.manage_pantry.AddIngredientInteractor;
import use_case.manage_pantry.RemoveIngredientInputBoundary;
import use_case.manage_pantry.RemoveIngredientInteractor;
import use_case.recommend_recipe.RecommendRecipeInputBoundary;
import use_case.recommend_recipe.RecommendRecipeInteractor;
import use_case.set_preferences.SetPreferencesInputBoundary;
import use_case.set_preferences.SetPreferencesInteractor;
import view.FavouritesView;
import view.PantryView;
import view.RecommendRecipeView;
import view.set_preferences.SetPreferencesView;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;


public class Main {
    private static RecommendRecipeView recommendRecipeView;
    private static FavouritesView favouritesView;

    private static final JsonPantryDataAccessObject pantryDAO =
            new JsonPantryDataAccessObject("pantry.json");

    private static final FilePreferencesDataAccessObject preferencesDAO =
            new FilePreferencesDataAccessObject("preferences.properties");
    private static final JsonFavouritesDataAccessObject favouritesDAO =
            new JsonFavouritesDataAccessObject("favourites.json");
    private static final SpoonacularRecipeDataAccessObject recipeDAO =
            new SpoonacularRecipeDataAccessObject();


    // Initializes the pantry use cases and view.
    private static JPanel startPantry() {

        PantryViewModel pantryViewModel = new PantryViewModel();
        PantryView pantryView = new PantryView(pantryViewModel);

        // Connect the add ingredient use case.
        AddIngredientPresenter addPresenter =
                new AddIngredientPresenter(pantryViewModel);

        AddIngredientInputBoundary addInteractor =
                new AddIngredientInteractor(pantryDAO, addPresenter);

        pantryView.setAddIngredientController(
                new AddIngredientController(addInteractor));

        // Connect the remove ingredient use case.
        RemoveIngredientPresenter removePresenter =
                new RemoveIngredientPresenter(pantryViewModel);

        RemoveIngredientInputBoundary removeInteractor =
                new RemoveIngredientInteractor(pantryDAO, removePresenter);

        pantryView.setRemoveIngredientController(
                new RemoveIngredientController(removeInteractor));

        // Load previously saved ingredients.
        List<String> savedNames = new ArrayList<>();

        for (Ingredient ingredient : pantryDAO.getPantry().getIngredients()) {
            savedNames.add(ingredient.getName());
        }

        pantryViewModel.setIngredients(savedNames);
        pantryViewModel.notifyStateChanged();

        return pantryView;
    }

    // Initializes the dietary preferences use case and view.
    private static JPanel startPreferences() {

        SetPreferencesViewModel viewModel =
                new SetPreferencesViewModel();

        SetPreferencesView view =
                new SetPreferencesView(viewModel);

        // Connect the presenter, interactor and controller.
        SetPreferencesPresenter presenter =
                new SetPreferencesPresenter(viewModel);

        SetPreferencesInputBoundary interactor =
                new SetPreferencesInteractor(preferencesDAO, presenter);

        view.setController(new SetPreferencesController(interactor));

        // Load previously saved preferences.
        DietaryPreferences saved = preferencesDAO.getPreferences();

        if (saved != null) {
            view.showSaved(
                    saved.getAllergies(),
                    saved.isVegan(),
                    saved.getMinCalories(),
                    saved.getMaxCalories()
            );
        }


        return view;
    }

    private static JPanel startFavourites() {

        // Create the view model and view.
        FavouritesViewModel viewModel = new FavouritesViewModel();
        favouritesView = new FavouritesView(viewModel);

        FavouritesView view = favouritesView;

        // Create the presenter.
        FavouritesPresenter presenter =
                new FavouritesPresenter(viewModel);

        // Connect the existing DAO to the interactor.
        AddFavouriteInteractor addInteractor =
                new AddFavouriteInteractor(favouritesDAO, presenter);

        RemoveFavouriteInteractor removeInteractor =
                new RemoveFavouriteInteractor(favouritesDAO, presenter);

        FavouritesInputBoundary interactor =
                new FavouritesInteractor(
                        addInteractor,
                        removeInteractor,
                        favouritesDAO
                );

        // Create and connect the controller.
        FavouritesController controller =
                new FavouritesController(interactor);

        view.setController(controller);
        viewModel.getState().setFavourites(favouritesDAO.getAll());
        viewModel.firePropertyChanged();

        return view;
    }

    private static JPanel startRecommendRecipe() {

        // Create the view model and view.
        RecommendRecipeViewModel viewModel =
                new RecommendRecipeViewModel();

        recommendRecipeView = new RecommendRecipeView(viewModel);

        RecommendRecipeView view = recommendRecipeView;

        // Create the presenter.
        RecommendRecipePresenter presenter =
                new RecommendRecipePresenter(viewModel);

        // Create the interactor.
        RecommendRecipeInputBoundary interactor =
                new RecommendRecipeInteractor(recipeDAO, presenter);

        // Create the controller.
        RecommendRecipeController controller =
                new RecommendRecipeController(interactor);

        // Create input components.
        JTextField targetCaloriesField = new JTextField(6);
        JButton recommendButton = new JButton("Recommend Recipes");

        // Create a panel containing the input components.
        JPanel inputPanel = new JPanel();

        inputPanel.add(new JLabel("Target calories per serving:"));
        inputPanel.add(targetCaloriesField);
        inputPanel.add(recommendButton);

        // Execute the use case when the button is clicked.
        recommendButton.addActionListener(e -> {
            try {
                DietaryPreferences preferences =
                        preferencesDAO.getPreferences();

                // Check whether preferences have been saved.
                if (preferences == null) {
                    JOptionPane.showMessageDialog(
                            view, "Please save your dietary preferences first.");
                    return;
                }

                double targetCalories =
                        Double.parseDouble(targetCaloriesField.getText());

                controller.execute(
                        pantryDAO.getPantry(),
                        preferences,
                        targetCalories
                );

            } catch (NumberFormatException exception) {
                JOptionPane.showMessageDialog(
                        view, "Please enter a valid number.");

            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                JOptionPane.showMessageDialog(
                        view, "Request interrupted.");

            } catch (java.io.IOException exception) {
                JOptionPane.showMessageDialog(
                        view, "Could not retrieve recipes.");
            }
        });

        // Combine the controls with the recommendation view.
        JPanel panel = new JPanel(new BorderLayout());

        panel.add(inputPanel, BorderLayout.NORTH);
        panel.add(view, BorderLayout.CENTER);

        return panel;
    }

    public static void main(String[] args) {

        // Create the GUI on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("foodfirst");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // Create tabs for the pantry and preferences views.
            JTabbedPane tabs = new JTabbedPane();

            tabs.addTab("Pantry", startPantry());
            tabs.addTab("Preferences", startPreferences());
            tabs.addTab("Favourites", startFavourites());
            tabs.addTab("Recommend Recipe", startRecommendRecipe());
            // Transfer the selected recipe when opening the Favourites tab.
            tabs.addChangeListener(e -> {

                if (tabs.getSelectedComponent() == favouritesView) {

                    Recipe selectedRecipe =
                            recommendRecipeView.getSelectedRecipe();

                    favouritesView.showRecipe(selectedRecipe);
                }
            });

            frame.setContentPane(tabs);
            frame.setSize(600, 500);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
