package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotNull;

/** Affectation d'un enseignant encadrant a un etudiant. */
public record AffectationRequest(
        @NotNull Long enseignantId
) {
}
