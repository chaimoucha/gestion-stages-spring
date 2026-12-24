"use strict";

/* Espace etudiant : memes fonctions que les pages Thymeleaf, via l'API REST. */

async function chargerStage(moi) {
  const etudiant = await api("GET", "/api/etudiants/" + moi.id);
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
    carte(stage.sujet, "briefcase",
      el("div", { class: "infos" },
        info("Statut", badge(stage.statut)),
        info("Entreprise", stage.entrepriseNom),
        info("Tuteur", stage.tuteurEntreprise || "-"),
        info("Encadrant", stage.encadrantNomComplet || "Pas encore affecté"),
        info("Période", date(stage.dateDebut) + " → " + date(stage.dateFin)),
        info("Avancement", stage.pourcentageAvancement + " %")),
      el("div", { class: "progress mt-3" },
        el("div", { class: "progress-bar", style: "width:" + stage.pourcentageAvancement + "%" }))),
    carte("Mes étapes", "list-check",
      tableau(["Ordre", "Titre", "Échéance", "Statut", "Commentaire", "Action"],
        etapes.map(e => [e.ordre, e.titre, date(e.dateEcheance), badge(e.statut),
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
    champ("Travaux réalisés", description),
    champ("Pourcentage", pourcentage),
    champ("Étape concernée", etape),
    el("div", { class: "pied-formulaire" },
      el("button", { type: "submit", class: "btn btn-primary" }, "Déclarer")));

  return [
    stage.statut === "EN_COURS"
      ? carte("Déclarer mon avancement", "graph-up", formulaire)
      : el("div", { class: "alert alert-secondary" }, "La déclaration est possible seulement quand le stage est en cours."),
    carte("Historique", "clock-history",
      tableau(["Date", "Avancement", "Étape", "Description"],
        avancements.map(a => [date(a.dateDeclaration), a.pourcentage + " %", a.etapeTitre || "-", a.description]),
        "Aucune déclaration"))
  ];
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
    el("button", { type: "button", class: "btn btn-sm btn-outline-primary", onclick: () => {
      modifie = l.id;
      titre.value = l.titre;
      lien.value = l.lien;
      description.value = l.description || "";
      bouton.textContent = "Enregistrer la modification";
      titre.focus();
    } }, icone("pencil"), " Modifier"),
    el("button", { type: "button", class: "btn btn-sm btn-outline-danger", onclick: () => {
      if (confirm("Supprimer le livrable « " + l.titre + " » ?")) {
        agir(() => api("DELETE", "/api/livrables/" + l.id + "?etudiantId=" + moi.id), "Livrable supprimé.");
      }
    } }, icone("trash"), " Supprimer"));

  // Seuls les liens http(s) sont cliquables
  const adresse = l => /^https?:\/\//i.test(l.lien)
    ? el("a", { href: l.lien, target: "_blank", rel: "noopener noreferrer" }, "Ouvrir")
    : l.lien;

  return [
    carte("Mes livrables", "folder2-open",
      tableau(["Date", "Titre", "Description", "Lien", "Actions"],
        livrables.map(l => [date(l.dateDepot), l.titre, l.description || "-", adresse(l), actions(l)]),
        "Aucun livrable")),
    carte("Déposer ou modifier un livrable", "upload", formulaire)
  ];
}

const PAGES_ETUDIANT = [
  { cle: "stage", titre: "Mon stage", icone: "journal-text", vue: vueStage },
  { cle: "avancements", titre: "Mes avancements", icone: "graph-up", vue: vueAvancements },
  { cle: "livrables", titre: "Mes livrables", icone: "folder2-open", vue: vueLivrables }
];
