package tn.iit.gestionstages.service;

import tn.iit.gestionstages.domain.enums.StatutStage;
import tn.iit.gestionstages.dto.StageRequest;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.dto.StatistiquesResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;

import java.util.List;

/** Gestion et consultation des stages. */
public interface StageService {

    /** Tous les stages, filtre optionnel par statut (null = tous). */
    List<StageResponse> findAll(StatutStage statut);

    /** @throws ResourceNotFoundException si l'id n'existe pas */
    StageResponse findById(Long id);

    /**
     * Cree un stage au statut EN_ATTENTE.
     * @throws ResourceNotFoundException si l'etudiant ou l'entreprise n'existe pas
     * @throws BusinessException si l'etudiant a deja un stage ou si dateFin <= dateDebut
     */
    StageResponse create(StageRequest request);

    /**
     * @throws ResourceNotFoundException si le stage, l'etudiant ou l'entreprise n'existe pas
     * @throws BusinessException si dateFin <= dateDebut, ou si l'etudiant cible a deja un autre stage
     */
    StageResponse update(Long id, StageRequest request);

    /** @throws ResourceNotFoundException si l'id n'existe pas */
    void delete(Long id);

    /**
     * Stage de l'etudiant (vue etudiant).
     * @throws ResourceNotFoundException si l'etudiant n'a pas de stage
     */
    StageResponse findByEtudiant(Long etudiantId);

    /** Stages des etudiants encadres par cet enseignant (vue enseignant). */
    List<StageResponse> findByEncadrant(Long enseignantId);

    List<StageResponse> findByEntreprise(Long entrepriseId);

    /**
     * Transitions autorisees :
     * EN_ATTENTE -> EN_COURS | ANNULE ; EN_COURS -> TERMINE | ANNULE ; TERMINE -> VALIDE.
     * @throws ResourceNotFoundException si l'id n'existe pas
     * @throws BusinessException si la transition est interdite
     */
    StageResponse changerStatut(Long id, StatutStage nouveauStatut);

    /** Statistiques pour le tableau de bord administrateur. */
    StatistiquesResponse getStatistiques();
}
