## MealPlanner

Application web de gestion de recettes de cuisine et de planification du menu de la semaine.

Nom : TLILI - Prénom : Taher
Master 2 Science des Données (SIME) - Université de Rouen Normandie

## Architecture

MealPlanner est une application Jakarta EE 10 (Java 17, Maven, packaging WAR) déployée sur GlassFish 7, composée d'un service REST et d'un client web. Le service utilise Jakarta REST, avec une classe `ApplicationConfig` annotée `@ApplicationPath("/api")` et trois ressources (`RecipeResource`, `TagResource`, `MenuResource`) qui exposent les opérations GET, POST, PUT, PATCH et DELETE avec les codes HTTP adaptés (201 avec en-tête `Location`, 303 pour le formulaire, 400, 404, 409). 
Le service est sans état : les données sont conservées en mémoire dans deux beans CDI `@ApplicationScoped`, injectés avec `@Inject` dans les ressources, `RecipeRepository` (catalogue chargé au démarrage depuis `recipes.json`) et `MenuRepository` (menu de la semaine courante, identifiée avec `java.time`). Leurs méthodes sont `synchronized` car ces beans sont partagés entre les requêtes.

Le code est organisé en deux couches. Le package `model` contient les classes métier (`Recipe`, `Ingredient`, `MealSlot`, `WeeklyMenu`), leur validation, le calcul des quantités selon le nombre de personnes, la recherche et les repositories. Le package `resources` se limite à lire la requête, appeler le modèle et construire la `Response` ; les erreurs sont renvoyées dans un corps JSON `{ "status", "message" }`.
 Le jour et le repas d'un créneau du menu sont contraints par une expression régulière dans `@Path`, et la suppression d'une recette utilisée dans le menu est refusée avec un code 409.

Le client est un ensemble de pages HTML statiques (`index.html`, `recipe.html`, `form.html`, `menu.html`), avec Bootstrap pour la mise en forme, qui appellent le service avec JavaScript (`fetch`) et se passent l'identifiant de la recette par l'adresse (`recipe.html?id=4`).

