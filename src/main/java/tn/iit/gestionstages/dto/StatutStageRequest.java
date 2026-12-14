package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotNull;
import tn.iit.gestionstages.domain.enums.StatutStage;

public record StatutStageRequest(
        @NotNull StatutStage statut
) {
}
