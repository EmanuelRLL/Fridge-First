package use_case.set_preferences;

import entity.DietaryPreferences;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SetPreferencesInteractorTest {

    // Fake DAO
    static class FakeDao implements PreferencesDataAccessInterface {

        DietaryPreferences saved;
        int saveCount = 0;

        @Override
        public DietaryPreferences getPreferences() {
            return saved;
        }

        @Override
        public void savePreferences(DietaryPreferences p) {
            saved = p;
            saveCount++;
        }
    }

    // Fake Presenter
    static class FakePresenter implements SetPreferencesOutputBoundary {

        SetPreferencesOutputData success;
        String error;

        @Override
        public void prepareSuccessView(SetPreferencesOutputData d) {
            success = d;
            error = null;
        }

        @Override
        public void prepareFailView(String e) {
            error = e;
            success = null;
        }
    }

    private FakeDao dao;
    private FakePresenter presenter;
    private SetPreferencesInteractor interactor;

    @BeforeEach
    void setUp() {
        dao = new FakeDao();
        presenter = new FakePresenter();
        interactor = new SetPreferencesInteractor(dao, presenter);
    }

    private void run(Set<String> allergies, boolean vegan,
                     String min, String max) {

        SetPreferencesInputData inputData =
                new SetPreferencesInputData(allergies, vegan, min, max);

        interactor.execute(inputData);
    }

    private void assertFailedAndNothingSaved() {
        assertNotNull(presenter.error);
        assertNull(presenter.success);
        assertNull(dao.saved);
        assertEquals(0, dao.saveCount);
    }

    // ---------- Successful execution ----------

    @Test
    void validInputIsSavedAndReported() {
        run(Set.of("Peanut"), true, "1500", "2500");

        assertNull(presenter.error);
        assertNotNull(presenter.success);
        assertNotNull(dao.saved);

        assertEquals(1, dao.saveCount);
        assertEquals(Set.of("peanut"), dao.saved.getAllergies());
        assertTrue(dao.saved.isVegan());
        assertEquals(1500, dao.saved.getMinCalories());
        assertEquals(2500, dao.saved.getMaxCalories());
    }

    @Test
    void outputDataMatchesWhatWasSaved() {
        run(Set.of(" Soy "), false, "1500", "2500");

        assertNotNull(presenter.success);

        assertEquals(dao.saved.getAllergies(),
                presenter.success.getAllergies());

        assertEquals(dao.saved.isVegan(),
                presenter.success.isVegan());

        assertEquals(dao.saved.getMinCalories(),
                presenter.success.getMinCalories());

        assertEquals(dao.saved.getMaxCalories(),
                presenter.success.getMaxCalories());
    }

    @Test
    void noAllergiesIsAllowed() {
        run(Set.of(), false, "1500", "2500");

        assertNull(presenter.error);
        assertNotNull(dao.saved);
        assertTrue(dao.saved.getAllergies().isEmpty());
    }

    @Test
    void spacesAroundNumbersAreAccepted() {
        run(Set.of(), false, " 1500 ", " 2500 ");

        assertNull(presenter.error);
        assertNotNull(dao.saved);
        assertEquals(1500, dao.saved.getMinCalories());
        assertEquals(2500, dao.saved.getMaxCalories());
    }

    @Test
    void minEqualToMaxIsAccepted() {
        run(Set.of(), false, "2200", "2200");

        assertNull(presenter.error);
        assertNotNull(dao.saved);
        assertEquals(1, dao.saveCount);
    }

    // ---------- Nonnumeric inputs ----------

    @Test
    void nonNumericMinFails() {
        run(Set.of(), false, "abc", "2500");

        assertEquals("Calories must be whole numbers.",
                presenter.error);

        assertFailedAndNothingSaved();
    }

    @Test
    void nonNumericMaxFails() {
        run(Set.of(), false, "1500", "xyz");

        assertEquals("Calories must be whole numbers.",
                presenter.error);

        assertFailedAndNothingSaved();
    }

    @Test
    void emptyCaloriesFail() {
        run(Set.of(), false, "", "");

        assertEquals("Calories must be whole numbers.",
                presenter.error);

        assertFailedAndNothingSaved();
    }

    @Test
    void decimalCaloriesFail() {
        run(Set.of(), false, "1500.5", "2500");

        assertEquals("Calories must be whole numbers.",
                presenter.error);

        assertFailedAndNothingSaved();
    }

    // ---------- Invalid ranges ----------

    @Test
    void minGreaterThanMaxFails() {
        run(Set.of(), false, "2500", "1500");

        assertFailedAndNothingSaved();
    }

    @Test
    void negativeMinFails() {
        run(Set.of(), false, "-5", "2500");

        assertFailedAndNothingSaved();
    }

    @Test
    void negativeMaxFails() {
        run(Set.of(), false, "1500", "-1");

        assertFailedAndNothingSaved();
    }

    // ---------- Previous data preservation ----------

    @Test
    void failedAttemptDoesNotOverwriteEarlierSave() {
        run(Set.of("egg"), false, "1500", "2500");

        assertNotNull(dao.saved);
        DietaryPreferences firstSave = dao.saved;

        run(Set.of("soy"), true, "2500", "1500");

        assertSame(firstSave, dao.saved);
        assertEquals(1, dao.saveCount);
        assertNotNull(presenter.error);
        assertNull(presenter.success);
    }
}
