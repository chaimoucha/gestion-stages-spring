package tn.iit.gestionstages.dto;

import java.time.LocalDate;

public record AvancementResponse(
        Long id,
        LocalDate dateDeclaration,
        String description,
        int pourcentage,
        Long stageId,
        Long etapeId,
        String etapeTitre
) {
}
