package app;

import data_access.JsonPantryDataAccessObject;
import interface_adapter.manage_pantry.*;
import use_case.manage_pantry.*;
import view.PantryView;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;


public class Main {
    private static final JsonPantryDataAccessObject pantryDAO = new JsonPantryDataAccessObject("pantry.json");

    private static JPanel startPantry() {
        PantryViewModel pantryViewModel = new PantryViewModel();
        PantryView pantryView = new PantryView(pantryViewModel);

        AddIngredientPresenter addPresenter = new AddIngredientPresenter(pantryViewModel);
        AddIngredientInputBoundary addInteractor = new AddIngredientInteractor(pantryDAO, addPresenter);
        pantryView.setAddIngredientController(new AddIngredientController(addInteractor));

        RemoveIngredientPresenter removePresenter = new RemoveIngredientPresenter(pantryViewModel);
        RemoveIngredientInputBoundary removeInteractor = new RemoveIngredientInteractor(pantryDAO, removePresenter);
        pantryView.setRemoveIngredientController(new RemoveIngredientController(removeInteractor));

        List<String> savedNames = new ArrayList<>();
        for (entity.Ingredient i : pantryDAO.getPantry().getIngredients()) {
            savedNames.add(i.getName());
        }
        pantryViewModel.setIngredients(savedNames);
        pantryViewModel.notifyStateChanged();

        return pantryView;
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("foodfirst");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(startPantry());
        frame.setSize(450, 400);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}