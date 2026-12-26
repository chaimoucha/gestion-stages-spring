"use strict";

/* Appels HTTP vers l'API REST et petits outils d'affichage, communs a tous les roles. */

async function api(methode, url, corps) {
  const options = { method: methode, headers: { Accept: "application/json" } };
  if (corps !== undefined) {
    options.headers["Content-Type"] = "application/json";
    options.body = JSON.stringify(corps);
  }
  // Protection CSRF : on renvoie le jeton recu dans le cookie XSRF-TOKEN
  const jeton = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]+)/);
  if (methode !== "GET" && jeton) {
    options.headers["X-XSRF-TOKEN"] = decodeURIComponent(jeton[1]);
  }
  const reponse = await fetch(url, options);
  if (reponse.status === 401) {
    window.location.href = "/login";
    throw new Error("Session expirée");
  }
  if (reponse.status === 204) {
    return null;
  }
  const donnees = await reponse.json().catch(() => null);
  if (!reponse.ok) {
    // ApiError : message general + erreurs par champ
    const champs = donnees && donnees.fieldErrors
      ? Object.entries(donnees.fieldErrors).map(([c, m]) => c + " : " + m).join(" ; ")
      : "";
    const texte = (donnees && donnees.message) || "Erreur " + reponse.status;
    throw new Error(champs ? texte + " (" + champs + ")" : texte);
  }
  return donnees;
}

/*
 * Cree un element. Le texte est toujours insere comme texte, jamais comme HTML :
 * une donnee saisie par un utilisateur ne peut donc pas executer de script (XSS).
 */
function el(balise, attributs, ...enfants) {
  const element = document.createElement(balise);
  for (const [nom, valeur] of Object.entries(attributs || {})) {
    if (nom.startsWith("on")) {
      element.addEventListener(nom.slice(2), valeur);
    } else if (valeur !== null && valeur !== undefined && valeur !== false) {
      element.setAttribute(nom, valeur);
    }
  }
  element.append(...enfants.flat().filter(e => e !== null && e !== undefined && e !== false));
  return element;
}

function icone(nom) {
  return el("i", { class: "bi bi-" + nom });
}

const LIBELLES = {
  EN_ATTENTE: "En attente", EN_COURS: "En cours", TERMINE: "Terminé", VALIDE: "Validé", ANNULE: "Annulé",
  A_FAIRE: "À faire", SOUMISE: "Soumise", VALIDEE: "Validée", REJETEE: "Rejetée",
  PLANIFIEE: "Planifiée", EFFECTUEE: "Effectuée", ANNULEE: "Annulée",
  OBSERVATION: "Observation", RECOMMANDATION: "Recommandation"
};

function badge(statut) {
  return el("span", { class: "badge-statut s-" + statut }, LIBELLES[statut] || statut);
}

/* 2027-02-01 ou 2027-02-01T10:00:00 -> 01/02/2027 */
function date(iso) {
  return iso ? iso.slice(0, 10).split("-").reverse().join("/") : "-";
}

function carte(titre, nomIcone, ...contenu) {
  return el("div", { class: "carte" },
    el("h2", { class: "carte-titre" }, icone(nomIcone), " " + titre), ...contenu);
}

function tableau(colonnes, lignes, texteVide) {
  return el("table", null,
    el("thead", null, el("tr", null, colonnes.map(c => el("th", null, c)))),
    el("tbody", null, lignes.length
      ? lignes.map(cellules => el("tr", null, cellules.map(c => el("td", null, c))))
      : el("tr", null, el("td", { colspan: colonnes.length, class: "vide" }, icone("inbox"), " " + texteVide))));
}

/* En-tete de page : icone, titre, sous-titre et element a droite (badge). */
function entete(nomIcone, titre, sousTitre, droite) {
  return el("div", { class: "entete" },
    el("div", null,
      el("h1", null, icone(nomIcone), el("span", null, titre)),
      el("p", { class: "sous-titre" }, sousTitre)),
    droite);
}

/* Zone des messages : placee sous l'en-tete, comme dans les pages SSR. */
const zoneMessage = document.createElement("div");

function message(texte, type) {
  if (!texte) {
    zoneMessage.replaceChildren();
    return;
  }
  const alerte = el("div", { class: "alert alert-dismissible alert-" + (type || "success") },
    icone(type === "danger" ? "exclamation-triangle" : "check-circle"), " " + texte,
    el("button", { type: "button", class: "btn-close", "aria-label": "Fermer",
      onclick: () => alerte.remove() }));
  zoneMessage.replaceChildren(alerte);
}
