package tn.iit.gestionstages.service;

import tn.iit.gestionstages.dto.EnseignantRequest;
import tn.iit.gestionstages.dto.EnseignantResponse;
import tn.iit.gestionstages.dto.EtudiantResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;

import java.util.List;

/**
 * Gestion des enseignants (administrateur) et consultation des etudiants affectes (enseignant).
 */
public interface EnseignantService {

    List<EnseignantResponse> findAll();

    /** @throws ResourceNotFoundException si l'id n'existe pas */
    EnseignantResponse findById(Long id);

    /** @throws BusinessException si l'email existe deja */
    EnseignantResponse create(EnseignantRequest request);

    /**
     * @throws ResourceNotFoundException si l'id n'existe pas
     * @throws BusinessException si l'email appartient a un autre enseignant
     */
    EnseignantResponse update(Long id, EnseignantRequest request);

    /**
     * @throws ResourceNotFoundException si l'id n'existe pas
     * @throws BusinessException si l'enseignant encadre encore des etudiants
     */
    void delete(Long id);

    /**
     * Etudiants affectes a cet enseignant.
     * @throws ResourceNotFoundException si l'enseignant n'existe pas
     */
    List<EtudiantResponse> findEtudiantsAffectes(Long enseignantId);
}
