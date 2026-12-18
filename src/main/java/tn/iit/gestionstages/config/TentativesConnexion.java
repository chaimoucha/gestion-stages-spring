package tn.iit.gestionstages.config;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/**
 * Protection contre la force brute (OWASP A07) : après {@value #ECHECS_MAX} échecs,
 * la connexion de ce compte est bloquée pendant {@link #DUREE_BLOCAGE}.
 * Les compteurs sont en mémoire : ils repartent à zéro au redémarrage de l'application.
 */
@Component
public class TentativesConnexion {

    static final int ECHECS_MAX = 5;
    static final Duration DUREE_BLOCAGE = Duration.ofMinutes(15);

    private record Etat(int echecs, Instant debloqueA) { }

    private final Map<String, Etat> etats = new ConcurrentHashMap<>();

    private static String cle(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    /** Enregistre un échec ; bloque le compte au 5e échec. */
    public void echec(String email) {
        etats.compute(cle(email), (k, e) -> {
            int n = (e == null || estExpire(e)) ? 1 : e.echecs() + 1;
            Instant blocage = n >= ECHECS_MAX ? Instant.now().plus(DUREE_BLOCAGE) : null;
            return new Etat(n, blocage);
        });
    }

    /** Connexion réussie : le compteur repart à zéro. */
    public void succes(String email) {
        etats.remove(cle(email));
    }

    /** Vrai si le compte est bloqué en ce moment. */
    public boolean estBloque(String email) {
        Etat e = etats.get(cle(email));
        if (e == null || e.debloqueA() == null) {
            return false;
        }
        if (Instant.now().isAfter(e.debloqueA())) {
            etats.remove(cle(email));
            return false;
        }
        return true;
    }

    private static boolean estExpire(Etat e) {
        return e.debloqueA() != null && Instant.now().isAfter(e.debloqueA());
    }
}
