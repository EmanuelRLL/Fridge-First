package use_case.set_preferences;

public interface setPreferencesOutputBoundary {

    void prepareSuccessView(setPreferencesOutputData outputData);
    void prepareFailView(String error);

}
