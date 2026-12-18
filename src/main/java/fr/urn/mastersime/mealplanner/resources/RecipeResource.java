package fr.urn.mastersime.mealplanner.resources;

import java.net.URI;
import jakarta.ws.rs.FormParam;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import fr.urn.mastersime.mealplanner.model.MealSlot;
import fr.urn.mastersime.mealplanner.model.MenuRepository;

import fr.urn.mastersime.mealplanner.model.Recipe;
import fr.urn.mastersime.mealplanner.model.RecipePatch;
import fr.urn.mastersime.mealplanner.model.RecipeRepository;

@Path("recipes")
public class RecipeResource {
    @Inject
    private MenuRepository menuRepository;
    @Inject
    private RecipeRepository recipeRepository;

    // GET /api/recipes?q=...&tag=...&maxTime=...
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

    // GET /api/recipes/{id}?servings=...
    @GET
    @Path("{id}")
    @Produces({ MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML })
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

    // POST /api/recipes (JSON)
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createRecipe(Recipe recipe, @Context UriInfo uriInfo) {

        if (recipe == null) {
            return ErrorMessage.response(400, "Le corps de la requête est obligatoire");
        }

        String error = recipe.validate();
        if (error != null) {
            return ErrorMessage.response(400, error);
        }

        recipeRepository.add(recipe);

        URI uri = uriInfo.getAbsolutePathBuilder().path(String.valueOf(recipe.getId())).build();
        return Response.created(uri).entity(recipe).build();
    }

    // PUT /api/recipes/{id}
    @PUT
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response replaceRecipe(@PathParam("id") int id, Recipe recipe) {

        if (recipeRepository.findById(id) == null) {
            return ErrorMessage.response(404, "La recette " + id + " est introuvable");
        }

        if (recipe == null) {
            return ErrorMessage.response(400, "Le corps de la requête est obligatoire");
        }

        String error = recipe.validate();
        if (error != null) {
            return ErrorMessage.response(400, error);
        }

        recipe.setId(id);
        recipeRepository.update(recipe);

        return Response.ok(recipe).build();
    }

    // PATCH /api/recipes/{id} : modification partielle (rating et/ou favorite)
    @PATCH
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response patchRecipe(@PathParam("id") int id, RecipePatch patch) {

        Recipe recipe = recipeRepository.findById(id);

        if (recipe == null) {
            return ErrorMessage.response(404, "La recette " + id + " est introuvable");
        }

        if (patch == null) {
            return ErrorMessage.response(400, "Le corps de la requête est obligatoire");
        }

        String error = patch.validate();
        if (error != null) {
            return ErrorMessage.response(400, error);
        }

        recipe.apply(patch);

        return Response.ok(recipe).build();
    }

    // DELETE /api/recipes/{id}
    // DELETE /api/recipes/{id} : refusée si la recette est utilisée dans le menu
    @DELETE
    @Path("{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteRecipe(@PathParam("id") int id) {

        if (recipeRepository.findById(id) == null) {
            return ErrorMessage.response(404, "La recette " + id + " est introuvable");
        }

        MealSlot slot = menuRepository.findByRecipe(id);
        if (slot != null) {
            return ErrorMessage.response(409, "La recette " + id
                    + " est utilisée dans le menu de la semaine (" + slot.getDay() + ", " + slot.getMeal() + ")");
        }

        recipeRepository.delete(id);

        return Response.noContent().build();
    }

    // POST /api/recipes (formulaire) : redirection 303 vers la page de la recette
    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createRecipeFromForm(@FormParam("title") String title,
            @FormParam("duration") int duration,
            @FormParam("servings") int servings,
            @FormParam("tags") String tags,
            @Context UriInfo uriInfo) {

        Recipe recipe = new Recipe();
        recipe.setTitle(title);
        recipe.setDuration(duration);
        recipe.setServings(servings);

        // Les tags arrivent sous forme de texte séparé par des virgules
        if (tags != null) {
            for (String tag : tags.split(",")) {
                if (!tag.isBlank()) {
                    recipe.getTags().add(tag.trim());
                }
            }
        }

        String error = recipe.validate();
        if (error != null) {
            return ErrorMessage.response(400, error);
        }

        recipeRepository.add(recipe);

        // La page recipe.html sera créée avec le client
        URI page = uriInfo.getBaseUri().resolve("../recipe.html?id=" + recipe.getId());
        return Response.seeOther(page).build();
    }
}