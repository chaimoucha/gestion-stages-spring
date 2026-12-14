package tn.iit.gestionstages.dto;

import tn.iit.gestionstages.domain.enums.StatutReunion;

import java.time.LocalDateTime;

public record ReunionResponse(
        Long id,
        LocalDateTime dateHeure,
        String lieu,
        String ordreDuJour,
        String compteRendu,
        StatutReunion statut,
        Long stageId,
        String etudiantNomComplet
) {
}
