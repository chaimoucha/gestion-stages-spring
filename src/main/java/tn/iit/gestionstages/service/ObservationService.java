package tn.iit.gestionstages.service;

import tn.iit.gestionstages.dto.ObservationRequest;
import tn.iit.gestionstages.dto.ObservationResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;

import java.util.List;

/** Observations et recommandations de l'encadrant (lecture par l'etudiant). */
public interface ObservationService {

    /** Plus recentes d'abord. @throws ResourceNotFoundException si le stage n'existe pas */
    List<ObservationResponse> findByStage(Long stageId);

    /**
     * La date de creation est fixee par le service.
     * @throws BusinessException si l'enseignant n'est pas l'encadrant de l'etudiant du stage
     */
    ObservationResponse ajouter(Long stageId, Long enseignantId, ObservationRequest request);

    /** @throws BusinessException si l'enseignant n'est pas l'auteur de l'observation */
    void delete(Long observationId, Long enseignantId);
}
