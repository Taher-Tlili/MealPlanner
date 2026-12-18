package fr.urn.mastersime.mealplanner.resources;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import fr.urn.mastersime.mealplanner.model.RecipeRepository;

@Path("tags")
public class TagResource {

    @Inject
    private RecipeRepository recipeRepository;

    // GET /api/tags : les tags avec le nombre de recettes
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getTags() {
        return Response.ok(recipeRepository.countTags()).build();
    }

    // GET /api/tags/{tag}/recipes : les recettes d'un tag
    @GET
    @Path("{tag}/recipes")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRecipesByTag(@PathParam("tag") String tag) {

        if (!recipeRepository.tagExists(tag)) {
            return ErrorMessage.response(404, "Le tag " + tag + " est introuvable");
        }

        return Response.ok(recipeRepository.findAll(null, tag, null)).build();
    }
}
