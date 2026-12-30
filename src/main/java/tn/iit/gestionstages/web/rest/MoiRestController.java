package tn.iit.gestionstages.web.rest;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.gestionstages.config.UtilisateurConnecte;
import tn.iit.gestionstages.dto.MoiResponse;

/**
 * GET /api/moi : dit au client CSR qui est connecte.
 * La connexion est celle de la page /login (cookie de session).
 */
@RestController
@Profile("!ssr") // absent du conteneur SSR
public class MoiRestController {

    private final UtilisateurConnecte utilisateur;

    public MoiRestController(UtilisateurConnecte utilisateur) {
        this.utilisateur = utilisateur;
    }

    @GetMapping("/api/moi")
    public ResponseEntity<MoiResponse> moi(Authentication auth) {
        if (auth == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String role = auth.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .findFirst().orElse("");
        Long id = switch (role) {
            case "ETUDIANT" -> utilisateur.idEtudiant(auth.getName());
            case "ENSEIGNANT" -> utilisateur.idEnseignant(auth.getName());
            default -> null;
        };
        return ResponseEntity.ok(new MoiResponse(role, id, utilisateur.nomAffiche(auth)));
    }
}
