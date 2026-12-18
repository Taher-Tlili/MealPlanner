package fr.urn.mastersime.mealplanner.model;

import java.util.ArrayList;
import java.util.List;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "recipe")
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

    // Renvoie un message d'erreur si la recette est invalide sinon null
    public String validate() {
        if (title == null || title.isBlank()) {
            return "Le titre est obligatoire";
        }
        if (duration <= 0) {
            return "La durée doit être un nombre de minutes positif";
        }
        if (servings <= 0) {
            return "Le nombre de personnes doit être positif";
        }
        if (rating < 1 || rating > 5) {
            return "La note doit être comprise entre 1 et 5";
        }
        for (Ingredient ingredient : ingredients) {
            if (ingredient == null) {
                return "Un ingrédient est invalide";
            }
            String error = ingredient.validate();
            if (error != null) {
                return error;
            }
        }
        return null;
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

    @XmlElementWrapper(name = "tags")
    @XmlElement(name = "tag")
    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags != null ? tags : new ArrayList<>();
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

    @XmlElementWrapper(name = "ingredients")
    @XmlElement(name = "ingredient")
    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<Ingredient> ingredients) {
        this.ingredients = ingredients != null ? ingredients : new ArrayList<>();
    }

    @XmlElementWrapper(name = "steps")
    @XmlElement(name = "step")
    public List<String> getSteps() {
        return steps;
    }

    public void setSteps(List<String> steps) {
        this.steps = steps != null ? steps : new ArrayList<>();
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

    // une modification partielle : seuls les champs présents sont modifiés
    public void apply(RecipePatch patch) {
        if (patch.getRating() != null) {
            rating = patch.getRating();
        }
        if (patch.getFavorite() != null) {
            favorite = patch.getFavorite();
        }
    }
}
