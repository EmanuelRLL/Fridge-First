package interface_adapter.manage_favourites;

import entity.Recipe;

import java.util.ArrayList;
import java.util.List;

public class FavouritesState {
    private List<Recipe> favourites = new ArrayList<>();
    private String message = "";
    private String error = "";

    public List<Recipe> getFavourites() {
        return favourites;
    }

    public void setFavourites(List<Recipe> favourites) {
        this.favourites = favourites;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

}
