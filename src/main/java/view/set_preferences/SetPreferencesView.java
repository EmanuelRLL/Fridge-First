package view.set_preferences;

import interface_adapter.set_preferences.SetPreferencesViewModel;
import interface_adapter.set_preferences.SetPreferencesController;
import interface_adapter.set_preferences.SetPreferencesState;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.HashSet;
import java.util.Set;

public class SetPreferencesView extends JPanel implements PropertyChangeListener {

    private final SetPreferencesViewModel viewModel;
    private SetPreferencesController controller;

    private final JCheckBox dairyBox = new JCheckBox("Dairy");
    private final JCheckBox eggBox = new JCheckBox("Egg");
    private final JCheckBox peanutBox = new JCheckBox("Peanut");
    private final JCheckBox soyBox = new JCheckBox("Soy");
    private final JCheckBox wheatBox = new JCheckBox("Wheat");
    private final JCheckBox veganBox = new JCheckBox("Vegan");


    private final JTextField otherField = new JTextField(20);
    private final JTextField minField = new JTextField(6);
    private final JTextField maxField = new JTextField(6);

    private final JButton saveButton = new JButton("Save Preferences");

    private final JLabel errorLabel = new JLabel();
    private final JLabel messageLabel = new JLabel();

    public SetPreferencesView(SetPreferencesViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        add(new JLabel("Dietary Preferences"));

        add(dairyBox);
        add(eggBox);
        add(peanutBox);
        add(soyBox);
        add(wheatBox);
        add(veganBox);

        add(new JLabel("Other ingredients to avoid:"));
        add(otherField);

        add(new JLabel("Minimum calories per recipe:"));
        add(minField);

        add(new JLabel("Maximum calories per recipe:"));
        add(maxField);

        add(saveButton);
        add(errorLabel);
        add(messageLabel);

        saveButton.addActionListener(e -> onSave());
    }

    public void setController(SetPreferencesController controller) {
        this.controller = controller;
    }

    private void onSave() {
        Set<String> allergies = new HashSet<>();

        if (dairyBox.isSelected()) {
            allergies.add("dairy");
        }

        if (eggBox.isSelected()) {
            allergies.add("egg");
        }

        if (peanutBox.isSelected()) {
            allergies.add("peanut");
        }

        if (soyBox.isSelected()) {
            allergies.add("soy");
        }

        if (wheatBox.isSelected()) {
            allergies.add("wheat");
        }

        for (String ingredient : otherField.getText().split(",")) {
            if (!ingredient.isBlank()) {
                allergies.add(ingredient.trim());
            }
        }

        boolean vegan = veganBox.isSelected();

        controller.execute(
                allergies,
                vegan,
                minField.getText(),
                maxField.getText()
        );
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        SetPreferencesState state = viewModel.getState();

        errorLabel.setText(state.getError());
        messageLabel.setText(state.getMessage());
    }
    /**
     * Displays previously saved dietary preferences.
     */
    public void showSaved(Set<String> allergies,
                          boolean vegan,
                          int minCalories,
                          int maxCalories) {

        // Restore the allergy checkboxes.
        dairyBox.setSelected(allergies.contains("dairy"));
        eggBox.setSelected(allergies.contains("egg"));
        peanutBox.setSelected(allergies.contains("peanut"));
        soyBox.setSelected(allergies.contains("soy"));
        wheatBox.setSelected(allergies.contains("wheat"));

        // Create a copy of the saved allergies.
        Set<String> otherAllergies = new HashSet<>(allergies);

        // Remove allergies already represented by checkboxes.
        otherAllergies.remove("dairy");
        otherAllergies.remove("egg");
        otherAllergies.remove("peanut");
        otherAllergies.remove("soy");
        otherAllergies.remove("wheat");

        // Display the remaining allergies in the text field.
        otherField.setText(String.join(", ", otherAllergies));

        // Restore the vegan preference.
        veganBox.setSelected(vegan);

        // Restore the calorie preferences per recipe.
        minField.setText(String.valueOf(minCalories));
        maxField.setText(String.valueOf(maxCalories));
    }
}
