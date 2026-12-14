package tn.iit.gestionstages.dto;

import java.time.Instant;
import java.util.Map;

/**
 * Format unique des erreurs de l'API REST (produit par le @RestControllerAdvice).
 * fieldErrors : champ -> message, rempli uniquement pour les erreurs de validation (400).
 */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
}
