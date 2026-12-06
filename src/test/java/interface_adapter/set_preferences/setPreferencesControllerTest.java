package interface_adapter.set_preferences;

import org.junit.jupiter.api.Test;
import use_case.set_preferences.SetPreferencesInputBoundary;
import use_case.set_preferences.SetPreferencesInputData;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class setPreferencesControllerTest {

    @Test
    void passesRawValuesToTheInputBoundary() {

        SetPreferencesInputData[] captured =
                new SetPreferencesInputData[1];


        SetPreferencesInputBoundary fake =
                data -> captured[0] = data;


        new SetPreferencesController(fake)
                .execute(Set.of("egg"), true, "100", "500");


        assertEquals(Set.of("egg"), captured[0].getAllergies());
        assertTrue(captured[0].isVegan());
        assertEquals("100", captured[0].getMinCalories());
        assertEquals("500", captured[0].getMaxCalories());


    }
}
