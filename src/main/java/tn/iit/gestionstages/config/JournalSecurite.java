package tn.iit.gestionstages.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Journal de sécurité (OWASP A09) : connexions réussies, échecs et accès refusés.
 * Les valeurs saisies par l'utilisateur sont nettoyées avant d'être écrites
 * (pas de retour à la ligne : on ne peut pas fabriquer de fausses lignes de journal).
 */
@Component
public class JournalSecurite {

    private static final Logger log = LoggerFactory.getLogger("SECURITE");

    private final TentativesConnexion tentatives;

    public JournalSecurite(TentativesConnexion tentatives) {
        this.tentatives = tentatives;
    }

    static String nettoyer(String valeur) {
        if (valeur == null) {
            return "-";
        }
        String propre = valeur.replaceAll("[\\r\\n\\t]", "_");
        return propre.length() > 120 ? propre.substring(0, 120) + "…" : propre;
    }

    private static String ip(Authentication auth) {
        return auth.getDetails() instanceof WebAuthenticationDetails d ? d.getRemoteAddress() : "-";
    }

    @EventListener
    public void connexionReussie(AuthenticationSuccessEvent evt) {
        Authentication auth = evt.getAuthentication();
        tentatives.succes(auth.getName());
        log.info("Connexion réussie : compte={} ip={}", nettoyer(auth.getName()), ip(auth));
    }

    @EventListener
    public void connexionEchouee(AbstractAuthenticationFailureEvent evt) {
        Authentication auth = evt.getAuthentication();
        tentatives.echec(auth.getName());
        log.warn("Échec de connexion : compte={} ip={} motif={}",
                nettoyer(auth.getName()), ip(auth), evt.getException().getClass().getSimpleName());
    }

    /** Appelé par SecurityConfig quand un utilisateur connecté ouvre une page interdite. */
    public void accesRefuse(HttpServletRequest req) {
        String compte = req.getUserPrincipal() != null ? req.getUserPrincipal().getName() : "anonyme";
        log.warn("Accès refusé : compte={} ip={} url={} {}",
                nettoyer(compte), req.getRemoteAddr(), req.getMethod(), nettoyer(req.getRequestURI()));
    }
}
