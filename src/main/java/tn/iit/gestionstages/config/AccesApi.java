package tn.iit.gestionstages.config;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.EtapeProgressionService;
import tn.iit.gestionstages.service.StageService;

/**
 * Droits d'acces a l'API REST, identiques a ceux des pages SSR (protection IDOR).
 * Tout ce qui n'est pas autorise ici est refuse.
 */
@Component
public class AccesApi {

    private static final Pattern ADMINISTRATION =
            Pattern.compile("/api/(etudiants|enseignants|entreprises|stages)(/\\d+)?(/statut|/encadrant)?");
    private static final Pattern STAGE =
            Pattern.compile("/api/stages/(\\d+)(/(etapes|reunions|observations|avancements|livrables))?");
    private static final Pattern ETAPE = Pattern.compile("/api/etapes/(\\d+)");

    private final UtilisateurConnecte utilisateur;
    private final StageService stageService;
    private final EtapeProgressionService etapeService;

    public AccesApi(UtilisateurConnecte utilisateur, StageService stageService,
                    EtapeProgressionService etapeService) {
        this.utilisateur = utilisateur;
        this.stageService = stageService;
        this.etapeService = etapeService;
    }

    public boolean autorise(Authentication auth, HttpServletRequest requete) {
        String role = auth == null ? "" : auth.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .filter(a -> a.startsWith("ROLE_") && !a.equals("ROLE_ANONYMOUS"))
                .findFirst().orElse("");
        if (role.isEmpty()) {
            return false;
        }
        String methode = requete.getMethod();
        String chemin = requete.getRequestURI().substring(requete.getContextPath().length());
        boolean lecture = methode.equals("GET") || methode.equals("HEAD");
        if (lecture && chemin.equals("/api/moi")) {
            return true;
        }
        try {
            return switch (role) {
                case "ROLE_ADMIN" -> lecture || ADMINISTRATION.matcher(chemin).matches();
                case "ROLE_ENSEIGNANT" -> enseignant(utilisateur.idEnseignant(auth.getName()),
                        methode, chemin, requete.getParameter("enseignantId"));
                case "ROLE_ETUDIANT" -> etudiant(utilisateur.idEtudiant(auth.getName()),
                        methode, chemin, requete.getParameter("etudiantId"));
                default -> false;
            };
        } catch (ResourceNotFoundException | NumberFormatException e) {
            return false; // on ne revele pas si la ressource existe
        }
    }

    private boolean enseignant(Long id, String methode, String chemin, String enseignantId) {
        if (id == null) {
            return false;
        }
        boolean lecture = methode.equals("GET") || methode.equals("HEAD");
        boolean enSonNom = String.valueOf(id).equals(enseignantId);
        Matcher stage = STAGE.matcher(chemin);
        if (stage.matches()) {
            if (!encadre(id, Long.valueOf(stage.group(1)))) {
                return false;
            }
            String partie = stage.group(3);
            return lecture || methode.equals("POST") && ("etapes".equals(partie)
                    || enSonNom && ("reunions".equals(partie) || "observations".equals(partie)));
        }
        if (lecture) {
            return chemin.matches("/api/enseignants/" + id + "(/etudiants|/stages|/reunions/prochaines)?");
        }
        Matcher etape = ETAPE.matcher(chemin);
        if (etape.matches()) { // modification / suppression d'une etape
            return encadre(id, etapeService.findById(Long.valueOf(etape.group(1))).stageId());
        }
        // Le service verifie ensuite que l'enseignant est bien l'encadrant ou l'auteur
        return enSonNom && chemin.matches(
                "/api/(etapes/\\d+/validation|reunions/\\d+(/compte-rendu|/annulation)?|observations/\\d+)");
    }

    private boolean etudiant(Long id, String methode, String chemin, String etudiantId) {
        if (id == null) {
            return false;
        }
        boolean lecture = methode.equals("GET") || methode.equals("HEAD");
        boolean enSonNom = String.valueOf(id).equals(etudiantId);
        Matcher stage = STAGE.matcher(chemin);
        if (stage.matches()) {
            if (!id.equals(stageService.findById(Long.valueOf(stage.group(1))).etudiantId())) {
                return false;
            }
            String partie = stage.group(3);
            return lecture || methode.equals("POST") && enSonNom
                    && ("avancements".equals(partie) || "livrables".equals(partie));
        }
        if (lecture) {
            return chemin.matches("/api/etudiants/" + id + "(/stage)?");
        }
        // Le service verifie ensuite que l'etape ou le livrable appartient a l'etudiant
        return enSonNom && chemin.matches("/api/(etapes/\\d+/soumission|livrables/\\d+)");
    }

    private boolean encadre(Long enseignantId, Long stageId) {
        return enseignantId.equals(stageService.findById(stageId).encadrantId());
    }
}
