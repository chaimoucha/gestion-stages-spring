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

async function afficher() {
  const zone = document.getElementById("vue");
  message("");
  try {
    const moi = await api("GET", "/api/moi");
    document.getElementById("nom").textContent = moi.nomComplet;
    document.getElementById("role").textContent = ROLES[moi.role] || moi.role;
    document.getElementById("initiales").textContent =
      moi.nomComplet.split(/\s+/).slice(0, 2).map(mot => mot.charAt(0).toUpperCase()).join("");

    if (moi.role !== "ETUDIANT") {
      zone.replaceChildren(carte("Bientôt disponible", "tools",
        el("p", null, "Cet espace n'est pas encore réalisé en CSR.")));
      return;
    }

    const page = PAGES_ETUDIANT.find(p => "#" + p.cle === location.hash) || PAGES_ETUDIANT[0];
    document.getElementById("menu").replaceChildren(
      el("div", { class: "section" }, "Étudiant"),
      ...PAGES_ETUDIANT.map(p => el("a", { class: "lien" + (p === page ? " active" : ""), href: "#" + p.cle },
        icone(p.icone), " " + p.titre)));

    const stage = await chargerStage(moi);
    const contenu = stage ? await page.vue(moi, stage) : [entete("journal-text", "Bonjour " + moi.prenom, "Suivez l'avancement de votre stage"), sansStage()];
    document.title = page.titre + " - Gestion des stages";
    // contenu[0] est l'en-tete : les messages viennent juste en dessous
    zone.replaceChildren(contenu[0], zoneMessage, ...contenu.slice(1));
  } catch (erreur) {
    message(erreur.message, "danger");
  }
}

window.addEventListener("hashchange", afficher);
afficher();
