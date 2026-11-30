package use_case.manage_pantry;

import entity.Pantry;

public interface ManagePantryDataAccessInterface {
    Pantry getPantry();

    void savePantry(Pantry pantry);
}
