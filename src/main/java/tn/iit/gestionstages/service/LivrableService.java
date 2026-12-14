package tn.iit.gestionstages.service;

import tn.iit.gestionstages.dto.LivrableRequest;
import tn.iit.gestionstages.dto.LivrableResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;

import java.util.List;

/** Livrables deposes par l'etudiant (liens). Ecriture reservee a l'etudiant du stage. */
public interface LivrableService {

    /** Plus recents d'abord. @throws ResourceNotFoundException si le stage n'existe pas */
    List<LivrableResponse> findByStage(Long stageId);

    /**
     * La date de depot est fixee par le service.
     * @throws BusinessException si l'etudiant n'est pas celui du stage
     */
    LivrableResponse deposer(Long stageId, Long etudiantId, LivrableRequest request);

    /** @throws BusinessException si l'etudiant n'est pas celui du stage */
    LivrableResponse update(Long livrableId, Long etudiantId, LivrableRequest request);

    /** @throws BusinessException si l'etudiant n'est pas celui du stage */
    void delete(Long livrableId, Long etudiantId);
}
