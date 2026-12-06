package view;

import entity.Recipe;
import interface_adapter.manage_favourites.FavouritesController;
import interface_adapter.manage_favourites.FavouritesState;
import interface_adapter.manage_favourites.FavouritesViewModel;

import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

public class FavouritesView extends JPanel implements PropertyChangeListener {
    private final FavouritesViewModel viewModel;
    private FavouritesController controller;

    private Recipe selectedRecipe;                          // chosen in the recommended list
    private List<Recipe> shownFavourites = new ArrayList<>();

    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> list = new JList<>(listModel);
    private final JLabel selectedLabel = new JLabel("Selected recipe: none");
    private final JButton addButton = new JButton("Add");
    private final JButton removeButton = new JButton("Remove");
    private final JButton undoButton = new JButton("Undo");
    private final JLabel messageLabel = new JLabel(" ");
    private final JLabel errorLabel = new JLabel(" ");

    public FavouritesView(FavouritesViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout());
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        undoButton.setEnabled(false);
        errorLabel.setForeground(Color.RED);

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(addButton);
        buttons.add(removeButton);
        buttons.add(undoButton);

        JPanel south = new JPanel();
        south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
        south.add(buttons);
        south.add(messageLabel);
        south.add(errorLabel);

        add(selectedLabel, BorderLayout.NORTH);
        add(new JScrollPane(list), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        addButton.addActionListener(e -> {
            if (selectedRecipe == null) {
                // Don't call the controller: a null add would be recorded as undoable.
                messageLabel.setText(" ");
                errorLabel.setText("Select a recipe first.");
                return;
            }
            controller.addFavourite(selectedRecipe);
            refreshUndo();
        });
        removeButton.addActionListener(e -> {
            controller.removeFavourite(selectedFavourite());   // null is safe
            refreshUndo();
        });
        undoButton.addActionListener(e -> {
            controller.undo();
            refreshUndo();
        });
    }

    public void setController(FavouritesController controller) {
        this.controller = controller;
    }

    // Called by the recommended-recipes view when the selection changes (null = none).
    public void showRecipe(Recipe recipe) {
        this.selectedRecipe = recipe;
        selectedLabel.setText("Selected recipe: " + (recipe == null ? "none" : recipe.getTitle()));
    }

    private Recipe selectedFavourite() {
        int i = list.getSelectedIndex();
        return i < 0 || i >= shownFavourites.size() ? null : shownFavourites.get(i);
    }

    private void refreshUndo() {
        undoButton.setEnabled(controller.canUndo());
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        FavouritesState s = viewModel.getState();
        shownFavourites = new ArrayList<>(s.getFavourites());
        listModel.clear();
        for (Recipe r : shownFavourites) {
            listModel.addElement(r.getTitle());
        }
        messageLabel.setText(s.getMessage().isEmpty() ? " " : s.getMessage());
        errorLabel.setText(s.getError().isEmpty() ? " " : s.getError());
    }

    public void setSelectedRecipe(Recipe recipe) {
        this.selectedRecipe = recipe;
    }
}
