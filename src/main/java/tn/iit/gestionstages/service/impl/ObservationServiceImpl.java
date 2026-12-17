package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.Observation;
import tn.iit.gestionstages.domain.Stage;
import tn.iit.gestionstages.dto.ObservationRequest;
import tn.iit.gestionstages.dto.ObservationResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.ObservationService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ObservationServiceImpl implements ObservationService {

    private final ObservationRepository observationRepository;
    private final StageRepository stageRepository;

    public ObservationServiceImpl(ObservationRepository observationRepository, StageRepository stageRepository) {
        this.observationRepository = observationRepository;
        this.stageRepository = stageRepository;
    }

    @Override
    public List<ObservationResponse> findByStage(Long stageId) {
        getStage(stageId);
        return observationRepository.findByStageIdOrderByDateCreationDesc(stageId).stream()
                .map(Mapper::toObservationResponse).toList();
    }

    @Override
    @Transactional
    public ObservationResponse ajouter(Long stageId, Long enseignantId, ObservationRequest request) {
        Stage stage = getStage(stageId);
        Regles.verifierEncadrant(stage, enseignantId);
        Observation observation = new Observation();
        observation.setContenu(request.contenu().trim());
        observation.setType(request.type());
        observation.setDateCreation(LocalDateTime.now());
        observation.setStage(stage);
        observation.setAuteur(stage.getEtudiant().getEncadrant());
        Observation enregistree = observationRepository.save(observation);
        stage.getObservations().add(enregistree);
        return Mapper.toObservationResponse(enregistree);
    }

    @Override
    @Transactional
    public void delete(Long observationId, Long enseignantId) {
        Observation observation = observationRepository.findById(observationId)
                .orElseThrow(() -> new ResourceNotFoundException("Observation", observationId));
        if (enseignantId == null || !observation.getAuteur().getId().equals(enseignantId)) {
            throw new BusinessException("Seul l'auteur de l'observation peut la supprimer");
        }
        observation.getStage().getObservations().remove(observation);
    }

    private Stage getStage(Long id) {
        return stageRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Stage", id));
    }
}
