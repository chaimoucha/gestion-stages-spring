// Graphiques du tableau de bord (Chart.js).
// Les données sont lues dans #donnees-graphiques : aucun script dans la page HTML (CSP).
(() => {
  const donnees = document.getElementById("donnees-graphiques");
  if (!donnees || typeof Chart === "undefined") {
    return;
  }
  const lire = (selecteur) => {
    const resultat = {};
    donnees.querySelectorAll(selecteur).forEach(e => {
      resultat[e.dataset.cle] = Number(e.dataset.valeur);
    });
    return resultat;
  };
  const statuts = lire(".d-statut");
  const entreprises = lire(".d-entreprise");
  const avancement = Number(donnees.dataset.avancement) || 0;
  const totalEtud = Number(donnees.dataset.totalEtudiants) || 0;
  const sansEncadr = Number(donnees.dataset.sansEncadrant) || 0;

  Chart.defaults.font.family = getComputedStyle(document.body).fontFamily;
  Chart.defaults.color = "#6B6680";

  const libelles = { EN_ATTENTE: "En attente", EN_COURS: "En cours", TERMINE: "Terminé",
                     VALIDE: "Validé", ANNULE: "Annulé" };
  const couleurs = { EN_ATTENTE: "#B4AFC4", EN_COURS: "#7C3AED", TERMINE: "#F59E0B",
                     VALIDE: "#10B981", ANNULE: "#F43F5E" };
  const anneau = { cutout: "72%", plugins: { legend: { display: false } },
                   maintainAspectRatio: false };

  // 1. Stages par statut
  const elStatuts = document.getElementById("graphStatuts");
  if (elStatuts) {
    const cles = Object.keys(statuts);
    new Chart(elStatuts, {
      type: "doughnut",
      data: { labels: cles.map(c => libelles[c] || c),
              datasets: [{ data: cles.map(c => statuts[c]), backgroundColor: cles.map(c => couleurs[c]),
                           borderColor: "#FFFFFF", borderWidth: 3 }] },
      options: anneau
    });
  }

  // 2. Stages par entreprise
  const elEntreprises = document.getElementById("graphEntreprises");
  if (elEntreprises) {
    new Chart(elEntreprises, {
      type: "bar",
      data: { labels: Object.keys(entreprises),
              datasets: [{ label: "Stages", data: Object.values(entreprises),
                           backgroundColor: "#A78BFA", hoverBackgroundColor: "#7C3AED",
                           borderRadius: 8, maxBarThickness: 46 }] },
      options: { maintainAspectRatio: false, plugins: { legend: { display: false } },
                 scales: { y: { beginAtZero: true, ticks: { precision: 0 }, grid: { color: "#F1EEF9" } },
                           x: { grid: { display: false } } } }
    });
  }

  // 3. Avancement moyen (demi-anneau)
  const elAvancement = document.getElementById("graphAvancement");
  if (elAvancement) {
    new Chart(elAvancement, {
      type: "doughnut",
      data: { datasets: [{ data: [avancement, 100 - avancement],
                           backgroundColor: ["#7C3AED", "#EDE9FE"], borderWidth: 0 }] },
      options: { rotation: -90, circumference: 180, cutout: "78%", maintainAspectRatio: false,
                 plugins: { legend: { display: false }, tooltip: { enabled: false } } }
    });
  }

  // 4. Encadrement des étudiants
  const elEncadrement = document.getElementById("graphEncadrement");
  if (elEncadrement) {
    new Chart(elEncadrement, {
      type: "doughnut",
      data: { labels: ["Avec encadrant", "Sans encadrant"],
              datasets: [{ data: [totalEtud - sansEncadr, sansEncadr],
                           backgroundColor: ["#10B981", "#F43F5E"], borderColor: "#FFFFFF", borderWidth: 3 }] },
      options: anneau
    });
  }
})();
