package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Declaration d'avancement par l'etudiant. etapeId est optionnel. */
public record AvancementRequest(
        @NotBlank @Size(max = 2000) String description,
        @Min(0) @Max(100) int pourcentage,
        Long etapeId
) {
}
