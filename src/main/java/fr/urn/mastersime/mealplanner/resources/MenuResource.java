package fr.urn.mastersime.mealplanner.resources;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import fr.urn.mastersime.mealplanner.model.MealSlot;
import fr.urn.mastersime.mealplanner.model.MenuRepository;
import fr.urn.mastersime.mealplanner.model.RecipeRepository;

@Path("menu")
public class MenuResource {

    // Le jour et le repas sont limités par une expression régulière : le reste
    // donne un 404
    private static final String SLOT_PATH = "{day: monday|tuesday|wednesday|thursday|friday|saturday|sunday}/{meal: lunch|dinner}";

    @Inject
    private MenuRepository menuRepository;

    @Inject
    private RecipeRepository recipeRepository;

    // GET /api/menu : le menu de la semaine courante
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMenu() {
        return Response.ok(menuRepository.getMenu()).build();
    }

    // PUT /api/menu/{day}/{meal} : crée (201) ou remplace (200) un créneau
    @PUT
    @Path(SLOT_PATH)
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response putSlot(@PathParam("day") String day,
            @PathParam("meal") String meal,
            MealSlot slot,
            @Context UriInfo uriInfo) {

        if (slot == null) {
            return ErrorMessage.response(400, "Le corps de la requête est obligatoire");
        }
        if (recipeRepository.findById(slot.getRecipeId()) == null) {
            return ErrorMessage.response(400, "La recette " + slot.getRecipeId() + " n'existe pas");
        }
        if (slot.getServings() <= 0) {
            return ErrorMessage.response(400, "Le nombre de personnes doit être positif");
        }

        slot.setDay(day);
        slot.setMeal(meal);

        if (menuRepository.put(slot)) {
            return Response.created(uriInfo.getAbsolutePath()).entity(slot).build();
        }
        return Response.ok(slot).build();
    }

    // DELETE /api/menu/{day}/{meal} : vide un créneau
    @DELETE
    @Path(SLOT_PATH)
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteSlot(@PathParam("day") String day, @PathParam("meal") String meal) {

        if (!menuRepository.remove(day, meal)) {
            return ErrorMessage.response(404, "Le créneau (" + day + ", " + meal + ") est vide");
        }

        return Response.noContent().build();
    }

    // DELETE /api/menu : vide tout le menu
    @DELETE
    public Response clearMenu() {
        menuRepository.clear();
        return Response.noContent().build();
    }
}