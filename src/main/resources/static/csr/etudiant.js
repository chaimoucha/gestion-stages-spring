"use strict";

/* Espace etudiant : memes fonctions que les pages Thymeleaf, via l'API REST. */

async function chargerStage(moi) {
  const etudiant = await api("GET", "/api/etudiants/" + moi.id);
  moi.prenom = etudiant.prenom;
  return etudiant.stageId ? api("GET", "/api/stages/" + etudiant.stageId) : null;
}

function sansStage() {
  return carte("Vous n'avez pas encore de stage", "briefcase",
    el("p", { class: "text-secondary mb-0" }, "Contactez l'administration pour qu'un stage vous soit attribué."));
}

/* Execute une action, affiche le resultat, puis recharge la vue sans recharger la page. */
async function agir(action, succes) {
  try {
    await action();
    await afficher();
    message(succes);
  } catch (erreur) {
    message(erreur.message, "danger");
  }
}

async function vueStage(moi, stage) {
  const [etapes, observations] = await Promise.all([
    api("GET", "/api/stages/" + stage.id + "/etapes"),
    api("GET", "/api/stages/" + stage.id + "/observations")
  ]);

  const info = (libelle, valeur) => el("div", null,
    el("div", { class: "libelle" }, libelle), el("div", { class: "valeur" }, valeur));

  const soumettre = etape => (etape.statut === "A_FAIRE" || etape.statut === "REJETEE")
    && el("button", {
      type: "button", class: "btn btn-sm btn-primary",
      onclick: () => {
        if (confirm("Soumettre l'étape « " + etape.titre + " » à votre encadrant ?")) {
          agir(() => api("POST", "/api/etapes/" + etape.id + "/soumission?etudiantId=" + moi.id),
            "Étape soumise à votre encadrant.");
        }
      }
    }, icone("send"), " Soumettre");

  return [
    entete("journal-text", "Bonjour " + moi.prenom, "Suivez l'avancement de votre stage", badge(stage.statut)),
    carte(stage.sujet, "briefcase",
      el("div", { class: "infos" },
        info("Entreprise", stage.entrepriseNom),
        info("Tuteur", stage.tuteurEntreprise || "-"),
        info("Encadrant", stage.encadrantNomComplet || "Pas encore affecté"),
        info("Période", date(stage.dateDebut) + " → " + date(stage.dateFin))),
      el("div", { class: "mt-3" },
        el("div", { class: "d-flex justify-content-between small mb-1" },
          el("span", { class: "text-secondary" }, "Avancement"),
          el("span", { class: "fw-semibold" }, stage.pourcentageAvancement + " %")),
        el("div", { class: "progress" },
          el("div", { class: "progress-bar", style: "width:" + stage.pourcentageAvancement + "%" })))),
    carte("Mes étapes", "list-check",
      tableau(["Ordre", "Titre", "Échéance", "Statut", "Commentaire de l'encadrant", "Action"],
        etapes.map(e => [e.ordre, el("span", { class: "fw-medium" }, e.titre), date(e.dateEcheance), badge(e.statut),
          e.commentaireValidation || "-", soumettre(e)]),
        "Aucune étape")),
    carte("Observations de mon encadrant", "chat-left-text",
      tableau(["Date", "Type", "Contenu"],
        observations.map(o => [date(o.dateCreation), badge(o.type), o.contenu]),
        "Aucune observation"))
  ];
}

async function vueAvancements(moi, stage) {
  const [avancements, etapes] = await Promise.all([
    api("GET", "/api/stages/" + stage.id + "/avancements"),
    api("GET", "/api/stages/" + stage.id + "/etapes")
  ]);

  const description = el("textarea", { class: "form-control", id: "description", rows: 3, maxlength: 2000, required: true });
  const pourcentage = el("input", { class: "form-control", id: "pourcentage", type: "number", min: 0, max: 100, required: true,
    value: stage.pourcentageAvancement });
  const etape = el("select", { class: "form-select", id: "etape" },
    el("option", { value: "" }, "Aucune"),
    etapes.map(e => el("option", { value: e.id }, e.ordre + ". " + e.titre)));

  const formulaire = el("form", { class: "formulaire", onsubmit: evenement => {
      evenement.preventDefault();
      agir(() => api("POST", "/api/stages/" + stage.id + "/avancements?etudiantId=" + moi.id, {
        description: description.value,
        pourcentage: Number(pourcentage.value),
        etapeId: etape.value ? Number(etape.value) : null
      }), "Avancement enregistré.");
    } },
    champ("Description", description),
    champ("Pourcentage", pourcentage),
    champ("Étape concernée", etape),
    el("div", { class: "pied-formulaire" },
      el("button", { type: "submit", class: "btn btn-primary" }, icone("send"), " Déclarer")));

  return [
    entete("graph-up", "Mes avancements", stage.sujet),
    deuxColonnes(
      stage.statut === "EN_COURS"
        ? carte("Déclarer un avancement", "plus-circle", formulaire)
        : el("div", { class: "alert alert-secondary" }, "La déclaration est possible seulement quand le stage est en cours."),
      carte("Historique", "clock-history",
        tableau(["Date", "Description", "%", "Étape"],
          avancements.map(a => [date(a.dateDeclaration), a.description,
            el("span", { class: "badge-statut s-EN_COURS" }, a.pourcentage + " %"), a.etapeTitre || "-"]),
          "Aucun avancement")))
  ];
}

function deuxColonnes(gauche, droite) {
  return el("div", { class: "row g-4" },
    el("div", { class: "col-lg-5" }, gauche),
    el("div", { class: "col-lg-7" }, droite));
}

function champ(libelle, controle) {
  return el("div", { class: "mb-3" },
    el("label", { class: "form-label", for: controle.id }, libelle), controle);
}

async function vueLivrables(moi, stage) {
  const livrables = await api("GET", "/api/stages/" + stage.id + "/livrables");
  let modifie = null; // livrable en cours de modification

  const titre = el("input", { class: "form-control", id: "titre", maxlength: 150, required: true });
  const lien = el("input", { class: "form-control", id: "lien", type: "url", maxlength: 500, required: true,
    placeholder: "https://..." });
  const description = el("textarea", { class: "form-control", id: "desc", rows: 2, maxlength: 1000 });
  const bouton = el("button", { type: "submit", class: "btn btn-primary" }, "Déposer");

  const formulaire = el("form", { class: "formulaire", onsubmit: evenement => {
      evenement.preventDefault();
      const corps = { titre: titre.value, lien: lien.value, description: description.value };
      agir(() => modifie
        ? api("PUT", "/api/livrables/" + modifie + "?etudiantId=" + moi.id, corps)
        : api("POST", "/api/stages/" + stage.id + "/livrables?etudiantId=" + moi.id, corps),
        modifie ? "Livrable modifié." : "Livrable déposé.");
    } },
    champ("Titre", titre),
    champ("Lien", lien),
    champ("Description", description),
    el("div", { class: "pied-formulaire" }, bouton));

  const actions = l => el("div", { class: "actions" },
    // Seuls les liens http(s) sont cliquables
    /^https?:\/\//i.test(l.lien)
      ? el("a", { href: l.lien, target: "_blank", rel: "noopener noreferrer", class: "btn btn-sm btn-outline-primary" },
          icone("box-arrow-up-right"), " Ouvrir")
      : el("span", { class: "small text-danger" }, icone("shield-exclamation"), " Lien non sûr"),
    el("button", { type: "button", class: "btn btn-sm btn-outline-primary", title: "Modifier", onclick: () => {
      modifie = l.id;
      titre.value = l.titre;
      lien.value = l.lien;
      description.value = l.description || "";
      bouton.textContent = "Enregistrer la modification";
      titre.focus();
    } }, icone("pencil")),
    el("button", { type: "button", class: "btn btn-sm btn-outline-danger", title: "Supprimer", onclick: () => {
      if (confirm("Supprimer le livrable « " + l.titre + " » ?")) {
        agir(() => api("DELETE", "/api/livrables/" + l.id + "?etudiantId=" + moi.id), "Livrable supprimé.");
      }
    } }, icone("trash")));

  const depot = carte("Déposer un livrable", "cloud-upload", formulaire);
  depot.classList.add("formulaire");

  return [
    entete("folder2-open", "Mes livrables", stage.sujet),
    deuxColonnes(depot,
      carte("Livrables déposés", "folder2",
        tableau(["Date", "Titre", "Actions"],
          livrables.map(l => [date(l.dateDepot) + " " + l.dateDepot.slice(11, 16),
            el("div", null, el("div", { class: "fw-medium" }, l.titre),
              el("div", { class: "small text-secondary" }, l.description || "")),
            actions(l)]),
          "Aucun livrable")))
  ];
}

const PAGES_ETUDIANT = [
  { cle: "stage", titre: "Mon stage", icone: "journal-text", vue: vueStage },
  { cle: "avancements", titre: "Mes avancements", icone: "graph-up", vue: vueAvancements },
  { cle: "livrables", titre: "Mes livrables", icone: "folder2-open", vue: vueLivrables }
];
