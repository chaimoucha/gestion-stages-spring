package tn.iit.gestionstages.config;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import tn.iit.gestionstages.dto.EnseignantResponse;
import tn.iit.gestionstages.dto.EtudiantResponse;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EtudiantService;

/**
 * Relie le compte connecté (son e-mail) à un étudiant ou un enseignant.
 * TEMPORAIRE : findAll() sera remplacé par findByEmail() quand il sera ajouté au contrat.
 */
@Component("utilisateurConnecte")
public class UtilisateurConnecte {

    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;

    public UtilisateurConnecte(EtudiantService etudiantService, EnseignantService enseignantService) {
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
    }

    public Long idEtudiant(String email) {
        return etudiantService.findAll().stream()
                .filter(e -> e.email().equalsIgnoreCase(email))
                .map(EtudiantResponse::id).findFirst().orElse(null);
    }

    public Long idEnseignant(String email) {
        return enseignantService.findAll().stream()
                .filter(e -> e.email().equalsIgnoreCase(email))
                .map(EnseignantResponse::id).findFirst().orElse(null);
    }

    private boolean aLeRole(Authentication auth, String role) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(role));
    }

    /** Vrai si l'utilisateur est un étudiant et que l'id de l'URL est le sien. */
    public boolean estEtudiant(Authentication auth, String idUrl) {
        return aLeRole(auth, "ROLE_ETUDIANT")
                && String.valueOf(idEtudiant(auth.getName())).equals(idUrl);
    }

    /** Vrai si l'utilisateur est un enseignant et que l'id de l'URL est le sien. */
    public boolean estEnseignant(Authentication auth, String idUrl) {
        return aLeRole(auth, "ROLE_ENSEIGNANT")
                && String.valueOf(idEnseignant(auth.getName())).equals(idUrl);
    }

    /** Page d'accueil selon le rôle. */
    public String accueilPour(Authentication auth) {
        if (aLeRole(auth, "ROLE_ADMIN")) {
            return "/admin";
        }
        if (aLeRole(auth, "ROLE_ENSEIGNANT")) {
            return "/enseignant/" + idEnseignant(auth.getName()) + "/etudiants";
        }
        if (aLeRole(auth, "ROLE_ETUDIANT")) {
            return "/etudiant/" + idEtudiant(auth.getName()) + "/stage";
        }
        return "/login?error";
    }
}
