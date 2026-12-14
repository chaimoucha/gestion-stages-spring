package tn.iit.gestionstages.service;

import tn.iit.gestionstages.dto.CompteRenduRequest;
import tn.iit.gestionstages.dto.ReunionRequest;
import tn.iit.gestionstages.dto.ReunionResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;

import java.util.List;

/**
 * Reunions de suivi (acteur : enseignant encadrant ; lecture aussi par l'etudiant).
 * Chaque methode d'ecriture verifie que enseignantId est l'encadrant de l'etudiant du stage
 * (sinon BusinessException).
 */
public interface ReunionSuiviService {

    /** Reunions du stage, plus recentes d'abord. @throws ResourceNotFoundException si le stage n'existe pas */
    List<ReunionResponse> findByStage(Long stageId);

    /** Reunions a venir pour tous les etudiants de l'enseignant, plus proches d'abord. */
    List<ReunionResponse> findProchainesParEnseignant(Long enseignantId);

    /** @throws ResourceNotFoundException si l'id n'existe pas */
    ReunionResponse findById(Long reunionId);

    /** Cree une reunion au statut PLANIFIEE. */
    ReunionResponse planifier(Long stageId, Long enseignantId, ReunionRequest request);

    /** @throws BusinessException si la reunion n'est pas PLANIFIEE */
    ReunionResponse update(Long reunionId, Long enseignantId, ReunionRequest request);

    /** Enregistre le compte rendu et passe la reunion a EFFECTUEE. */
    ReunionResponse enregistrerCompteRendu(Long reunionId, Long enseignantId, CompteRenduRequest request);

    /** @throws BusinessException si la reunion est deja EFFECTUEE */
    ReunionResponse annuler(Long reunionId, Long enseignantId);

    void delete(Long reunionId, Long enseignantId);
}
