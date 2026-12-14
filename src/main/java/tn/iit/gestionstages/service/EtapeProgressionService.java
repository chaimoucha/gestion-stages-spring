package tn.iit.gestionstages.service;

import tn.iit.gestionstages.dto.EtapeRequest;
import tn.iit.gestionstages.dto.EtapeResponse;
import tn.iit.gestionstages.dto.ValidationEtapeRequest;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;

import java.util.List;

/**
 * Etapes de progression d'un stage.
 * Cycle de vie : A_FAIRE -> SOUMISE (etudiant) -> VALIDEE | REJETEE (encadrant) ; REJETEE -> SOUMISE.
 *
 * Les parametres enseignantId / etudiantId identifient l'acteur ; le service verifie qu'il
 * est bien l'encadrant / l'etudiant du stage. (Avec Spring Security, ils viendront de l'utilisateur connecte.)
 */
public interface EtapeProgressionService {

    /** Etapes triees par ordre. @throws ResourceNotFoundException si le stage n'existe pas */
    List<EtapeResponse> findByStage(Long stageId);

    /** @throws ResourceNotFoundException si l'id n'existe pas */
    EtapeResponse findById(Long etapeId);

    /**
     * Ajoute une etape (encadrant ou administrateur).
     * @throws BusinessException si une etape a deja cet ordre dans le stage
     */
    EtapeResponse create(Long stageId, EtapeRequest request);

    /** @throws BusinessException si l'etape est deja VALIDEE */
    EtapeResponse update(Long etapeId, EtapeRequest request);

    /** @throws BusinessException si l'etape est deja VALIDEE */
    void delete(Long etapeId);

    /**
     * L'etudiant signale que l'etape est terminee (A_FAIRE ou REJETEE -> SOUMISE).
     * @throws BusinessException si l'etudiant n'est pas celui du stage ou si le statut ne le permet pas
     */
    EtapeResponse soumettre(Long etapeId, Long etudiantId);

    /**
     * L'encadrant valide ou rejette une etape SOUMISE.
     * @throws BusinessException si l'enseignant n'est pas l'encadrant ou si l'etape n'est pas SOUMISE
     */
    EtapeResponse valider(Long etapeId, Long enseignantId, ValidationEtapeRequest request);
}
