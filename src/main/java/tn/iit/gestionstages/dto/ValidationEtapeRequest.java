package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.Size;

/** Decision de l'encadrant sur une etape soumise : validee = true (VALIDEE) ou false (REJETEE). */
public record ValidationEtapeRequest(
        boolean validee,
        @Size(max = 1000) String commentaire
) {
}
