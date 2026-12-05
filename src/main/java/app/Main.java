package app;
import data_access.JsonFavouritesDataAccessObject;

import data_access.JsonPantryDataAccessObject;
import data_access.FilePreferencesDataAccessObject;

import entity.DietaryPreferences;
import entity.Ingredient;

import interface_adapter.manage_favourites.FavouritesController;
import interface_adapter.manage_favourites.FavouritesPresenter;
import interface_adapter.manage_favourites.FavouritesViewModel;
import interface_adapter.manage_pantry.*;
import interface_adapter.set_preferences.*;

import use_case.manage_favourites.AddFavouriteInteractor;
import use_case.manage_favourites.FavouritesInputBoundary;
import use_case.manage_favourites.FavouritesInteractor;
import use_case.manage_favourites.RemoveFavouriteInteractor;
import use_case.manage_pantry.*;
import use_case.set_preferences.*;

import view.FavouritesView;
import view.PantryView;
import view.set_preferences.setPreferencesView;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class Main {

    private static final JsonPantryDataAccessObject pantryDAO =
            new JsonPantryDataAccessObject("pantry.json");

    private static final FilePreferencesDataAccessObject preferencesDAO =
            new FilePreferencesDataAccessObject("preferences.properties");
    private static final JsonFavouritesDataAccessObject favouritesDAO =
            new JsonFavouritesDataAccessObject("favourites.json");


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

        setPreferencesViewModel viewModel =
                new setPreferencesViewModel();

        setPreferencesView view =
                new setPreferencesView(viewModel);

        // Connect the presenter, interactor and controller.
        setPreferencesPresenter presenter =
                new setPreferencesPresenter(viewModel);

        setPreferencesInputBoundary interactor =
                new setPreferencesInteractor(preferencesDAO, presenter);

        view.setController(new setPreferencesController(interactor));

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
        FavouritesView view = new FavouritesView(viewModel);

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

        return view;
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

            frame.setContentPane(tabs);
            frame.setSize(600, 500);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}