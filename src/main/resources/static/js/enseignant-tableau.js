// Graphiques du tableau de bord de l'enseignant (Chart.js).
// Les données sont lues dans #donnees-enseignant : aucun script dans la page HTML (CSP).
(() => {
  const donnees = document.getElementById("donnees-enseignant");
  if (!donnees || typeof Chart === "undefined") {
    return;
  }
  const lire = (selecteur) => {
    const cles = [], valeurs = [];
    donnees.querySelectorAll(selecteur).forEach(e => {
      cles.push(e.dataset.cle);
      valeurs.push(Number(e.dataset.valeur));
    });
    return { cles, valeurs };
  };

  Chart.defaults.font.family = getComputedStyle(document.body).fontFamily;
  Chart.defaults.color = "#6B6680";

  // 1. Avancement par étudiant (barres horizontales de 0 à 100 %)
  const elBarres = document.getElementById("graphAvancementEtudiants");
  if (elBarres) {
    const s = lire(".d-stage");
    new Chart(elBarres, {
      type: "bar",
      data: { labels: s.cles,
              datasets: [{ label: "Avancement", data: s.valeurs, backgroundColor: "#A78BFA",
                           hoverBackgroundColor: "#7C3AED", borderRadius: 8, maxBarThickness: 34 }] },
      options: { indexAxis: "y", maintainAspectRatio: false,
                 plugins: { legend: { display: false },
                            tooltip: { callbacks: { label: c => " " + c.parsed.x + " %" } } },
                 scales: { x: { min: 0, max: 100, ticks: { callback: v => v + " %" },
                                grid: { color: "#F1EEF9" } },
                           y: { grid: { display: false } } } }
    });
  }

  // 2. Avancement moyen (demi-anneau)
  const elJauge = document.getElementById("graphAvancement");
  if (elJauge) {
    const moyenne = Number(donnees.dataset.avancement) || 0;
    new Chart(elJauge, {
      type: "doughnut",
      data: { datasets: [{ data: [moyenne, 100 - moyenne],
                           backgroundColor: ["#7C3AED", "#EDE9FE"], borderWidth: 0 }] },
      options: { rotation: -90, circumference: 180, cutout: "78%", maintainAspectRatio: false,
                 plugins: { legend: { display: false }, tooltip: { enabled: false } } }
    });
  }

  // 3. Étapes par statut (anneau)
  const elEtapes = document.getElementById("graphEtapes");
  if (elEtapes) {
    const e = lire(".d-etape");
    const libelles = { A_FAIRE: "À faire", SOUMISE: "Soumise", VALIDEE: "Validée", REJETEE: "Rejetée" };
    const couleurs = { A_FAIRE: "#B4AFC4", SOUMISE: "#F59E0B", VALIDEE: "#10B981", REJETEE: "#F43F5E" };
    new Chart(elEtapes, {
      type: "doughnut",
      data: { labels: e.cles.map(c => libelles[c] || c),
              datasets: [{ data: e.valeurs, backgroundColor: e.cles.map(c => couleurs[c]),
                           borderColor: "#FFFFFF", borderWidth: 3 }] },
      options: { cutout: "72%", maintainAspectRatio: false, plugins: { legend: { display: false } } }
    });
  }
})();
