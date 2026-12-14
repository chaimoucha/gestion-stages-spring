package tn.iit.gestionstages.dto;

import java.time.LocalDateTime;

public record LivrableResponse(
        Long id,
        String titre,
        String description,
        String lien,
        LocalDateTime dateDepot,
        Long stageId
) {
}
