package tn.iit.gestionstages.exception;

/**
 * Regle metier violee (doublon, transition de statut interdite, droit insuffisant...).
 * Traduite en HTTP 409 (REST) ou en message d'erreur dans le formulaire (MVC).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
