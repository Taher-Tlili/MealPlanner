package fr.urn.mastersime.mealplanner.model;

import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MenuRepository {

    // Créneaux remplis du menu de la semaine (au départ, le menu est vide)
    private final List<MealSlot> slots = new ArrayList<>();

    public static String currentWeek() {
        LocalDate today = LocalDate.now();
        return String.format("%d-W%02d", today.get(IsoFields.WEEK_BASED_YEAR),
                today.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR));
    }

    // Menu de la semaine courante
    public synchronized WeeklyMenu getMenu() {
        return new WeeklyMenu(currentWeek(), new ArrayList<>(slots));
    }

    // Affecte une recette à un créneau
    public synchronized boolean put(MealSlot slot) {
        for (int i = 0; i < slots.size(); i++) {
            MealSlot existing = slots.get(i);
            if (existing.getDay().equals(slot.getDay()) && existing.getMeal().equals(slot.getMeal())) {
                slots.set(i, slot);
                return false;
            }
        }
        slots.add(slot);
        return true;
    }

    // Vide un créneau et renvoie false s'il était déjà vide
    public synchronized boolean remove(String day, String meal) {
        return slots.removeIf(slot -> slot.getDay().equals(day) && slot.getMeal().equals(meal));
    }

    // Vide tout le menu
    public synchronized void clear() {
        slots.clear();
    }

    // Renvoie le premier créneau qui utilise cette recette, ou null
    public synchronized MealSlot findByRecipe(int recipeId) {
        for (MealSlot slot : slots) {
            if (slot.getRecipeId() == recipeId) {
                return slot;
            }
        }
        return null;
    }
}