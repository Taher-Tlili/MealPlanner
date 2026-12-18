const API = "api";
const DAYS = ["monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday"];
const DAY_LABELS = ["Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"];
// [identifiant du repas, libelle]
const MEALS = [["lunch", "D\u00e9jeuner"], ["dinner", "D\u00eener"]];

let recipes = [];
let slots = {};
let saved = false;

function el(tag, className, text) {
  const e = document.createElement(tag);
  if (className) e.className = className;
  if (text !== undefined) e.textContent = text;
  return e;
}

function showMessage(text) {
  const message = document.getElementById("message");
  message.textContent = text;
  message.classList.toggle("d-none", text === "");
}

// Lit le message d'erreur de l'API 
async function readError(response) {
  try {
    const error = await response.json();
    return error.message;
  } catch (e) {
    return "Erreur " + response.status;
  }
}
// Lundi de la semaine ISO "2026-W51"
function weekStart(week) {
  const parts = week.split("-W");
  const year = Number(parts[0]);
  const number = Number(parts[1]);
  const jan4 = new Date(year, 0, 4);
  const dayOfWeek = jan4.getDay() || 7;
  return new Date(year, 0, 4 - (dayOfWeek - 1) + (number - 1) * 7);
}

function addDays(date, days) {
  return new Date(date.getFullYear(), date.getMonth(), date.getDate() + days);
}

async function loadMenu() {
  const response = await fetch(API + "/menu");
  const menu = await response.json();

  slots = {};
  for (const slot of menu.slots) {
    slots[slot.day + "/" + slot.meal] = slot;
  }

  const monday = weekStart(menu.week);
  const sunday = addDays(monday, 6);
  const options = { day: "numeric", month: "short" };
  document.getElementById("week").textContent = menu.week + " \u00b7 "
    + monday.toLocaleDateString("fr-FR", options) + " - " + sunday.toLocaleDateString("fr-FR", options);

  render(monday);
}

function render(monday) {
  // En-tete : un jour par colonne
  const head = document.getElementById("menu-head");
  head.innerHTML = "";
  head.appendChild(el("th"));
  for (let i = 0; i < DAYS.length; i++) {
    head.appendChild(el("th", "text-center", DAY_LABELS[i] + " " + addDays(monday, i).getDate()));
  }

  const body = document.getElementById("menu-body");
  body.innerHTML = "";
  for (const meal of MEALS) {
    const tr = el("tr");
    tr.appendChild(el("th", "table-light text-nowrap", meal[1]));

    for (const day of DAYS) {
      const slot = slots[day + "/" + meal[0]];
      const td = el("td", slot ? "" : "table-light");

      const select = el("select", "form-select form-select-sm");
      const none = el("option", "", "\u2014");
      none.value = "";
      select.appendChild(none);
      for (const recipe of recipes) {
        const option = el("option", "", recipe.title);
        option.value = recipe.id;
        select.appendChild(option);
      }
      select.value = slot ? slot.recipeId : "";
      td.appendChild(select);

      // Chaque modification est enregistree tout de suite sur le serveur
      select.addEventListener("change", function () {
        if (select.value === "") {
          clearSlot(day, meal[0]);
        } else {
          const recipe = recipes.find(function (r) { return r.id === Number(select.value); });
          save(day, meal[0], recipe.id, slot ? slot.servings : recipe.servings);
        }
      });

      // Le nombre de personnes n'apparait que si une recette est choisie
      if (slot) {
        const group = el("div", "input-group input-group-sm mt-1");
        const servings = el("input", "form-control");
        servings.type = "number";
        servings.min = "1";
        servings.title = "Nombre de personnes";
        servings.value = slot.servings;
        servings.addEventListener("change", function () {
          save(day, meal[0], slot.recipeId, Number(servings.value));
        });
        group.appendChild(servings);
        group.appendChild(el("span", "input-group-text", "pers."));
        td.appendChild(group);
      }

      tr.appendChild(td);
    }
    body.appendChild(tr);
  }

  document.getElementById("saved").textContent = saved ? "Menu enregistr\u00e9 \u00b7 " : "";
  document.getElementById("count").textContent =
    Object.keys(slots).length + " repas planifi\u00e9s sur 14";
}

async function save(day, meal, recipeId, servings) {
  const response = await fetch(API + "/menu/" + day + "/" + meal, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ recipeId: recipeId, servings: servings })
  });

  if (response.ok) {
    saved = true;
    showMessage("");
  } else {
    showMessage(await readError(response));
  }
  loadMenu();
}

async function clearSlot(day, meal) {
  const response = await fetch(API + "/menu/" + day + "/" + meal, { method: "DELETE" });

  // 404 : le creneau etait deja vide, ce n'est pas une erreur pour l'utilisateur
  if (response.status === 204 || response.status === 404) {
    saved = true;
    showMessage("");
  } else {
    showMessage(await readError(response));
  }
  loadMenu();
}

document.getElementById("clear-all").addEventListener("click", async function () {
  if (!confirm("Vider tout le menu de la semaine ?")) {
    return;
  }
  await fetch(API + "/menu", { method: "DELETE" });
  saved = true;
  showMessage("");
  loadMenu();
});

async function init() {
  const response = await fetch(API + "/recipes");
  recipes = await response.json();
  loadMenu();
}

init();