package fr.urn.mastersime.mealplanner.model;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

@ApplicationScoped
public class RecipeRepository {

    private final List<Recipe> recipes = new ArrayList<>();
    private int nextId = 1;

    // Chargement initial des recettes
    @PostConstruct
    public void init() {
        try (InputStream in = getClass().getResourceAsStream("/recipes.json");
                Jsonb jsonb = JsonbBuilder.create()) {

            Recipe[] loaded = jsonb.fromJson(in, Recipe[].class);

            for (Recipe recipe : loaded) {
                recipes.add(recipe);
                if (recipe.getId() >= nextId) {
                    nextId = recipe.getId() + 1;
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de lire recipes.json", e);
        }
    }

    // Liste des recettes, filtrée par mot-clé
    public synchronized List<Recipe> findAll(String keyword, String tag, Integer maxTime) {
        List<Recipe> result = new ArrayList<>();

        for (Recipe recipe : recipes) {
            if (matches(recipe, keyword, tag, maxTime)) {
                result.add(recipe);
            }
        }

        return result;
    }

    private boolean matches(Recipe recipe, String keyword, String tag, Integer maxTime) {
        if (keyword != null && !keyword.isBlank()) {
            String title = recipe.getTitle().toLowerCase(Locale.ROOT);
            if (!title.contains(keyword.trim().toLowerCase(Locale.ROOT))) {
                return false;
            }
        }

        if (tag != null && !tag.isBlank()) {
            boolean found = false;
            for (String t : recipe.getTags()) {
                if (t.equalsIgnoreCase(tag.trim())) {
                    found = true;
                }
            }
            if (!found) {
                return false;
            }
        }

        if (maxTime != null && recipe.getDuration() > maxTime) {
            return false;
        }

        return true;
    }

    // Renvoie la recette, ou null si elle n'existe pas
    public synchronized Recipe findById(int id) {
        for (Recipe recipe : recipes) {
            if (recipe.getId() == id) {
                return recipe;
            }
        }
        return null;
    }

    // Ajoute une recette et lui attribue un identifiant
    public synchronized Recipe add(Recipe recipe) {
        recipe.setId(nextId++);
        recipes.add(recipe);
        return recipe;
    }

    // Remplace la recette de même identifiant et Renvoie false si elle n'existe pas
    public synchronized boolean update(Recipe recipe) {
        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i).getId() == recipe.getId()) {
                recipes.set(i, recipe);
                return true;
            }
        }
        return false;
    }

    // Supprime la recette et Renvoie false si elle n'existe pas
    public synchronized boolean delete(int id) {
        return recipes.removeIf(recipe -> recipe.getId() == id);
    }

    // Liste des tags avec le nombre de recettes qui les utilisent
    public synchronized List<TagCount> countTags() {
        java.util.Map<String, Integer> counts = new java.util.TreeMap<>();
        for (Recipe recipe : recipes) {
            for (String tag : recipe.getTags()) {
                counts.merge(tag.toLowerCase(), 1, Integer::sum);
            }
        }

        List<TagCount> result = new java.util.ArrayList<>();
        for (java.util.Map.Entry<String, Integer> entry : counts.entrySet()) {
            result.add(new TagCount(entry.getKey(), entry.getValue()));
        }
        return result;
    }

    // Vrai si au moins une recette porte ce tag
    public synchronized boolean tagExists(String tag) {
        for (Recipe recipe : recipes) {
            for (String t : recipe.getTags()) {
                if (t.equalsIgnoreCase(tag)) {
                    return true;
                }
            }
        }
        return false;
    }

}
