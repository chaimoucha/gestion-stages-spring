"use strict";

/* Point d'entree : qui est connecte, quel menu, quelle vue (navigation par #). */

const ROLES = { ADMIN: "Administration", ENSEIGNANT: "Enseignant", ETUDIANT: "Étudiant" };

/*
 * Deconnexion : la page /logout de Spring Security exige un jeton CSRF.
 * On le lit dans le formulaire de deconnexion d'une page SSR, puis on envoie le formulaire.
 */
document.getElementById("deconnexion").addEventListener("submit", async evenement => {
  evenement.preventDefault();
  const formulaire = evenement.target;
  const page = new DOMParser().parseFromString(await (await fetch("/")).text(), "text/html");
  const jeton = page.querySelector('input[name="_csrf"]');
  if (!jeton) {
    window.location.href = "/login";
    return;
  }
  formulaire.append(el("input", { type: "hidden", name: "_csrf", value: jeton.value }));
  formulaire.submit();
});

/* Vue d'un etudiant : toutes ses pages ont besoin de son stage. */
async function contenuEtudiant(moi, page) {
  const stage = await chargerStage(moi);
  return stage ? page.vue(moi, stage)
    : [entete("journal-text", "Bonjour " + moi.prenom, "Suivez l'avancement de votre stage"), sansStage()];
}

const ESPACES = {
  ETUDIANT: { titre: "Étudiant", pages: PAGES_ETUDIANT, contenu: contenuEtudiant },
  ENSEIGNANT: { titre: "Enseignant", pages: PAGES_ENSEIGNANT, contenu: (moi, page, args) => page.vue(moi, args) },
  ADMIN: { titre: "Administration", pages: PAGES_ADMIN, contenu: (moi, page, args) => page.vue(moi, args) }
};

let dessines = []; // graphiques Chart.js de la vue affichee

async function afficher() {
  const zone = document.getElementById("vue");
  message("");
  try {
    const moi = await api("GET", "/api/moi");
    document.getElementById("nom").textContent = moi.nomComplet;
    document.getElementById("role").textContent = ROLES[moi.role] || moi.role;
    document.getElementById("initiales").textContent =
      moi.nomComplet.split(/\s+/).slice(0, 2).map(mot => mot.charAt(0).toUpperCase()).join("");

    const espace = ESPACES[moi.role];
    if (!espace) {
      zone.replaceChildren(carte("Bientôt disponible", "tools",
        el("p", null, "Cet espace n'est pas encore réalisé en CSR.")));
      return;
    }

    // Adresse : #page/argument1/argument2
    const [cle, ...args] = location.hash.slice(1).split("/");
    const page = espace.pages.find(p => p.cle === cle) || espace.pages[0];
    document.getElementById("menu").replaceChildren(
      el("div", { class: "section" }, espace.titre),
      ...espace.pages.filter(p => !p.cache).map(p =>
        el("a", { class: "lien" + (p.cle === (page.menu || page.cle) ? " active" : ""), href: "#" + p.cle },
          icone(p.icone), " " + p.titre)));

    graphiques = [];
    const contenu = await espace.contenu(moi, page, args);
    document.title = page.titre + " - Gestion des stages";
    dessines.forEach(g => g.destroy());
    zone.replaceChildren(...contenu);
    zone.querySelector(".entete").after(zoneMessage); // messages sous l'en-tete
    dessines = graphiques.flatMap(dessiner => dessiner());
    if (messageSuivant) {
      message(messageSuivant);
      messageSuivant = "";
    }
  } catch (erreur) {
    zone.replaceChildren(zoneMessage);
    message(erreur.message, "danger");
  }
}

window.addEventListener("hashchange", afficher);
afficher();
