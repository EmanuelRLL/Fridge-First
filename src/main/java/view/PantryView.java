package view;

import interface_adapter.manage_pantry.AddIngredientController;
import interface_adapter.manage_pantry.PantryViewModel;
import interface_adapter.manage_pantry.PantryViewModelListener;
import interface_adapter.manage_pantry.RemoveIngredientController;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;

public class PantryView extends JPanel implements PantryViewModelListener {
    private final PantryViewModel pantryViewModel;

    private final JTextField ingredientField = new JTextField(15);
    private final JButton addButton = new JButton("Add");
    private final JButton removeButton = new JButton("Remove");
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> ingredientList = new JList<>(listModel);
    private final JLabel messageLabel = new JLabel(" ");

    private AddIngredientController addIngredientController;
    private RemoveIngredientController removeIngredientController;

    public PantryView(PantryViewModel pantryViewModel) {
        this.pantryViewModel = pantryViewModel;
        this.pantryViewModel.addListener(this);

        addButton.addActionListener(
                event -> addIngredientController.execute(ingredientField.getText()));
        removeButton.addActionListener(event -> {
            String name = ingredientList.getSelectedValue();
            if (name == null) {
                name = ingredientField.getText();
            }
            removeIngredientController.execute(name);
        });

        ingredientField.addActionListener(event -> addButton.doClick());
        JPanel inputPanel = new JPanel();
        inputPanel.add(new JLabel("Ingredient:"));
        inputPanel.add(ingredientField);
        inputPanel.add(addButton);
        inputPanel.add(removeButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(inputPanel, BorderLayout.NORTH);
        bottomPanel.add(messageLabel, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(new JLabel("My Pantry", SwingConstants.CENTER), BorderLayout.NORTH);
        add(new JScrollPane(ingredientList), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void setAddIngredientController(AddIngredientController controller) {
        this.addIngredientController = controller;
    }

    public void setRemoveIngredientController(RemoveIngredientController controller) {
        this.removeIngredientController = controller;
    }

    @Override
    public void stateChanged() {
        listModel.clear();
        for (String i : this.pantryViewModel.getIngredients()) {
            listModel.addElement(i);
        }
        String error = pantryViewModel.getError();
        if (!error.isEmpty()) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText(error);
        } else {
            messageLabel.setForeground(new Color(0, 128, 0));
            messageLabel.setText(pantryViewModel.getMessage());
            ingredientField.setText("");
        }
    }
}
