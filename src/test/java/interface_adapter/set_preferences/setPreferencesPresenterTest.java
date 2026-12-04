package interface_adapter.set_preferences;

import org.junit.jupiter.api.Test;
import use_case.set_preferences.setPreferencesOutputData;

import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class setPreferencesPresenterTest {

    @Test
    void successFillsStateAndClearsError() {
        setPreferencesViewModel vm = new setPreferencesViewModel();
        vm.getState().setError("old error");

        new setPreferencesPresenter(vm).prepareSuccessView(
                new setPreferencesOutputData(Set.of("soy"), true, 100, 900));

        setPreferencesState s = vm.getState();

        assertEquals("Preferences saved.", s.getMessage());
        assertEquals("", s.getError());
        assertEquals(Set.of("soy"), s.getAllergies());
        assertTrue(s.isVegan());
        assertEquals("100", s.getMinCalories());
        assertEquals("900", s.getMaxCalories());
    }

    @Test
    void failureSetsErrorAndClearsMessage() {
        setPreferencesViewModel vm = new setPreferencesViewModel();
        vm.getState().setMessage("old message");

        new setPreferencesPresenter(vm).prepareFailView("bad input");

        assertEquals("bad input", vm.getState().getError());
        assertEquals("", vm.getState().getMessage());
    }

    @Test
    void viewIsNotifiedOnSuccessAndFailure() {
        setPreferencesViewModel vm = new setPreferencesViewModel();

        AtomicInteger notifications = new AtomicInteger();

        vm.addPropertyChangeListener(
                evt -> notifications.incrementAndGet());

        setPreferencesPresenter presenter =
                new setPreferencesPresenter(vm);

        presenter.prepareSuccessView(
                new setPreferencesOutputData(Set.of(), false, 0, 10));

        presenter.prepareFailView("oops");

        assertEquals(2, notifications.get());
    }
}