package tn.iit.gestionstages.dto;

import tn.iit.gestionstages.domain.enums.StatutStage;

import java.util.Map;

/** Tableau de bord de l'administrateur. */
public record StatistiquesResponse(
        long totalStages,
        long totalEtudiants,
        long totalEnseignants,
        long totalEntreprises,
        Map<StatutStage, Long> stagesParStatut,
        Map<String, Long> stagesParEntreprise,
        long etudiantsSansEncadrant,
        long etudiantsSansStage,
        double avancementMoyen
) {
}
