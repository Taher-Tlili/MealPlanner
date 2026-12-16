package fr.urn.mastersime.mealplanner.resources;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import fr.urn.mastersime.mealplanner.model.Recipe;
import fr.urn.mastersime.mealplanner.model.RecipeRepository;

@Path("recipes")
public class RecipeResource {

    @Inject
    private RecipeRepository recipeRepository;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRecipes(@QueryParam("q") String keyword,
            @QueryParam("tag") String tag,
            @QueryParam("maxTime") Integer maxTime) {

        if (maxTime != null && maxTime <= 0) {
            return ErrorMessage.response(400, "maxTime doit être un nombre de minutes positif");
        }

        return Response.ok(recipeRepository.findAll(keyword, tag, maxTime)).build();
    }

    @GET
    @Path("{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRecipe(@PathParam("id") int id,
            @QueryParam("servings") Integer servings) {

        Recipe recipe = recipeRepository.findById(id);

        if (recipe == null) {
            return ErrorMessage.response(404, "La recette " + id + " est introuvable");
        }

        if (servings != null) {
            if (servings <= 0) {
                return ErrorMessage.response(400, "Le nombre de portions doit être un nombre positif");
            }
            recipe = recipe.scaledTo(servings);
        }

        return Response.ok(recipe).build();
    }
}
