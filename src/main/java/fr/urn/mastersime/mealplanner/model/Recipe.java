package fr.urn.mastersime.mealplanner.model;

import java.util.ArrayList;
import java.util.List;

public class Recipe {

    private int id;
    private String title;
    private String description;
    // Durée de préparation en minutes
    private int duration;
    private int servings;
    private List<String> tags = new ArrayList<>();
    // Note de 1 à 5
    private int rating;
    private boolean favorite;
    private List<Ingredient> ingredients = new ArrayList<>();
    private List<String> steps = new ArrayList<>();

    public Recipe() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public int getServings() {
        return servings;
    }

    public void setServings(int servings) {
        this.servings = servings;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<Ingredient> ingredients) {
        this.ingredients = ingredients;
    }

    public List<String> getSteps() {
        return steps;
    }

    public void setSteps(List<String> steps) {
        this.steps = steps;
    }

    // Renvoie une copie de la recette avec les quantités recalculées pour un autre
    // nombre de personnes
    public Recipe scaledTo(int newServings) {
        double factor = (double) newServings / servings;

        Recipe copy = new Recipe();
        copy.id = id;
        copy.title = title;
        copy.description = description;
        copy.duration = duration;
        copy.servings = newServings;
        copy.tags = new ArrayList<>(tags);
        copy.rating = rating;
        copy.favorite = favorite;
        copy.steps = new ArrayList<>(steps);

        for (Ingredient ingredient : ingredients) {
            Ingredient scaled = new Ingredient();
            scaled.setName(ingredient.getName());
            scaled.setUnit(ingredient.getUnit());
            scaled.setCategory(ingredient.getCategory());
            // Arrondi à 2 décimales
            scaled.setQuantity(Math.round(ingredient.getQuantity() * factor * 100.0) / 100.0);
            copy.ingredients.add(scaled);
        }

        return copy;
    }
}
