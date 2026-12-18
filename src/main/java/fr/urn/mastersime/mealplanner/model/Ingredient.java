package fr.urn.mastersime.mealplanner.model;

public class Ingredient {

    private String name;
    private double quantity;
    private String unit = "";
    private String category;

    public Ingredient() {
    }

    // Renvoie un message d'erreur si l'ingrédient est invalide, sinon null
    public String validate() {
        if (name == null || name.isBlank()) {
            return "Le nom d'un ingrédient est obligatoire";
        }
        if (quantity <= 0) {
            return "La quantité de l'ingrédient " + name + " doit être positive";
        }
        return null;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
