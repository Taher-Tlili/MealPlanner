package fr.urn.mastersime.mealplanner.resources;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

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

        return Response.ok(recipeRepository.findAll(keyword, tag, maxTime)).build();
    }
}