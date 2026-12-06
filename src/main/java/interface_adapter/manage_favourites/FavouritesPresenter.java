package interface_adapter.manage_favourites;

import use_case.manage_favourites.FavouritesOutputBoundary;
import use_case.manage_favourites.FavouritesOutputData;

public class FavouritesPresenter implements FavouritesOutputBoundary {
    private final FavouritesViewModel viewModel;

    public FavouritesPresenter(FavouritesViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(FavouritesOutputData d) {
        FavouritesState s = viewModel.getState();
        s.setFavourites(d.getFavourites());
        s.setError("");
        String title = d.getChanged().getTitle();
        s.setMessage(FavouritesOutputData.ACTION_ADDED.equals(d.getAction())
                ? "Added \"" + title + "\" to favourites."
                : "Removed \"" + title + "\" from favourites.");
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String error) {
        FavouritesState s = viewModel.getState();
        s.setMessage("");
        s.setError(error);
        viewModel.firePropertyChanged();
    }
}
