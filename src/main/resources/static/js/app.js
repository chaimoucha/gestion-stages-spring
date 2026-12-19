document.addEventListener("DOMContentLoaded", () => {
  const chemin = window.location.pathname;

  // Lien actif du menu latéral
  document.querySelectorAll(".sidebar a.lien").forEach(lien => {
    const prefixe = lien.dataset.prefix;
    const actif = lien.dataset.exact === "true" ? chemin === prefixe : chemin.startsWith(prefixe);
    if (actif) {
      lien.classList.add("active");
    }
  });

  // Page de suivi : garde l'onglet choisi dans l'adresse (un rafraîchissement revient au même onglet)
  document.querySelectorAll(".onglets [data-onglet]").forEach(bouton => {
    bouton.addEventListener("shown.bs.tab", () => {
      const url = new URL(window.location);
      url.searchParams.set("onglet", bouton.dataset.onglet);
      history.replaceState(null, "", url);
    });
  });

});

// Confirmation avant les actions sensibles (formulaires avec data-confirm)
document.addEventListener("submit", (evenement) => {
  const formulaire = evenement.target;
  if (formulaire.dataset.confirm && !window.confirm(formulaire.dataset.confirm)) {
    evenement.preventDefault();
  }
});
