package fr.urn.mastersime.mealplanner.model;

public class RecipePatch {

    private Integer rating;
    private Boolean favorite;

    public RecipePatch() {
    }

    // Renvoie un message d'erreur si le corps est invalide sinon null
    public String validate() {
        if (rating == null && favorite == null) {
            return "Le corps doit contenir rating et/ou favorite";
        }
        if (rating != null && (rating < 1 || rating > 5)) {
            return "La note doit être comprise entre 1 et 5";
        }
        return null;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public Boolean getFavorite() {
        return favorite;
    }

    public void setFavorite(Boolean favorite) {
        this.favorite = favorite;
    }
}