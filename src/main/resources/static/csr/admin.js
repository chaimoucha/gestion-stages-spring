"use strict";

/* Espace administrateur : memes pages que la version Thymeleaf, via l'API REST. */

let messageSuivant = ""; // affiche par app.js apres un changement de page

/* ---------- Outils : listes et formulaires ---------- */

function enteteAdmin(nomIcone, titre, lien, texteLien) {
  return entete(nomIcone, titre, "", lien
    && el("a", { href: lien, class: "btn btn-primary" }, icone("plus-lg"), " " + texteLien));
}

function boutonModifier(lien) {
  return el("a", { href: lien, class: "btn btn-sm btn-outline-primary" }, icone("pencil"), " Modifier");
}

function boutonSupprimer(question, url, succes, texte) {
  return el("button", { type: "button", class: "btn btn-sm btn-outline-danger", title: "Supprimer",
    onclick: () => {
      if (confirm(question)) {
        agir(() => api("DELETE", url), succes);
      }
    } }, icone("trash"), texte === "" ? null : " Supprimer");
}

function liste(choix, valeur, attributs) {
  const controle = el("select", { class: "form-select", ...attributs },
    choix.map(([v, texte]) => el("option", { value: v }, texte)));
  controle.value = valeur === null || valeur === undefined ? "" : String(valeur);
  return controle;
}

/*
 * Formulaire de creation / modification.
 * champs : [{ nom, libelle, taille (colonnes), type, max, requis, choix, exemple, nombre }]
 */
function pageFormulaire({ icone: nomIcone, titre, retour, retourTexte, sections, valeurs, envoyer, succes }) {
  const controles = [];
  const champ = c => {
    const attributs = { id: "champ-" + c.nom, name: c.nom, required: c.requis, maxlength: c.max, placeholder: c.exemple };
    let controle;
    if (c.choix) {
      controle = liste(c.choix, valeurs[c.nom], attributs);
    } else {
      controle = el(c.type === "textarea" ? "textarea" : "input",
        { class: "form-control", ...attributs, ...(c.type === "textarea" ? { rows: 3 } : { type: c.type || "text" }) });
      controle.value = valeurs[c.nom] || "";
    }
    controles.push([c, controle]);
    return el("div", { class: "col-md-" + (c.taille || 12) },
      el("label", { class: "form-label", for: "champ-" + c.nom }, c.libelle, c.requis && el("span", { class: "requis" }, " *")),
      controle);
  };
  const formulaire = el("form", { onsubmit: async evenement => {
      evenement.preventDefault();
      const corps = {};
      for (const [c, controle] of controles) {
        corps[c.nom] = controle.value === "" ? null : c.nombre ? Number(controle.value) : controle.value;
      }
      try {
        await envoyer(corps);
        messageSuivant = succes;
        location.hash = retour;
      } catch (erreur) {
        message(erreur.message, "danger"); // la saisie reste dans le formulaire
        window.scrollTo(0, 0);
      }
    } },
    sections.flatMap(([sousTitre, sousIcone, champs], i) => [
      el("h2", { class: "carte-titre " + (i ? "mt-4" : "mt-0") }, icone(sousIcone), " " + sousTitre),
      el("div", { class: "row g-3" }, champs.map(champ))
    ]),
    el("div", { class: "pied-formulaire" },
      el("a", { href: "#" + retour, class: "btn btn-outline-secondary" }, "Annuler"),
      el("button", { type: "submit", class: "btn btn-primary" }, icone("check-lg"), " Enregistrer")));
  return [
    el("div", { class: "ariane" }, el("a", { href: "#" + retour }, retourTexte), icone("chevron-right"), " " + titre),
    entete(nomIcone, titre, "Les champs marqués d'un * sont obligatoires."),
    el("div", { class: "carte formulaire" }, formulaire)
  ];
}

/* Creation (id absent) ou modification d'une ressource. */
async function formulaireRessource(chemin, id, config) {
  const url = "/api/" + chemin + (id ? "/" + Number(id) : "");
  return pageFormulaire({ ...config, retour: chemin,
    titre: id ? config.titreModif : config.titreNouveau,
    valeurs: id ? await api("GET", url) : {},
    succes: id ? config.succesModif : config.succesNouveau,
    envoyer: corps => api(id ? "PUT" : "POST", url, corps) });
}

/* ---------- Etudiants ---------- */

async function vueEtudiantsAdmin(moi, [a, action]) {
  if (a === "nouveau" || action === "modifier") {
    return formulaireRessource("etudiants", action && a, {
      icone: "person-vcard", retourTexte: "Étudiants",
      titreNouveau: "Nouvel étudiant", titreModif: "Modifier un étudiant",
      succesNouveau: "Étudiant ajouté", succesModif: "Étudiant modifié",
      sections: [
        ["Identité", "person", [
          { nom: "matricule", libelle: "Matricule", taille: 4, max: 20, requis: true, exemple: "E001" },
          { nom: "nom", libelle: "Nom", taille: 4, max: 60, requis: true },
          { nom: "prenom", libelle: "Prénom", taille: 4, max: 60, requis: true },
          { nom: "email", libelle: "E-mail", type: "email", max: 120, requis: true, exemple: "prenom.nom@iit.tn" }]],
        ["Formation", "mortarboard", [
          { nom: "filiere", libelle: "Filière", taille: 8, max: 80, exemple: "Génie logiciel" },
          { nom: "niveau", libelle: "Niveau", taille: 4, max: 30, exemple: "3e année" }]]]
    });
  }
  if (action === "affecter") {
    return vueAffectation(Number(a));
  }
  const etudiants = await api("GET", "/api/etudiants");
  return [
    enteteAdmin("people", "Étudiants", "#etudiants/nouveau", "Nouvel étudiant"),
    tableau(["Matricule", "Nom", "Filière", "Encadrant", "Actions"],
      etudiants.map(e => [e.matricule, e.prenom + " " + e.nom, e.filiere || "-",
        e.encadrantNomComplet || el("span", { class: "badge-statut s-EN_ATTENTE" }, "Aucun"),
        el("div", { class: "actions" },
          boutonModifier("#etudiants/" + e.id + "/modifier"),
          el("a", { href: "#etudiants/" + e.id + "/affecter", class: "btn btn-sm btn-outline-primary" },
            icone("person-plus"), " Affecter"),
          boutonSupprimer("Supprimer " + e.prenom + " " + e.nom + " ?", "/api/etudiants/" + e.id, "Étudiant supprimé"))]),
      "Aucun étudiant pour l'instant")
  ];
}

async function vueAffectation(id) {
  const [etudiant, enseignants] = await Promise.all(
    [api("GET", "/api/etudiants/" + id), api("GET", "/api/enseignants")]);
  const choix = liste([["", "Choisir un enseignant"], ...enseignants.map(e =>
    [e.id, e.prenom + " " + e.nom + (e.grade ? " (" + e.grade + ")" : "")])],
    etudiant.encadrantId, { id: "enseignantId", required: true });
  return [
    el("div", { class: "ariane" }, el("a", { href: "#etudiants" }, "Étudiants"), icone("chevron-right"), " Affecter un encadrant"),
    entete("person-plus", "Affecter un encadrant", ""),
    el("div", { class: "carte formulaire", style: "max-width:560px" },
      el("div", { class: "d-flex align-items-center gap-3 mb-4" },
        el("div", { class: "icone-ronde" }, icone("person")),
        el("div", null,
          el("div", { class: "fw-semibold" }, etudiant.prenom + " " + etudiant.nom),
          el("div", { class: "text-secondary small" }, etudiant.matricule + " · " + (etudiant.encadrantNomComplet
            ? "Encadrant actuel : " + etudiant.encadrantNomComplet : "Aucun encadrant")))),
      el("form", { onsubmit: async evenement => {
          evenement.preventDefault();
          try {
            await api("PUT", "/api/etudiants/" + id + "/encadrant", { enseignantId: Number(choix.value) });
            messageSuivant = "Encadrant affecté";
            location.hash = "etudiants";
          } catch (erreur) {
            message(erreur.message, "danger");
          }
        } },
        el("label", { class: "form-label", for: "enseignantId" }, "Enseignant encadrant *"), choix,
        el("div", { class: "pied-formulaire" },
          el("a", { href: "#etudiants", class: "btn btn-outline-secondary" }, "Annuler"),
          el("button", { type: "submit", class: "btn btn-primary" }, icone("person-check"), " Affecter"))))
  ];
}

/* ---------- Enseignants ---------- */

async function vueEnseignantsAdmin(moi, [a, action]) {
  if (a === "nouveau" || action === "modifier") {
    return formulaireRessource("enseignants", action && a, {
      icone: "person-badge", retourTexte: "Enseignants",
      titreNouveau: "Nouvel enseignant", titreModif: "Modifier un enseignant",
      succesNouveau: "Enseignant ajouté", succesModif: "Enseignant modifié",
      sections: [
        ["Identité", "person", [
          { nom: "nom", libelle: "Nom", taille: 6, max: 60, requis: true },
          { nom: "prenom", libelle: "Prénom", taille: 6, max: 60, requis: true },
          { nom: "email", libelle: "E-mail", type: "email", max: 120, requis: true, exemple: "prenom.nom@iit.tn" }]],
        ["Poste", "briefcase", [
          { nom: "grade", libelle: "Grade", taille: 6, max: 60, exemple: "Maître assistant" },
          { nom: "departement", libelle: "Département", taille: 6, max: 80, exemple: "Informatique" }]]]
    });
  }
  const enseignants = await api("GET", "/api/enseignants");
  return [
    enteteAdmin("person-badge", "Enseignants", "#enseignants/nouveau", "Nouvel enseignant"),
    tableau(["Nom", "E-mail", "Grade", "Département", "Étudiants", "Actions"],
      enseignants.map(e => [el("span", { class: "fw-medium" }, e.prenom + " " + e.nom), e.email,
        e.grade || "-", e.departement || "-",
        el("span", { class: "badge-statut s-EN_COURS" }, String(e.nombreEtudiants)),
        el("div", { class: "actions" },
          boutonModifier("#enseignants/" + e.id + "/modifier"),
          boutonSupprimer("Supprimer " + e.prenom + " " + e.nom + " ?", "/api/enseignants/" + e.id, "Enseignant supprimé"))]),
      "Aucun enseignant pour l'instant")
  ];
}

/* ---------- Entreprises ---------- */

async function vueEntreprisesAdmin(moi, [a, action]) {
  if (a === "nouveau" || action === "modifier") {
    return formulaireRessource("entreprises", action && a, {
      icone: "building", retourTexte: "Entreprises",
      titreNouveau: "Nouvelle entreprise", titreModif: "Modifier une entreprise",
      succesNouveau: "Entreprise ajoutée", succesModif: "Entreprise modifiée",
      sections: [
        ["Entreprise", "building", [
          { nom: "nom", libelle: "Nom", taille: 7, max: 120, requis: true },
          { nom: "secteur", libelle: "Secteur", taille: 5, max: 80, exemple: "Logiciel, Télécoms…" }]],
        ["Coordonnées", "geo-alt", [
          { nom: "adresse", libelle: "Adresse", taille: 8, max: 255 },
          { nom: "ville", libelle: "Ville", taille: 4, max: 60 },
          { nom: "email", libelle: "E-mail", type: "email", taille: 7, max: 120, exemple: "contact@entreprise.tn" },
          { nom: "telephone", libelle: "Téléphone", taille: 5, max: 20, exemple: "71 000 000" }]]]
    });
  }
  const nom = a ? decodeURIComponent(a) : "";
  const entreprises = await api("GET", "/api/entreprises" + (nom ? "?nom=" + encodeURIComponent(nom) : ""));
  const recherche = el("input", { class: "form-control", placeholder: "Rechercher par nom" });
  recherche.value = nom;
  return [
    enteteAdmin("building", "Entreprises", "#entreprises/nouveau", "Nouvelle entreprise"),
    el("form", { class: "d-flex gap-2 mb-3", style: "max-width:520px", onsubmit: evenement => {
        evenement.preventDefault();
        location.hash = "entreprises/" + encodeURIComponent(recherche.value.trim());
      } },
      el("div", { class: "input-group" }, el("span", { class: "input-group-text bg-white" }, icone("search")), recherche),
      el("button", { type: "submit", class: "btn btn-primary" }, "Rechercher"),
      el("a", { href: "#entreprises", class: "btn btn-outline-secondary text-nowrap" }, "Tout afficher")),
    tableau(["Nom", "Secteur", "Ville", "E-mail", "Téléphone", "Stages", "Actions"],
      entreprises.map(e => [el("span", { class: "fw-medium" }, e.nom), e.secteur || "-", e.ville || "-",
        e.email || "-", e.telephone || "-",
        el("span", { class: "badge-statut s-EN_COURS" }, String(e.nombreStages)),
        el("div", { class: "actions" },
          boutonModifier("#entreprises/" + e.id + "/modifier"),
          boutonSupprimer("Supprimer l'entreprise " + e.nom + " ?", "/api/entreprises/" + e.id, "Entreprise supprimée"))]),
      "Aucune entreprise trouvée")
  ];
}

/* ---------- Stages ---------- */

const STATUTS_STAGE = ["EN_ATTENTE", "EN_COURS", "TERMINE", "VALIDE", "ANNULE"];
const CHOIX_STATUT = () => STATUTS_STAGE.map(s => [s, LIBELLES[s]]);

async function vueStagesAdmin(moi, [a, action]) {
  if (a === "nouveau" || action === "modifier") {
    const [etudiants, entreprises] = await Promise.all(
      [api("GET", "/api/etudiants"), api("GET", "/api/entreprises")]);
    return formulaireRessource("stages", action && a, {
      icone: "briefcase", retourTexte: "Stages",
      titreNouveau: "Nouveau stage", titreModif: "Modifier un stage",
      succesNouveau: "Stage créé", succesModif: "Stage modifié",
      sections: [
        ["Participants", "people", [
          { nom: "etudiantId", libelle: "Étudiant", taille: 6, requis: true, nombre: true,
            choix: [["", "Choisir un étudiant"], ...etudiants.map(e => [e.id, e.prenom + " " + e.nom + " (" + e.matricule + ")"])] },
          { nom: "entrepriseId", libelle: "Entreprise", taille: 6, requis: true, nombre: true,
            choix: [["", "Choisir une entreprise"], ...entreprises.map(e => [e.id, e.nom])] },
          { nom: "tuteurEntreprise", libelle: "Tuteur en entreprise", taille: 6, max: 120 }]],
        ["Sujet", "file-text", [
          { nom: "sujet", libelle: "Sujet", max: 200, requis: true },
          { nom: "description", libelle: "Description", type: "textarea", max: 2000 }]],
        ["Période", "calendar-range", [
          { nom: "dateDebut", libelle: "Date de début", type: "date", taille: 6, requis: true },
          { nom: "dateFin", libelle: "Date de fin", type: "date", taille: 6, requis: true }]]]
    });
  }
  const statut = STATUTS_STAGE.includes(a) ? a : "";
  const stages = await api("GET", "/api/stages" + (statut ? "?statut=" + statut : ""));
  const filtre = liste([["", "Tous les statuts"], ...CHOIX_STATUT()], statut,
    { onchange: () => location.hash = "stages" + (filtre.value ? "/" + filtre.value : "") });

  const changement = s => {
    const choix = liste(CHOIX_STATUT(), s.statut, { class: "form-select form-select-sm", style: "width:auto" });
    return el("div", { class: "d-flex gap-1" }, choix,
      el("button", { type: "button", class: "btn btn-sm btn-outline-primary", title: "Changer le statut",
        onclick: () => agir(() => api("PATCH", "/api/stages/" + s.id + "/statut", { statut: choix.value }),
          "Statut changé en " + LIBELLES[choix.value]) }, icone("arrow-repeat")));
  };
  return [
    enteteAdmin("briefcase", "Stages", "#stages/nouveau", "Nouveau stage"),
    el("div", { class: "input-group mb-3", style: "max-width:420px" },
      el("span", { class: "input-group-text bg-white" }, icone("funnel")), filtre),
    tableau(["Sujet", "Étudiant", "Entreprise", "Période", "Statut", "Avancement", "Actions"],
      stages.map(s => [el("span", { class: "fw-medium" }, s.sujet), s.etudiantNomComplet, s.entrepriseNom,
        el("span", { class: "text-nowrap small" }, date(s.dateDebut) + " → " + date(s.dateFin)),
        badge(s.statut),
        el("div", { style: "min-width:110px" },
          el("div", { class: "small text-secondary" }, s.pourcentageAvancement + " %"),
          el("div", { class: "progress" }, el("div", { class: "progress-bar", style: "width:" + s.pourcentageAvancement + "%" }))),
        el("div", { class: "actions" }, boutonModifier("#stages/" + s.id + "/modifier"), changement(s),
          boutonSupprimer("Supprimer le stage de " + s.etudiantNomComplet + " ?", "/api/stages/" + s.id, "Stage supprimé", ""))]),
      "Aucun stage")
  ];
}

/* ---------- Tableau de bord ---------- */

async function vueTableauAdmin() {
  const stats = await api("GET", "/api/stages/statistiques");
  const kpi = (nomIcone, valeur, libelle, lien) => el("div", { class: "col-sm-6 col-xl-3" },
    el("a", { href: lien, class: "text-decoration-none text-reset" },
      el("div", { class: "kpi" }, el("div", { class: "icone" }, icone(nomIcone)),
        el("div", null, el("div", { class: "valeur" }, String(valeur)), el("div", { class: "libelle" }, libelle)))));
  const colonne = (largeur, contenu) => {
    contenu.classList.add("h-100");
    return el("div", { class: "col-lg-" + largeur }, contenu);
  };
  const vide = texte => el("p", { class: "vide-graphique" }, icone("inbox"), " " + texte);
  const anneauAvec = (canvas, valeur, libelle, classe) => el("div", { class: "graphique " + classe }, canvas,
    el("div", { class: classe === "graphique-jauge" ? "centre-jauge" : "centre-anneau" },
      el("div", { class: "valeur" }, valeur), el("div", { class: "libelle" }, libelle)));
  const aSurveiller = (nomIcone, texte, n, alerte, lien, action, derniere) =>
    el("div", { class: "d-flex justify-content-between align-items-center py-2" + (derniere ? "" : " border-bottom") },
      el("span", null, icone(nomIcone), " " + texte),
      el("span", null, el("span", { class: "badge-statut s-" + (n > 0 ? alerte : "VALIDE") }, String(n)),
        el("a", { href: lien, class: "ms-2 small" }, action)));

  const statuts = el("canvas");
  const entreprises = el("canvas");
  const jauge = el("canvas");
  const encadrement = el("canvas");
  const sans = stats.etudiantsSansEncadrant;
  graphiques.push(() => dessinerAdmin(stats, statuts, entreprises, jauge, encadrement));

  return [
    entete("speedometer2", "Tableau de bord", "Vue d'ensemble des stages de l'établissement",
      el("a", { href: "#stages/nouveau", class: "btn btn-primary" }, icone("plus-lg"), " Nouveau stage")),
    el("div", { class: "row g-3 mb-4" },
      kpi("briefcase", stats.totalStages, "Stages", "#stages"),
      kpi("people", stats.totalEtudiants, "Étudiants", "#etudiants"),
      kpi("person-badge", stats.totalEnseignants, "Enseignants", "#enseignants"),
      kpi("building", stats.totalEntreprises, "Entreprises", "#entreprises")),
    el("div", { class: "row g-4" },
      colonne(5, carte("Stages par statut", "pie-chart", stats.totalStages
        ? [anneauAvec(statuts, String(stats.totalStages), "stages", "graphique-anneau"),
           el("div", { class: "legende" }, Object.entries(stats.stagesParStatut).map(([s, n]) =>
             el("a", { href: "#stages/" + s, class: "legende-ligne" }, el("span", { class: "pastille p-" + s }), badge(s),
               el("span", { class: "fw-semibold" }, String(n)))))]
        : vide("Aucun stage"))),
      colonne(7, carte("Stages par entreprise", "bar-chart", Object.keys(stats.stagesParEntreprise).length
        ? el("div", { class: "graphique graphique-barres" }, entreprises)
        : vide("Aucun stage")))),
    el("div", { class: "row g-4 mt-0" },
      colonne(4, carte("Avancement moyen", "speedometer",
        anneauAvec(jauge, stats.avancementMoyen.toFixed(1).replace(".", ",") + " %", "des stages en cours", "graphique-jauge"))),
      colonne(4, carte("Encadrement", "person-check", stats.totalEtudiants
        ? anneauAvec(encadrement, (stats.totalEtudiants - sans) + "/" + stats.totalEtudiants, "encadrés", "graphique-anneau petit")
        : vide("Aucun étudiant"))),
      colonne(4, carte("À surveiller", "bell",
        aSurveiller("person-exclamation", "Étudiants sans encadrant", sans, "ANNULE", "#etudiants", "Voir"),
        aSurveiller("briefcase", "Étudiants sans stage", stats.etudiantsSansStage, "TERMINE", "#stages/nouveau", "Créer", true))))
  ];
}

/* Memes graphiques que js/tableau-de-bord.js (Chart.js). */
function dessinerAdmin(stats, statuts, entreprises, jauge, encadrement) {
  if (typeof Chart === "undefined") {
    return [];
  }
  Chart.defaults.font.family = getComputedStyle(document.body).fontFamily;
  Chart.defaults.color = "#6B6680";
  const couleurs = { EN_ATTENTE: "#B4AFC4", EN_COURS: "#7C3AED", TERMINE: "#F59E0B", VALIDE: "#10B981", ANNULE: "#F43F5E" };
  const anneau = (canvas, labels, data, fond) => new Chart(canvas, {
    type: "doughnut",
    data: { labels, datasets: [{ data, backgroundColor: fond, borderColor: "#FFFFFF", borderWidth: 3 }] },
    options: { cutout: "72%", plugins: { legend: { display: false } }, maintainAspectRatio: false }
  });
  const crees = [];
  const cles = Object.keys(stats.stagesParStatut);
  if (statuts.isConnected) {
    crees.push(anneau(statuts, cles.map(c => LIBELLES[c]), cles.map(c => stats.stagesParStatut[c]), cles.map(c => couleurs[c])));
  }
  if (entreprises.isConnected) {
    crees.push(new Chart(entreprises, {
      type: "bar",
      data: { labels: Object.keys(stats.stagesParEntreprise),
        datasets: [{ label: "Stages", data: Object.values(stats.stagesParEntreprise),
          backgroundColor: "#A78BFA", hoverBackgroundColor: "#7C3AED", borderRadius: 8, maxBarThickness: 46 }] },
      options: { maintainAspectRatio: false, plugins: { legend: { display: false } },
        scales: { y: { beginAtZero: true, ticks: { precision: 0 }, grid: { color: "#F1EEF9" } }, x: { grid: { display: false } } } }
    }));
  }
  crees.push(new Chart(jauge, {
    type: "doughnut",
    data: { datasets: [{ data: [stats.avancementMoyen, 100 - stats.avancementMoyen],
      backgroundColor: ["#7C3AED", "#EDE9FE"], borderWidth: 0 }] },
    options: { rotation: -90, circumference: 180, cutout: "78%", maintainAspectRatio: false,
      plugins: { legend: { display: false }, tooltip: { enabled: false } } }
  }));
  if (encadrement.isConnected) {
    crees.push(anneau(encadrement, ["Avec encadrant", "Sans encadrant"],
      [stats.totalEtudiants - stats.etudiantsSansEncadrant, stats.etudiantsSansEncadrant], ["#10B981", "#F43F5E"]));
  }
  return crees;
}

const PAGES_ADMIN = [
  { cle: "tableau", titre: "Tableau de bord", icone: "speedometer2", vue: vueTableauAdmin },
  { cle: "etudiants", titre: "Étudiants", icone: "people", vue: vueEtudiantsAdmin },
  { cle: "enseignants", titre: "Enseignants", icone: "person-badge", vue: vueEnseignantsAdmin },
  { cle: "entreprises", titre: "Entreprises", icone: "building", vue: vueEntreprisesAdmin },
  { cle: "stages", titre: "Stages", icone: "briefcase", vue: vueStagesAdmin }
];
