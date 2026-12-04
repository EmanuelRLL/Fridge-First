package interface_adapter.set_preferences;

import org.junit.jupiter.api.Test;
import use_case.set_preferences.setPreferencesInputBoundary;
import use_case.set_preferences.setPreferencesInputData;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class setPreferencesControllerTest {

    @Test
    void passesRawValuesToTheInputBoundary() {

        setPreferencesInputData[] captured =
                new setPreferencesInputData[1];



        setPreferencesInputBoundary fake =
                data -> captured[0] = data;




        new setPreferencesController(fake)
                .execute(Set.of("egg"), true, "100", "500");


        assertEquals(Set.of("egg"), captured[0].getAllergies());
        assertTrue(captured[0].isVegan());
        assertEquals("100", captured[0].getMinCalories());
        assertEquals("500", captured[0].getMaxCalories());





    }
}