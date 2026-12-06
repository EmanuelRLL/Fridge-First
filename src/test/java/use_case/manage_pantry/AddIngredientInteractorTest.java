package use_case.manage_pantry;

import entity.Ingredient;
import entity.Pantry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AddIngredientInteractorTest {

    /**
     * Fake DAO: keeps the pantry in memory instead of in pantry.json.
     * saveCount lets a test check whether the interactor saved or not.
     */
    private static class InMemoryPantryDAO implements ManagePantryDataAccessInterface {
        Pantry pantry = new Pantry();
        int saveCount = 0;

        @Override
        public Pantry getPantry() {
            return pantry;
        }

        @Override
        public void savePantry(Pantry pantry) {
            this.pantry = pantry;
            saveCount++;
        }
    }

    /**
     * Fake presenter: does not update any screen, it just remembers what the
     * interactor told it, so the test can look at it afterwards.
     * If the interactor never calls a method, that field stays null.
     */
    private static class RecordingPresenter implements AddIngredientOutputBoundary {
        private AddIngredientOutputData successData;
        private String errorMessage;

        AddIngredientOutputData getSuccessData() {
            return successData;
        }

        String getErrorMessage() {
            return errorMessage;
        }

        @Override
        public void prepareSuccessView(AddIngredientOutputData outputData) {
            this.successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }

    /**
     * Adding a new ingredient works, and the name gets trimmed + lowercased.
     */
    @Test
    void addNewIngredientSucceeds() {
        // Arrange: empty pantry
        InMemoryPantryDAO dao = new InMemoryPantryDAO();
        RecordingPresenter presenter = new RecordingPresenter();
        AddIngredientInteractor interactor = new AddIngredientInteractor(dao, presenter);

        interactor.execute(new AddIngredientInputData("  Milk "));

        /* Assert
        We are checking:
         1 - NO ERROR WAS SHOWN;
         2 - NAME WAS SUCCESSFULLY NORMALIZED;
         3 - PANTRY HAS 1 ITEM (MILK);
         4 - PANTRY WAS SAVED ONCE.
        */
        assertNull(presenter.getErrorMessage());
        assertEquals("milk", presenter.getSuccessData().getIngredientName());
        assertEquals(1, presenter.getSuccessData().getPantryIngredients().size());
        assertEquals(1, dao.saveCount);
    }

    /**
     * A blank name is rejected and nothing is saved.
     */
    @Test
    void blankNameFails() {
        // Arrange: empty pantry
        InMemoryPantryDAO dao = new InMemoryPantryDAO();
        RecordingPresenter presenter = new RecordingPresenter();
        AddIngredientInteractor interactor = new AddIngredientInteractor(dao, presenter);
        AddIngredientInputData inputData = new AddIngredientInputData("    ");
        interactor.execute(inputData);

        /* Asserts if:
         * 1 - ERROR WAS SHOWN;
         * 2 - SUCCESS WAS NEVER CALLED;
         * 3 - NOTHING WAS SAVED IN THE DAO.
         */
        assertEquals("Ingredient name can't be empty.", presenter.getErrorMessage());
        assertNull(presenter.getSuccessData());
        assertEquals(0, dao.saveCount);
    }

    /**
     * Adding something already in the pantry is rejected, even with different spaces/case.
     */
    @Test
    void duplicateIngredientFails() {
        // Arrange: pantry with already the ingredient: MILK
        InMemoryPantryDAO dao = new InMemoryPantryDAO();
        Ingredient milkIngredient = new Ingredient("milk");
        dao.pantry.add(milkIngredient);
        RecordingPresenter presenter = new RecordingPresenter();
        AddIngredientInteractor interactor = new AddIngredientInteractor(dao, presenter);

        // Adding same ingredient, but written differently
        AddIngredientInputData inputData = new AddIngredientInputData(" MILK");
        interactor.execute(inputData);

        /* Asserts if:
         1 - ERROR WAS SHOWN;
         2 - SUCCESS VIEW WAS NEVER PREPARED (AS THIS WASN'T A SUCCESS);
         3 - NOTHING WAS SAVED IN THE DAO.
         */
        assertEquals("milk is already in your pantry.", presenter.getErrorMessage());
        assertNull(presenter.getSuccessData());
        assertEquals(0, dao.saveCount);
    }
}
