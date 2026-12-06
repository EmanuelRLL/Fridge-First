package use_case.manage_pantry;

import entity.Ingredient;
import entity.Pantry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RemoveIngredientInteractorTest {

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
    private static class RecordingPresenter implements RemoveIngredientOutputBoundary {
        private RemoveIngredientOutputData successData;
        private String errorMessage;

        RemoveIngredientOutputData getSuccessData() {
            return successData;
        }

        String getErrorMessage() {
            return errorMessage;
        }

        @Override
        public void prepareSuccessView(RemoveIngredientOutputData outputData) {
            this.successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }

    /**
     * Removing an ingredient that is in the pantry works, even if written with a capital letter.
     */
    @Test
    void removeExistingIngredientSucceeds() {
        // Arrange: pantry with the ingredients: milk and rice
        InMemoryPantryDAO dao = new InMemoryPantryDAO();
        Ingredient milkIngredient = new Ingredient("milk");
        Ingredient riceIngredient = new Ingredient("rice");
        dao.pantry.add(milkIngredient);
        dao.pantry.add(riceIngredient);
        RecordingPresenter presenter = new RecordingPresenter();
        RemoveIngredientInteractor interactor = new RemoveIngredientInteractor(dao, presenter);

        // Removing milk, but written with a capital letter
        RemoveIngredientInputData inputData = new RemoveIngredientInputData("Milk");
        interactor.execute(inputData);

        /* Asserts if:
         1 - NO ERROR WAS SHOWN;
         2 - NAME WAS SUCCESSFULLY NORMALIZED;
         3 - PANTRY HAS 1 ITEM LEFT;
         4 - THE ITEM LEFT IS RICE;
         5 - PANTRY WAS SAVED ONCE.
         */
        assertNull(presenter.getErrorMessage());
        assertEquals("milk", presenter.getSuccessData().getIngredientName());
        assertEquals(1, presenter.getSuccessData().getPantryIngredients().size());
        assertEquals("rice", presenter.getSuccessData().getPantryIngredients().getFirst());
        assertEquals(1, dao.saveCount);
    }

    /**
     * Removing the last ingredient leaves the pantry empty.
     */
    @Test
    void removeLastIngredientLeavesPantryEmpty() {
        // Arrange: pantry with only the ingredient: milk
        InMemoryPantryDAO dao = new InMemoryPantryDAO();
        Ingredient milkIngredient = new Ingredient("milk");
        dao.pantry.add(milkIngredient);
        RecordingPresenter presenter = new RecordingPresenter();
        RemoveIngredientInteractor interactor = new RemoveIngredientInteractor(dao, presenter);

        // Removing the only ingredient in the pantry
        RemoveIngredientInputData inputData = new RemoveIngredientInputData("milk");
        interactor.execute(inputData);

        /* Asserts if:
         1 - NO ERROR WAS SHOWN;
         2 - PANTRY IS NOW EMPTY;
         3 - PANTRY WAS SAVED ONCE.
         */
        assertNull(presenter.getErrorMessage());
        assertTrue(presenter.getSuccessData().getPantryIngredients().isEmpty());
        assertEquals(1, dao.saveCount);
    }

    /**
     * Removing something that is not in the pantry is rejected and nothing is saved.
     */
    @Test
    void removeMissingIngredientFails() {
        // Arrange: pantry with only the ingredient: MILK
        InMemoryPantryDAO dao = new InMemoryPantryDAO();
        Ingredient milkIngredient = new Ingredient("milk");
        dao.pantry.add(milkIngredient);
        RecordingPresenter presenter = new RecordingPresenter();
        RemoveIngredientInteractor interactor = new RemoveIngredientInteractor(dao, presenter);

        // Removing an ingredient that is NOT in the pantry
        RemoveIngredientInputData inputData = new RemoveIngredientInputData("eggs");
        interactor.execute(inputData);

        /* Asserts if:
         1 - ERROR WAS SHOWN;
         2 - SUCCESS VIEW WAS NEVER PREPARED (AS THIS WASN'T A SUCCESS);
         3 - NOTHING WAS SAVED IN THE DAO.
         */
        assertEquals("eggs is not in your pantry.", presenter.getErrorMessage());
        assertNull(presenter.getSuccessData());
        assertEquals(0, dao.saveCount);
    }

    /**
     * A blank name is rejected and nothing is saved.
     */
    @Test
    void blankNameFails() {
        // Arrange: empty pantry
        InMemoryPantryDAO dao = new InMemoryPantryDAO();
        RecordingPresenter presenter = new RecordingPresenter();
        RemoveIngredientInteractor interactor = new RemoveIngredientInteractor(dao, presenter);
        RemoveIngredientInputData inputData = new RemoveIngredientInputData("");
        interactor.execute(inputData);

        /* Asserts if:
         1 - ERROR WAS SHOWN;
         2 - SUCCESS WAS NEVER CALLED;
         3 - NOTHING WAS SAVED IN THE DAO.
         */
        assertEquals("Ingredient name can't be empty.", presenter.getErrorMessage());
        assertNull(presenter.getSuccessData());
        assertEquals(0, dao.saveCount);
    }
}
