package tn.iit.gestionstages.dto;

import tn.iit.gestionstages.domain.enums.StatutStage;

import java.time.LocalDate;

/**
 * Stage renvoye aux vues et a l'API.
 * pourcentageAvancement = dernier pourcentage declare par l'etudiant (0 si aucune declaration).
 */
public record StageResponse(
        Long id,
        String sujet,
        String description,
        LocalDate dateDebut,
        LocalDate dateFin,
        String tuteurEntreprise,
        StatutStage statut,
        Long etudiantId,
        String etudiantNomComplet,
        Long entrepriseId,
        String entrepriseNom,
        Long encadrantId,
        String encadrantNomComplet,
        int pourcentageAvancement
) {
}
