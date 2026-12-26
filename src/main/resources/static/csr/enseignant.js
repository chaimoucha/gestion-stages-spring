"use strict";

/* Espace enseignant : memes pages que la version Thymeleaf, via l'API REST. */

const dateHeure = iso => date(iso) + " " + iso.slice(11, 16);

const lienSuivi = (stageId, onglet) => "#suivi/" + stageId + (onglet ? "/" + onglet : "");

/* Dessin des graphiques, lance par app.js une fois la vue affichee. */
let graphiques = [];

function donneesEnseignant(id) {
  const base = "/api/enseignants/" + id;
  return Promise.all([api("GET", base), api("GET", base + "/etudiants"),
    api("GET", base + "/stages"), api("GET", base + "/reunions/prochaines")]);
}

/* ---------- Tableau de bord ---------- */

async function vueTableauDeBord(moi) {
  const [enseignant, etudiants, stages, reunions] = await donneesEnseignant(moi.id);
  const etapesParStage = await Promise.all(stages.map(s => api("GET", "/api/stages/" + s.id + "/etapes")));

  const parStatutEtape = { A_FAIRE: 0, SOUMISE: 0, VALIDEE: 0, REJETEE: 0 };
  const aValider = [];
  stages.forEach((s, i) => etapesParStage[i].forEach(e => {
    parStatutEtape[e.statut]++;
    if (e.statut === "SOUMISE") {
      aValider.push({ stage: s, titre: e.titre });
    }
  }));
  const totalEtapes = Object.values(parStatutEtape).reduce((a, b) => a + b, 0);
  const moyenne = stages.length
    ? stages.reduce((somme, s) => somme + s.pourcentageAvancement, 0) / stages.length : 0;
  const parStatutStage = {};
  stages.forEach(s => parStatutStage[s.statut] = (parStatutStage[s.statut] || 0) + 1);

  const kpi = (nomIcone, valeur, libelle, lien, alerte) => {
    const boite = el("div", { class: "kpi" },
      el("div", { class: "icone" + (alerte ? " icone-alerte" : "") }, icone(nomIcone)),
      el("div", null, el("div", { class: "valeur" }, String(valeur)), el("div", { class: "libelle" }, libelle)));
    return el("div", { class: "col-sm-6 col-xl-3" },
      lien ? el("a", { href: lien, class: "text-decoration-none text-reset" }, boite) : boite);
  };
  const legende = compte => el("div", { class: "legende" }, Object.entries(compte).map(([statut, n]) =>
    el("div", { class: "legende-ligne" }, el("span", { class: "pastille p-" + statut }), badge(statut),
      el("span", { class: "fw-semibold" }, String(n)))));
  const colonne = (largeur, contenu) => {
    contenu.classList.add("h-100");
    return el("div", { class: "col-lg-" + largeur }, contenu);
  };
  const vide = texte => el("p", { class: "vide-graphique" }, icone("inbox"), " " + texte);

  const barres = el("canvas");
  const jauge = el("canvas");
  const anneau = el("canvas");
  const prochaine = reunions[0];

  graphiques.push(() => dessiner(barres, stages, jauge, moyenne, anneau, parStatutEtape));

  return [
    entete("speedometer2", "Espace de " + enseignant.prenom + " " + enseignant.nom,
      enseignant.grade || "Enseignant encadrant"),
    el("div", { class: "row g-3 mb-4" },
      kpi("people", etudiants.length, "Étudiants encadrés", "#etudiants"),
      kpi("briefcase", stages.length, "Stages suivis", "#stages"),
      kpi("calendar-event", reunions.length, "Réunions à venir", "#reunions"),
      kpi("hourglass-split", aValider.length, "Étapes à valider", null, true)),
    el("div", { class: "row g-4" },
      colonne(5, carte("À traiter", "bell",
        el("h3", { class: "sous-carte" }, "Étapes soumises à valider"),
        aValider.map(a => el("div", { class: "ligne-tache" },
          el("span", { class: "pastille p-SOUMISE" }),
          el("span", null, el("span", { class: "fw-semibold" }, a.stage.etudiantNomComplet), " : " + a.titre),
          el("a", { href: lienSuivi(a.stage.id, "etapes"), class: "btn btn-sm btn-success ms-auto" },
            icone("check2-square"), " Valider"))),
        aValider.length ? null : el("p", { class: "text-secondary small mb-0" }, "Aucune étape en attente."),
        el("h3", { class: "sous-carte" }, "Prochaine réunion"),
        prochaine
          ? el("div", { class: "ligne-tache" },
              el("span", { class: "pastille p-EN_COURS" }),
              el("span", null, el("span", { class: "fw-semibold" }, dateHeure(prochaine.dateHeure)),
                " avec " + prochaine.etudiantNomComplet + " (" + (prochaine.lieu || "lieu non précisé") + ")"),
              el("a", { href: lienSuivi(prochaine.stageId, "reunions"), class: "btn btn-sm btn-outline-primary ms-auto" }, "Ouvrir"))
          : el("p", { class: "text-secondary small mb-0" }, "Aucune réunion prévue."))),
      colonne(7, carte("Avancement par étudiant", "bar-chart",
        stages.length
          ? el("div", { class: "graphique graphique-barres", style: "height:" + (stages.length * 56 + 70) + "px" }, barres)
          : vide("Aucun stage")))),
    el("div", { class: "row g-4 mt-0" },
      colonne(6, carte("Avancement moyen", "speedometer",
        el("div", { class: "graphique graphique-jauge" }, jauge,
          el("div", { class: "centre-jauge" },
            el("div", { class: "valeur" }, moyenne.toFixed(1).replace(".", ",") + " %"),
            el("div", { class: "libelle" }, "de vos stages"))),
        legende(parStatutStage))),
      colonne(6, carte("Étapes de progression", "pie-chart",
        totalEtapes
          ? [el("div", { class: "graphique graphique-anneau" }, anneau,
              el("div", { class: "centre-anneau" },
                el("div", { class: "valeur" }, String(totalEtapes)),
                el("div", { class: "libelle" }, "étapes"))),
             legende(parStatutEtape)]
          : vide("Aucune étape"))))
  ];
}

/* Memes graphiques que js/enseignant-tableau.js (Chart.js). Renvoie les graphiques crees. */
function dessiner(barres, stages, jauge, moyenne, anneau, parStatutEtape) {
  if (typeof Chart === "undefined") {
    return [];
  }
  Chart.defaults.font.family = getComputedStyle(document.body).fontFamily;
  Chart.defaults.color = "#6B6680";
  const crees = [];
  if (barres.isConnected) {
    crees.push(new Chart(barres, {
      type: "bar",
      data: { labels: stages.map(s => s.etudiantNomComplet),
        datasets: [{ label: "Avancement", data: stages.map(s => s.pourcentageAvancement),
          backgroundColor: "#A78BFA", hoverBackgroundColor: "#7C3AED", borderRadius: 8, maxBarThickness: 34 }] },
      options: { indexAxis: "y", maintainAspectRatio: false,
        plugins: { legend: { display: false }, tooltip: { callbacks: { label: c => " " + c.parsed.x + " %" } } },
        scales: { x: { min: 0, max: 100, ticks: { callback: v => v + " %" }, grid: { color: "#F1EEF9" } },
          y: { grid: { display: false } } } }
    }));
  }
  crees.push(new Chart(jauge, {
    type: "doughnut",
    data: { datasets: [{ data: [moyenne, 100 - moyenne], backgroundColor: ["#7C3AED", "#EDE9FE"], borderWidth: 0 }] },
    options: { rotation: -90, circumference: 180, cutout: "78%", maintainAspectRatio: false,
      plugins: { legend: { display: false }, tooltip: { enabled: false } } }
  }));
  if (anneau.isConnected) {
    const couleurs = { A_FAIRE: "#B4AFC4", SOUMISE: "#F59E0B", VALIDEE: "#10B981", REJETEE: "#F43F5E" };
    crees.push(new Chart(anneau, {
      type: "doughnut",
      data: { labels: Object.keys(parStatutEtape).map(c => LIBELLES[c]),
        datasets: [{ data: Object.values(parStatutEtape), backgroundColor: Object.keys(parStatutEtape).map(c => couleurs[c]),
          borderColor: "#FFFFFF", borderWidth: 3 }] },
      options: { cutout: "72%", maintainAspectRatio: false, plugins: { legend: { display: false } } }
    }));
  }
  return crees;
}

/* ---------- Listes ---------- */

async function vueEtudiants(moi) {
  const etudiants = await api("GET", "/api/enseignants/" + moi.id + "/etudiants");
  return [
    entete("people", "Mes étudiants", etudiants.length + " étudiant(s) dont vous êtes l'encadrant"),
    el("div", { class: "carte" },
      tableau(["Matricule", "Nom", "E-mail", "Filière", "Stage", ""],
        etudiants.map(e => [e.matricule, el("span", { class: "fw-medium" }, e.prenom + " " + e.nom), e.email, e.filiere || "-",
          e.stageId ? el("span", { class: "badge-statut s-EN_COURS" }, "Oui")
            : el("span", { class: "badge-statut s-TERMINE" }, "Pas encore"),
          e.stageId && el("a", { href: lienSuivi(e.stageId), class: "btn btn-sm btn-primary" },
            icone("clipboard-check"), " Suivre")]),
        "Aucun étudiant affecté"))
  ];
}

async function vueStages(moi) {
  const stages = await api("GET", "/api/enseignants/" + moi.id + "/stages");
  const detail = (nomIcone, texte) => el("span", null, icone(nomIcone), " " + texte);
  return [
    entete("briefcase", "Stages suivis", stages.length + " stage(s) que vous encadrez"),
    el("div", { class: "liste-stages" },
      stages.map(s => el("div", { class: "carte carte-stage" },
        el("div", { class: "row g-4 align-items-center" },
          el("div", { class: "col-lg-7" },
            el("div", { class: "d-flex align-items-center gap-2 mb-2" },
              el("span", { class: "avatar-petit" }, s.etudiantNomComplet.charAt(0)),
              el("span", { class: "fw-semibold fs-5" }, s.etudiantNomComplet), badge(s.statut)),
            el("div", { class: "sujet" }, s.sujet),
            el("div", { class: "details" },
              detail("building", s.entrepriseNom),
              detail("calendar3", date(s.dateDebut) + " → " + date(s.dateFin)),
              s.tuteurEntreprise && detail("person", "Tuteur : " + s.tuteurEntreprise))),
          el("div", { class: "col-lg-5" },
            barre(s.pourcentageAvancement),
            el("a", { href: lienSuivi(s.id), class: "btn btn-primary w-100 mt-3" },
              icone("clipboard-check"), " Suivre le stage"))))),
      stages.length ? null : el("div", { class: "carte vide-graphique" }, icone("inbox"), " Aucun stage"))
  ];
}

async function vueReunions(moi) {
  const reunions = await api("GET", "/api/enseignants/" + moi.id + "/reunions/prochaines");
  return [
    entete("calendar-event", "Prochaines réunions", reunions.length + " réunion(s) planifiée(s)"),
    el("div", { class: "carte" },
      reunions.map(r => el("div", { class: "ligne-agenda" },
        el("div", { class: "date-agenda" },
          el("div", { class: "jour" }, r.dateHeure.slice(8, 10)),
          el("div", { class: "mois" }, r.dateHeure.slice(5, 7) + "/" + r.dateHeure.slice(0, 4))),
        el("div", { class: "flex-grow-1" },
          el("div", { class: "fw-semibold" }, r.etudiantNomComplet),
          el("div", { class: "text-secondary small" }, icone("clock"), " " + r.dateHeure.slice(11, 16),
            el("span", { class: "ms-3" }, icone("geo-alt"), " " + (r.lieu || "Lieu non précisé"))),
          r.ordreDuJour && el("div", { class: "small mt-1" }, r.ordreDuJour)),
        el("a", { href: lienSuivi(r.stageId, "reunions"), class: "btn btn-sm btn-outline-primary" },
          icone("box-arrow-in-right"), " Ouvrir"))),
      reunions.length ? null : el("p", { class: "vide-graphique" }, icone("calendar-x"), " Aucune réunion prévue"))
  ];
}

/* ---------- Page de suivi d'un stage ---------- */

function barre(pourcentage) {
  return el("div", null,
    el("div", { class: "d-flex justify-content-between small mb-1" },
      el("span", { class: "text-secondary" }, "Avancement"),
      el("span", { class: "fw-semibold" }, pourcentage + " %")),
    el("div", { class: "progress" }, el("div", { class: "progress-bar", style: "width:" + pourcentage + "%" })));
}

/* Bouton qui montre ou cache un formulaire. */
function depliable(texte, nomIcone, contenu) {
  const zone = el("div", { class: "zone-ajout" }, contenu);
  zone.hidden = true;
  return [el("button", { type: "button", class: "btn btn-outline-primary btn-sm mt-3",
    onclick: () => zone.hidden = !zone.hidden }, icone(nomIcone), " " + texte), zone];
}

function saisie(balise, attributs, valeur) {
  const controle = el(balise, { class: "form-control form-control-sm mb-2", ...attributs });
  if (valeur) {
    controle.value = valeur;
  }
  return controle;
}

/* Formulaire : envoie l'action puis recharge la page de suivi. */
function formulaireAction(texte, champs, action, succes) {
  return el("form", { onsubmit: evenement => {
      evenement.preventDefault();
      agir(action, succes);
    } },
    champs,
    el("button", { type: "submit", class: "btn btn-sm btn-primary" }, icone("check-lg"), " " + texte));
}

function champsReunion(r) {
  const quand = saisie("input", { type: "datetime-local", required: true }, r && r.dateHeure.slice(0, 16));
  const lieu = saisie("input", { maxlength: 200, placeholder: "Bureau, en ligne…" }, r && r.lieu);
  const ordre = saisie("input", { maxlength: 1000 }, r && r.ordreDuJour);
  return {
    champs: [el("label", { class: "form-label small" }, "Date et heure *"), quand,
      el("label", { class: "form-label small" }, "Lieu"), lieu,
      el("label", { class: "form-label small" }, "Ordre du jour"), ordre],
    corps: () => ({ dateHeure: quand.value, lieu: lieu.value, ordreDuJour: ordre.value })
  };
}

function ongletEtapes(moi, stage, etapes) {
  const decision = e => {
    const commentaire = el("input", { class: "form-control form-control-sm", placeholder: "Commentaire", maxlength: 1000 });
    const envoyer = validee => agir(
      () => api("POST", "/api/etapes/" + e.id + "/validation?enseignantId=" + moi.id,
        { validee, commentaire: commentaire.value }),
      validee ? "Étape validée" : "Étape rejetée");
    return el("div", { class: "d-flex gap-1" }, commentaire,
      el("button", { type: "button", class: "btn btn-sm btn-success", title: "Valider", onclick: () => envoyer(true) }, icone("check-lg")),
      el("button", { type: "button", class: "btn btn-sm btn-outline-danger", title: "Rejeter", onclick: () => envoyer(false) }, icone("x-lg")));
  };

  const ordre = saisie("input", { type: "number", min: 1, required: true, placeholder: "Ordre *" });
  const titre = saisie("input", { required: true, maxlength: 150, placeholder: "Titre *" });
  const echeance = saisie("input", { type: "date", min: stage.dateDebut, max: stage.dateFin });
  const description = saisie("input", { maxlength: 1000, placeholder: "Description (facultatif)" });

  return [
    tableau(["Ordre", "Titre", "Échéance", "Statut", "Commentaire", "Action"],
      etapes.map(e => [e.ordre, el("span", { class: "fw-medium" }, e.titre), date(e.dateEcheance), badge(e.statut),
        e.commentaireValidation || "-", e.statut === "SOUMISE" && decision(e)]),
      "Aucune étape"),
    depliable("Nouvelle étape", "plus-lg",
      formulaireAction("Créer l'étape", [ordre, titre, echeance, description],
        () => api("POST", "/api/stages/" + stage.id + "/etapes", {
          titre: titre.value, description: description.value, ordre: Number(ordre.value),
          dateEcheance: echeance.value || null
        }), "Étape créée"))
  ];
}

function ongletReunions(moi, stage, reunions) {
  const acteur = "?enseignantId=" + moi.id;
  const actions = r => {
    if (r.statut !== "PLANIFIEE") {
      return null;
    }
    const compteRendu = saisie("textarea", { rows: 2, required: true, maxlength: 3000, placeholder: "Compte rendu" });
    const modification = champsReunion(r);
    return el("div", { style: "min-width:230px" },
      formulaireAction("Enregistrer", compteRendu,
        () => api("PATCH", "/api/reunions/" + r.id + "/compte-rendu" + acteur, { compteRendu: compteRendu.value }),
        "Compte rendu enregistré"),
      el("button", { type: "button", class: "btn btn-sm btn-outline-danger mt-1", onclick: () => {
        if (confirm("Annuler cette réunion ?")) {
          agir(() => api("PATCH", "/api/reunions/" + r.id + "/annulation" + acteur), "Réunion annulée");
        }
      } }, icone("x-circle"), " Annuler la réunion"),
      depliable("Modifier", "pencil",
        formulaireAction("Enregistrer les modifications", modification.champs,
          () => api("PUT", "/api/reunions/" + r.id + acteur, modification.corps()), "Réunion modifiée")));
  };
  const nouvelle = champsReunion();
  return [
    tableau(["Date", "Lieu", "Ordre du jour", "Statut", "Compte rendu", "Actions"],
      reunions.map(r => [dateHeure(r.dateHeure), r.lieu || "-", r.ordreDuJour || "-", badge(r.statut),
        r.compteRendu || "-", actions(r)]),
      "Aucune réunion"),
    depliable("Planifier une réunion", "calendar-plus",
      formulaireAction("Planifier", nouvelle.champs,
        () => api("POST", "/api/stages/" + stage.id + "/reunions" + acteur, nouvelle.corps()), "Réunion planifiée"))
  ];
}

function ongletObservations(moi, stage, observations) {
  const type = el("select", { class: "form-select form-select-sm mb-2" },
    el("option", { value: "OBSERVATION" }, "Observation"),
    el("option", { value: "RECOMMANDATION" }, "Recommandation"));
  const contenu = saisie("textarea", { rows: 2, required: true, maxlength: 2000, placeholder: "Votre observation…" });
  return [
    tableau(["Date", "Type", "Contenu", "Auteur"],
      observations.map(o => [date(o.dateCreation), badge(o.type), o.contenu, o.auteurNomComplet]),
      "Aucune observation"),
    depliable("Ajouter une observation", "plus-lg",
      formulaireAction("Ajouter", [type, contenu],
        () => api("POST", "/api/stages/" + stage.id + "/observations?enseignantId=" + moi.id,
          { contenu: contenu.value, type: type.value }), "Observation ajoutée"))
  ];
}

function ongletAvancements(avancements) {
  return tableau(["Date", "Description", "%", "Étape"],
    avancements.map(a => [date(a.dateDeclaration), a.description,
      el("span", { class: "badge-statut s-EN_COURS" }, a.pourcentage + " %"), a.etapeTitre || "-"]),
    "Aucun avancement");
}

function ongletLivrables(livrables) {
  return tableau(["Date", "Titre", "Lien"],
    livrables.map(l => [date(l.dateDepot),
      el("div", null, el("div", { class: "fw-medium" }, l.titre), el("div", { class: "small text-secondary" }, l.description || "")),
      // Seuls les liens http(s) sont cliquables
      /^https?:\/\//i.test(l.lien)
        ? el("a", { href: l.lien, target: "_blank", rel: "noopener noreferrer", class: "btn btn-sm btn-outline-primary" },
            icone("box-arrow-up-right"), " Ouvrir")
        : el("span", { class: "small text-danger" }, icone("shield-exclamation"), " Lien non sûr")]),
    "Aucun livrable");
}

async function vueSuivi(moi, [stageId, ongletDemande]) {
  const base = "/api/stages/" + Number(stageId);
  const stage = await api("GET", base);
  if (stage.encadrantId !== moi.id) {
    throw new Error("Vous n'êtes pas l'encadrant de ce stage");
  }
  const [etapes, reunions, observations, avancements, livrables] = await Promise.all(
    ["etapes", "reunions", "observations", "avancements", "livrables"].map(n => api("GET", base + "/" + n)));

  const onglets = [
    ["etapes", "Étapes", "list-check", etapes, () => ongletEtapes(moi, stage, etapes)],
    ["reunions", "Réunions", "calendar-event", reunions, () => ongletReunions(moi, stage, reunions)],
    ["observations", "Observations", "chat-left-text", observations, () => ongletObservations(moi, stage, observations)],
    ["avancements", "Avancements", "graph-up", avancements, () => ongletAvancements(avancements)],
    ["livrables", "Livrables", "folder2-open", livrables, () => ongletLivrables(livrables)]
  ];
  const contenu = el("div", { class: "carte onglet-contenu" });
  const boutons = new Map();
  const ouvrir = cle => {
    const choisi = onglets.find(o => o[0] === cle) || onglets[0];
    boutons.forEach((bouton, nom) => bouton.classList.toggle("active", nom === choisi[0]));
    contenu.replaceChildren(...[choisi[4]()].flat(3));
    // garde l'onglet dans l'adresse : apres une action, on revient au meme onglet
    history.replaceState(null, "", lienSuivi(stage.id, choisi[0]));
  };
  const aValider = etapes.filter(e => e.statut === "SOUMISE").length;
  const barreOnglets = el("ul", { class: "nav onglets" }, onglets.map(([cle, titre, nomIcone, liste]) => {
    const bouton = el("button", { type: "button", class: "nav-link", onclick: () => ouvrir(cle) },
      icone(nomIcone), " " + titre, el("span", { class: "compteur" }, String(liste.length)),
      cle === "etapes" && aValider ? el("span", { class: "pastille-alerte" }, String(aValider)) : null);
    boutons.set(cle, bouton);
    return el("li", { class: "nav-item" }, bouton);
  }));
  ouvrir(ongletDemande);

  const info = (libelle, valeur) => el("div", null,
    el("div", { class: "libelle" }, libelle), el("div", { class: "valeur" }, valeur));
  return [
    el("div", { class: "ariane" }, el("a", { href: "#stages" }, "Stages suivis"), icone("chevron-right"), " Suivi"),
    entete("clipboard-check", "Suivi : " + stage.etudiantNomComplet, stage.sujet, badge(stage.statut)),
    el("div", { class: "carte" }, el("div", { class: "infos" },
      info("Entreprise", stage.entrepriseNom),
      info("Tuteur", stage.tuteurEntreprise || "-"),
      info("Période", date(stage.dateDebut) + " → " + date(stage.dateFin)),
      barre(stage.pourcentageAvancement))),
    barreOnglets,
    contenu
  ];
}

const PAGES_ENSEIGNANT = [
  { cle: "tableau", titre: "Tableau de bord", icone: "speedometer2", vue: vueTableauDeBord },
  { cle: "etudiants", titre: "Mes étudiants", icone: "people", vue: vueEtudiants },
  { cle: "stages", titre: "Stages suivis", icone: "briefcase", vue: vueStages },
  { cle: "reunions", titre: "Prochaines réunions", icone: "calendar-event", vue: vueReunions },
  { cle: "suivi", titre: "Suivi du stage", cache: true, menu: "stages", vue: vueSuivi }
];
