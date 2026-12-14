package tn.iit.gestionstages.exception;

/**
 * Ressource introuvable. Traduite en HTTP 404 (REST) ou en page d'erreur (MVC).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String ressource, Object id) {
        super(ressource + " introuvable (id = " + id + ")");
    }
}
