"use strict";

/* Point d'entree : qui est connecte, quel menu, quelle vue (navigation par #). */

async function afficher() {
  const zone = document.getElementById("vue");
  message("");
  try {
    const moi = await api("GET", "/api/moi");
    document.getElementById("nom").textContent = moi.nomComplet;
    document.getElementById("role").textContent = moi.role;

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
    const contenu = stage ? await page.vue(moi, stage) : [sansStage()];
    zone.replaceChildren(el("h1", null, page.titre), ...contenu);
  } catch (erreur) {
    message(erreur.message, "danger");
  }
}

window.addEventListener("hashchange", afficher);
afficher();
