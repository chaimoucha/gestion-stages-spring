package tn.iit.gestionstages.service;

import tn.iit.gestionstages.dto.EtudiantRequest;
import tn.iit.gestionstages.dto.EtudiantResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;

import java.util.List;

/**
 * Gestion des etudiants (acteur : administrateur pedagogique).
 * Implemente par : Etudiant 3. Utilise par : Etudiant 1 (MVC) et Etudiant 2 (REST).
 */
public interface EtudiantService {

    List<EtudiantResponse> findAll();

    /** @throws ResourceNotFoundException si l'id n'existe pas */
    EtudiantResponse findById(Long id);

    /** @throws BusinessException si le matricule ou l'email existe deja */
    EtudiantResponse create(EtudiantRequest request);

    /**
     * @throws ResourceNotFoundException si l'id n'existe pas
     * @throws BusinessException si le nouveau matricule ou email appartient a un autre etudiant
     */
    EtudiantResponse update(Long id, EtudiantRequest request);

    /**
     * @throws ResourceNotFoundException si l'id n'existe pas
     * @throws BusinessException si l'etudiant a deja un stage
     */
    void delete(Long id);

    /**
     * Affecte (ou remplace) l'enseignant encadrant d'un etudiant.
     * @throws ResourceNotFoundException si l'etudiant ou l'enseignant n'existe pas
     */
    EtudiantResponse affecterEncadrant(Long etudiantId, Long enseignantId);

    /** @throws ResourceNotFoundException si l'etudiant n'existe pas */
    EtudiantResponse retirerEncadrant(Long etudiantId);

    /** Etudiants a qui aucun encadrant n'a encore ete affecte. */
    List<EtudiantResponse> findSansEncadrant();
}
