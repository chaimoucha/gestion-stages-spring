package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Creation / modification d'un stage. La coherence des dates est verifiee par le service. */
public record StageRequest(
        @NotBlank @Size(max = 200) String sujet,
        @Size(max = 2000) String description,
        @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
        @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
        @Size(max = 120) String tuteurEntreprise,
        @NotNull Long etudiantId,
        @NotNull Long entrepriseId
) {
}
