package tn.iit.gestionstages.service;

import tn.iit.gestionstages.dto.AvancementRequest;
import tn.iit.gestionstages.dto.AvancementResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;

import java.util.List;
import java.util.Optional;

/** Declarations d'avancement de l'etudiant (lecture par l'encadrant). */
public interface AvancementService {

    /** Plus recentes d'abord. @throws ResourceNotFoundException si le stage n'existe pas */
    List<AvancementResponse> findByStage(Long stageId);

    /** Derniere declaration, vide si aucune. */
    Optional<AvancementResponse> findDernier(Long stageId);

    /**
     * La date de declaration est fixee par le service (aujourd'hui).
     * @throws BusinessException si l'etudiant n'est pas celui du stage, si le stage n'est pas EN_COURS,
     *         ou si etapeId n'appartient pas a ce stage
     */
    AvancementResponse declarer(Long stageId, Long etudiantId, AvancementRequest request);
}
