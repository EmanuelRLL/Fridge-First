package use_case.manage_favourites;

import entity.Recipe;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FavouritesInteractorTest {

    /**
     * Fake DAO: keeps the favourites in a list in memory instead of in favourites.json.
     * The fields saveCount and removeCount helps us check whether the interactor changed anything.
     */
    private static class InMemoryFavouritesDAO implements FavouritesDataAccessInterface {
        List<Recipe> favourites = new ArrayList<>();
        int saveCount = 0;
        int removeCount = 0;

        @Override
        public void save(Recipe recipe) {
            favourites.add(recipe);
            saveCount++;
        }

        @Override
        public List<Recipe> getAll() {
            return new ArrayList<>(favourites);
        }

        @Override
        public boolean contains(Recipe recipe) {
            return favourites.contains(recipe); /* The 2 recipes with the same id count as the same recipe according
                                                to the implementation of Recipe.*/
        }

        @Override
        public void remove(Recipe recipe) {
            favourites.remove(recipe);
            removeCount++;
        }
    }

    /**
     * Fake presenter which does not update any screen,
     * it just remembers what the interactor told it, so the test can look at it in the end.
     */
    private static class RecordingPresenter implements FavouritesOutputBoundary {
        private FavouritesOutputData successData;
        private String errorMessage;

        FavouritesOutputData getSuccessData() {
            return successData;
        }

        String getErrorMessage() {
            return errorMessage;
        }

        @Override
        public void prepareSuccessView(FavouritesOutputData outputData) {
            this.successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }

    /**
     * Makes a simple recipe for the tests.
     */
    private static Recipe makeRecipe(int id, String title) {
        return new Recipe(id, title, 207.0, List.of(), List.of(), List.of(), false);
    }

    /**
     * Builds the real FavouritesInteractor.
     */
    private static FavouritesInteractor makeInteractor(InMemoryFavouritesDAO dao,
                                                       RecordingPresenter presenter) {
        AddFavouriteInteractor add = new AddFavouriteInteractor(dao, presenter);
        RemoveFavouriteInteractor remove = new RemoveFavouriteInteractor(dao, presenter);
        return new FavouritesInteractor(add, remove, dao);
    }

    /**
     * Adding a new recipe saves it and the presenter gets the updated list.
     */
    @Test
    void addNewRecipeSucceeds() {
        InMemoryFavouritesDAO dao = new InMemoryFavouritesDAO();
        RecordingPresenter presenter = new RecordingPresenter();
        FavouritesInteractor interactor = makeInteractor(dao, presenter);
        Recipe pasta = makeRecipe(1, "Pasta");

        interactor.add(pasta);

        /* Asserts if:
         1 - NO ERROR WAS SHOWN;
         2 - THE ACTION IS "ADDED" AND THE CHANGED RECIPE IS PASTA;
         3 - THE PRESENTER GOT THE UPDATED LIST (WHICH IS JUST 1 RECIPE);
         4 - THE RECIPE WAS SAVED ONCE AND IS NOW A FAVOURITE.
         */
        assertNull(presenter.getErrorMessage());
        assertEquals(FavouritesOutputData.ACTION_ADDED, presenter.getSuccessData().getAction());
        assertEquals(pasta, presenter.getSuccessData().getChanged());
        assertEquals(List.of(pasta), presenter.getSuccessData().getFavourites());
        assertEquals(1, dao.saveCount);
        assertTrue(interactor.isFavourite(pasta));
    }

    /**
     * Removing a saved recipe deletes it and the presenter gets the updated list.
     */
    @Test
    void removeSavedRecipeSucceeds() {
        // Arrange: two favourites already saved (Pasta and Soup)
        InMemoryFavouritesDAO dao = new InMemoryFavouritesDAO();
        Recipe pasta = makeRecipe(1, "Pasta");
        Recipe soup = makeRecipe(2, "Soup");
        dao.favourites.add(pasta);
        dao.favourites.add(soup);
        RecordingPresenter presenter = new RecordingPresenter();
        FavouritesInteractor interactor = makeInteractor(dao, presenter);

        interactor.remove(pasta);

        /* Asserts if:
         1 - NO ERROR WAS SHOWN;
         2 - THE ACTION IS "REMOVED";
         3 - THE PRESENTER GOT THE UPDATED LIST (ONLY SOUP LEFT);
         4 - THE DAO REMOVED ONCE AND PASTA IS NO LONGER A FAVOURITE.
         */
        assertNull(presenter.getErrorMessage());
        assertEquals(FavouritesOutputData.ACTION_REMOVED, presenter.getSuccessData().getAction());
        assertEquals(List.of(soup), presenter.getSuccessData().getFavourites());
        assertEquals(1, dao.removeCount);
        assertFalse(interactor.isFavourite(pasta));
    }

    /**
     * Adding a recipe that is already a favourite is rejected and it is not added twice.
     */
    @Test
    void addDuplicateRecipeFails() {
        // Adding Pasta (id 1) to the favorites already.
        InMemoryFavouritesDAO dao = new InMemoryFavouritesDAO();
        dao.favourites.add(makeRecipe(1, "Pasta"));
        RecordingPresenter presenter = new RecordingPresenter();
        FavouritesInteractor interactor = makeInteractor(dao, presenter);

        interactor.add(makeRecipe(1, "Pasta")); // The same recipe getting added twice.

        /* Asserts if:
         1 - ERROR WAS SHOWN;
         2 - SUCCESS VIEW WAS NEVER PREPARED;
         3 - NOTHING WAS SAVED, AND THE LIST STILL HAS ONLY 1 RECIPE.
         */
        assertEquals("\"Pasta\" is already in your favourites.", presenter.getErrorMessage());
        assertNull(presenter.getSuccessData());
        assertEquals(0, dao.saveCount);
        assertEquals(1, dao.getAll().size());
    }

    /**
     * Removing when there are no favourites at all gives the "no favourites" message.
     */
    @Test
    void removeWithEmptyFavouritesFails() {
        // Arrange: no favourites at all
        InMemoryFavouritesDAO dao = new InMemoryFavouritesDAO();
        RecordingPresenter presenter = new RecordingPresenter();
        FavouritesInteractor interactor = makeInteractor(dao, presenter);

        interactor.remove(makeRecipe(1, "Pasta"));

        /* Asserts if:
         1 - THE "NO FAVOURITES" ERROR WAS SHOWN;
         2 - SUCCESS VIEW WAS NEVER PREPARED;
         3 - THE DAO NEVER TRIED TO REMOVE ANYTHING.
         */
        assertEquals("You have no favourites to remove.", presenter.getErrorMessage());
        assertNull(presenter.getSuccessData());
        assertEquals(0, dao.removeCount);
    }
}
