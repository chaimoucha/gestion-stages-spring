package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.domain.enums.TypeObservation;

public record ObservationRequest(
        @NotBlank @Size(max = 2000) String contenu,
        @NotNull TypeObservation type
) {
}
