const API = "api";

// Protège le texte avant de l'insérer dans du HTML
function escapeHtml(text) {
  const div = document.createElement("div");
  div.textContent = text == null ? "" : String(text);
  return div.innerHTML;
}

function stars(rating) {
  return "\u2605".repeat(rating) + "\u2606".repeat(5 - rating);
}

function tagBadges(tags) {
  let html = "";
  for (const tag of tags) {
    html += '<span class="badge bg-secondary me-1">' + escapeHtml(tag) + "</span>";
  }
  return html;
}

function showMessage(text) {
  const message = document.getElementById("message");
  message.textContent = text;
  message.classList.remove("d-none");
}

function hideMessage() {
  document.getElementById("message").classList.add("d-none");
}

// Lit le message d'erreur renvoyé par l'API ({ "status": ..., "message": ... })
async function readError(response) {
  try {
    const error = await response.json();
    return error.message;
  } catch (e) {
    return "Erreur " + response.status;
  }
}

// ----- Page d'accueil -----

async function loadTags() {
  const response = await fetch(API + "/tags");
  const tags = await response.json();
  const select = document.getElementById("tag");
  for (const item of tags) {
    const option = document.createElement("option");
    option.value = item.tag;
    option.textContent = item.tag + " (" + item.count + ")";
    select.appendChild(option);
  }
}

async function loadRecipes() {
  const params = new URLSearchParams();
  const q = document.getElementById("q").value.trim();
  const tag = document.getElementById("tag").value;
  const maxTime = document.getElementById("maxTime").value;
  if (q) {
    params.set("q", q);
  }
  if (tag) {
    params.set("tag", tag);
  }
  if (maxTime !== "") {
    params.set("maxTime", maxTime);
  }

  const list = document.getElementById("recipes");
  const response = await fetch(API + "/recipes?" + params.toString());

  if (!response.ok) {
    list.innerHTML = "";
    showMessage(await readError(response));
    return;
  }

  hideMessage();
  const recipes = await response.json();
  list.innerHTML = "";

  if (recipes.length === 0) {
    list.innerHTML = '<p class="text-muted">No recipe found.</p>';
    return;
  }

  for (const recipe of recipes) {
    const col = document.createElement("div");
    col.className = "col-md-4";
    col.innerHTML =
      '<div class="card h-100 shadow-sm"><div class="card-body">' +
      '<h5 class="card-title"><a class="text-decoration-none" href="recipe.html?id=' + recipe.id + '">' +
      escapeHtml(recipe.title) + "</a></h5>" +
      '<p class="card-text text-muted">' + escapeHtml(recipe.description) + "</p>" +
      '<p class="mb-1">' + recipe.duration + " min &middot; " + recipe.servings + " servings</p>" +
      '<p class="stars mb-2">' + stars(recipe.rating) + (recipe.favorite ? " \u2665" : "") + "</p>" +
      tagBadges(recipe.tags) +
      "</div></div>";
    list.appendChild(col);
  }
}

if (document.body.dataset.page === "index") {
  document.getElementById("search-form").addEventListener("submit", function (event) {
    event.preventDefault();
    loadRecipes();
  });
  loadTags();
  loadRecipes();
}