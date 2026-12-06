package interface_adapter.set_preferences;

import org.junit.jupiter.api.Test;
import use_case.set_preferences.SetPreferencesOutputData;

import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class setPreferencesPresenterTest {

    @Test
    void successFillsStateAndClearsError() {
        SetPreferencesViewModel vm = new SetPreferencesViewModel();
        vm.getState().setError("old error");

        new SetPreferencesPresenter(vm).prepareSuccessView(
                new SetPreferencesOutputData(Set.of("soy"), true, 100, 900));

        SetPreferencesState s = vm.getState();

        assertEquals("Preferences saved.", s.getMessage());
        assertEquals("", s.getError());
        assertEquals(Set.of("soy"), s.getAllergies());
        assertTrue(s.isVegan());
        assertEquals("100", s.getMinCalories());
        assertEquals("900", s.getMaxCalories());
    }

    @Test
    void failureSetsErrorAndClearsMessage() {
        SetPreferencesViewModel vm = new SetPreferencesViewModel();
        vm.getState().setMessage("old message");

        new SetPreferencesPresenter(vm).prepareFailView("bad input");

        assertEquals("bad input", vm.getState().getError());
        assertEquals("", vm.getState().getMessage());
    }

    @Test
    void viewIsNotifiedOnSuccessAndFailure() {
        SetPreferencesViewModel vm = new SetPreferencesViewModel();

        AtomicInteger notifications = new AtomicInteger();

        vm.addPropertyChangeListener(
                evt -> notifications.incrementAndGet());

        SetPreferencesPresenter presenter =
                new SetPreferencesPresenter(vm);

        presenter.prepareSuccessView(
                new SetPreferencesOutputData(Set.of(), false, 0, 10));

        presenter.prepareFailView("oops");

        assertEquals(2, notifications.get());
    }
}
