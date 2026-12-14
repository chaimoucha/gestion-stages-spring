package tn.iit.gestionstages.dto;

import tn.iit.gestionstages.domain.enums.TypeObservation;

import java.time.LocalDateTime;

public record ObservationResponse(
        Long id,
        String contenu,
        TypeObservation type,
        LocalDateTime dateCreation,
        Long stageId,
        Long auteurId,
        String auteurNomComplet
) {
}
