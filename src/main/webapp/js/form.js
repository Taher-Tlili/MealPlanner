const editedId = new URLSearchParams(window.location.search).get("id");
let editedFavorite = false;

// Une ligne "name;quantity;unit;category" devient un ingrédient
function parseIngredients(text) {
  const ingredients = [];
  for (const line of text.split("\n")) {
    if (line.trim() === "") {
      continue;
    }
    const parts = line.split(";").map(function (part) { return part.trim(); });
    ingredients.push({
      name: parts[0],
      quantity: Number(parts[1]) || 0,
      unit: parts[2] || "",
      category: parts[3] || ""
    });
  }
  return ingredients;
}

function parseLines(text) {
  return text.split("\n")
    .map(function (line) { return line.trim(); })
    .filter(function (line) { return line !== ""; });
}

// En modification, on remplit le formulaire avec la recette existante
async function loadForEdit() {
  document.getElementById("form-title").textContent = "Edit recipe";

  const response = await fetch(API + "/recipes/" + editedId, { headers: { "Accept": "application/json" } });
  if (!response.ok) {
    showMessage(await readError(response));
    return;
  }

  const recipe = await response.json();
  editedFavorite = recipe.favorite;
  document.getElementById("title").value = recipe.title;
  document.getElementById("description").value = recipe.description || "";
  document.getElementById("duration").value = recipe.duration;
  document.getElementById("servings").value = recipe.servings;
  document.getElementById("rating").value = recipe.rating;
  document.getElementById("tags").value = recipe.tags.join(", ");
  document.getElementById("ingredients").value = recipe.ingredients
    .map(function (i) { return i.name + ";" + i.quantity + ";" + i.unit + ";" + i.category; })
    .join("\n");
  document.getElementById("steps").value = recipe.steps.join("\n");
}

async function saveRecipe(event) {
  event.preventDefault();

  const recipe = {
    title: document.getElementById("title").value,
    description: document.getElementById("description").value,
    duration: Number(document.getElementById("duration").value),
    servings: Number(document.getElementById("servings").value),
    rating: Number(document.getElementById("rating").value),
    favorite: editedFavorite,
    tags: document.getElementById("tags").value.split(",")
      .map(function (tag) { return tag.trim(); })
      .filter(function (tag) { return tag !== ""; }),
    ingredients: parseIngredients(document.getElementById("ingredients").value),
    steps: parseLines(document.getElementById("steps").value)
  };

  const method = editedId ? "PUT" : "POST";
  const url = API + "/recipes" + (editedId ? "/" + editedId : "");

  const response = await fetch(url, {
    method: method,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(recipe)
  });

  if (!response.ok) {
    showMessage(await readError(response));
    return;
  }

  const saved = await response.json();
  window.location.href = "recipe.html?id=" + saved.id;
}

document.getElementById("recipe-form").addEventListener("submit", saveRecipe);

if (editedId) {
  loadForEdit();
}