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

  // Onglet actif de l'espace étudiant
  document.querySelectorAll(".nav-pills .nav-link").forEach(onglet => {
    if (new URL(onglet.href).pathname === chemin) {
      onglet.classList.add("active");
    }
  });
});

// Confirmation avant les actions sensibles (formulaires avec data-confirm)
document.addEventListener("submit", (evenement) => {
  const formulaire = evenement.target;
  if (formulaire.dataset.confirm && !window.confirm(formulaire.dataset.confirm)) {
    evenement.preventDefault();
  }
});
