package tn.iit.gestionstages.service;

import tn.iit.gestionstages.dto.EntrepriseRequest;
import tn.iit.gestionstages.dto.EntrepriseResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;

import java.util.List;

/** Gestion des entreprises d'accueil (administrateur). */
public interface EntrepriseService {

    List<EntrepriseResponse> findAll();

    /** Recherche par nom (contient, insensible a la casse). nom vide ou null = toutes. */
    List<EntrepriseResponse> search(String nom);

    /** @throws ResourceNotFoundException si l'id n'existe pas */
    EntrepriseResponse findById(Long id);

    /** @throws BusinessException si une entreprise porte deja ce nom */
    EntrepriseResponse create(EntrepriseRequest request);

    /**
     * @throws ResourceNotFoundException si l'id n'existe pas
     * @throws BusinessException si le nom appartient a une autre entreprise
     */
    EntrepriseResponse update(Long id, EntrepriseRequest request);

    /**
     * @throws ResourceNotFoundException si l'id n'existe pas
     * @throws BusinessException si des stages sont rattaches a l'entreprise
     */
    void delete(Long id);
}
