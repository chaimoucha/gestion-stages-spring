package tn.iit.gestionstages.dto;

import tn.iit.gestionstages.domain.enums.StatutEtape;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record EtapeResponse(
        Long id,
        String titre,
        String description,
        int ordre,
        LocalDate dateEcheance,
        StatutEtape statut,
        LocalDateTime dateValidation,
        String commentaireValidation,
        Long stageId
) {
}
