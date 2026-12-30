package tn.iit.gestionstages.web.rest;

import org.springframework.context.annotation.Profile;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tn.iit.gestionstages.dto.ApiError;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Traduit les exceptions levees par les services en reponses HTTP JSON (format ApiError).
 * Voir CONTRAT.md, section 4.
 *
 * basePackages : ne s'applique qu'aux contrôleurs REST. Les contrôleurs MVC (web.mvc, Eya)
 * gerent leurs erreurs autrement (page error/404, message dans le formulaire).
 */
@RestControllerAdvice(basePackages = "tn.iit.gestionstages.web.rest")
@Profile("!ssr") // absent du conteneur SSR
public class GlobalRestExceptionHandler {

    /** Ressource absente -> 404. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> gererIntrouvable(ResourceNotFoundException ex, HttpServletRequest requete) {
        return construire(HttpStatus.NOT_FOUND, ex.getMessage(), requete, null);
    }

    /** Regle metier violee (doublon, transition interdite, mauvais acteur...) -> 409. */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> gererRegleMetier(BusinessException ex, HttpServletRequest requete) {
        return construire(HttpStatus.CONFLICT, ex.getMessage(), requete, null);
    }

    /** @Valid a echoue sur le corps JSON -> 400, avec le detail champ par champ. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> gererValidation(MethodArgumentNotValidException ex, HttpServletRequest requete) {
        Map<String, String> erreursChamps = new LinkedHashMap<>();
        for (FieldError erreur : ex.getBindingResult().getFieldErrors()) {
            // un seul message par champ (le premier)
            erreursChamps.putIfAbsent(erreur.getField(), erreur.getDefaultMessage());
        }
        return construire(HttpStatus.BAD_REQUEST, "Donnees invalides", requete, erreursChamps);
    }

    /**
     * JSON mal forme, id non numerique dans l'URL (/api/entreprises/abc),
     * ou parametre obligatoire absent (?etudiantId= oublie) -> 400 au lieu de 500.
     */
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<ApiError> gererRequeteMalFormee(Exception ex, HttpServletRequest requete) {
        return construire(HttpStatus.BAD_REQUEST, "Requete mal formee", requete, null);
    }

    private ResponseEntity<ApiError> construire(HttpStatus statut, String message,
                                                HttpServletRequest requete, Map<String, String> erreursChamps) {
        ApiError corps = new ApiError(
                Instant.now(),
                statut.value(),
                statut.getReasonPhrase(),
                message,
                requete.getRequestURI(),
                erreursChamps
        );
        return ResponseEntity.status(statut).body(corps);
    }
}
