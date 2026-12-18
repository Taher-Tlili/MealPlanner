const recipeId = new URLSearchParams(window.location.search).get("id");

async function loadRecipe(servings) {
  let url = API + "/recipes/" + recipeId;
  if (servings) {
    url += "?servings=" + servings;
  }

  const response = await fetch(url, { headers: { "Accept": "application/json" } });
  if (!response.ok) {
    showMessage(await readError(response));
    return;
  }

  hideMessage();
  render(await response.json());
}

function render(recipe) {
  document.getElementById("recipe").classList.remove("d-none");
  document.getElementById("title").textContent = recipe.title;
  document.getElementById("description").textContent = recipe.description || "";
  document.getElementById("info").textContent = recipe.duration + " min";
  document.getElementById("tags").innerHTML = tagBadges(recipe.tags);
  document.getElementById("servings").value = recipe.servings;
  document.getElementById("edit").href = "form.html?id=" + recipe.id;

  // Étoiles : un clic envoie un PATCH avec la nouvelle note
  const rating = document.getElementById("rating");
  rating.innerHTML = "";
  for (let n = 1; n <= 5; n++) {
    const button = document.createElement("button");
    button.type = "button";
    button.className = "star-button" + (n <= recipe.rating ? " active" : "");
    button.textContent = "\u2605";
    button.addEventListener("click", function () {
      patchRecipe({ rating: n });
    });
    rating.appendChild(button);
  }

  // Coeur : un clic inverse le favori
  const favorite = document.getElementById("favorite");
  favorite.textContent = recipe.favorite ? "\u2665 Favorite" : "\u2661 Add to favorites";
  favorite.className = recipe.favorite ? "btn btn-danger" : "btn btn-outline-danger";
  favorite.onclick = function () {
    patchRecipe({ favorite: !recipe.favorite });
  };

  const ingredients = document.getElementById("ingredients");
  ingredients.innerHTML = "";
  for (const ingredient of recipe.ingredients) {
    const li = document.createElement("li");
    li.textContent = (ingredient.quantity + " " + ingredient.unit + " " + ingredient.name)
      .replace("  ", " ");
    ingredients.appendChild(li);
  }

  const steps = document.getElementById("steps");
  steps.innerHTML = "";
  for (const step of recipe.steps) {
    const li = document.createElement("li");
    li.textContent = step;
    steps.appendChild(li);
  }
}

async function patchRecipe(body) {
  const response = await fetch(API + "/recipes/" + recipeId, {
    method: "PATCH",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body)
  });

  if (!response.ok) {
    showMessage(await readError(response));
    return;
  }

  loadRecipe(document.getElementById("servings").value);
}

async function deleteRecipe() {
  if (!confirm("Delete this recipe?")) {
    return;
  }

  const response = await fetch(API + "/recipes/" + recipeId, { method: "DELETE" });

  if (response.status === 204) {
    window.location.href = "index.html";
  } else {
    showMessage(await readError(response));
  }
}

document.getElementById("scale").addEventListener("click", function () {
  loadRecipe(document.getElementById("servings").value);
});
document.getElementById("delete").addEventListener("click", deleteRecipe);

loadRecipe(null);