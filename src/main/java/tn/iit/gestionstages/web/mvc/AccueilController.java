package tn.iit.gestionstages.web.mvc;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import tn.iit.gestionstages.config.UtilisateurConnecte;

/** Redirige chaque utilisateur connecté vers l'accueil de son rôle. */
@Controller
public class AccueilController {

    private final UtilisateurConnecte utilisateurConnecte;

    public AccueilController(UtilisateurConnecte utilisateurConnecte) {
        this.utilisateurConnecte = utilisateurConnecte;
    }

    @GetMapping("/")
    public String accueil(Authentication auth) {
        return "redirect:" + utilisateurConnecte.accueilPour(auth);
    }
}
