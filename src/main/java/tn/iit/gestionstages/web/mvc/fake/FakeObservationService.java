package tn.iit.gestionstages.web.mvc.fake;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import tn.iit.gestionstages.domain.enums.TypeObservation;
import tn.iit.gestionstages.dto.EnseignantResponse;
import tn.iit.gestionstages.dto.ObservationRequest;
import tn.iit.gestionstages.dto.ObservationResponse;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.StageService;

/** TEMPORAIRE : à supprimer quand l'implémentation de Chaima sera dans main. */
@Service
public class FakeObservationService implements ObservationService {

    private final List<ObservationResponse> observations = new ArrayList<>();
    private final AtomicLong sequence = new AtomicLong();
    private final StageService stageService;
    private final EnseignantService enseignantService;

    public FakeObservationService(StageService stageService, EnseignantService enseignantService) {
        this.stageService = stageService;
        this.enseignantService = enseignantService;
        observations.add(new ObservationResponse(sequence.incrementAndGet(),
                "Ajouter des diagrammes de séquence à la conception", TypeObservation.RECOMMANDATION,
                LocalDateTime.of(2026, 12, 1, 11, 0), 1L, 1L, "Mohamed Trabelsi"));
    }

    @Override
    public List<ObservationResponse> findByStage(Long stageId) {
        stageService.findById(stageId);
        return observations.stream().filter(o -> o.stageId().equals(stageId))
                .sorted(Comparator.comparing(ObservationResponse::dateCreation).reversed()).toList();
    }

    @Override
    public ObservationResponse ajouter(Long stageId, Long enseignantId, ObservationRequest r) {
        StageResponse s = stageService.findById(stageId);
        if (!enseignantId.equals(s.encadrantId())) {
            throw new BusinessException("Vous n'êtes pas l'encadrant de ce stage");
        }
        EnseignantResponse ens = enseignantService.findById(enseignantId);
        ObservationResponse o = new ObservationResponse(sequence.incrementAndGet(), r.contenu(), r.type(),
                LocalDateTime.now(), stageId, enseignantId, ens.prenom() + " " + ens.nom());
        observations.add(o);
        return o;
    }

    @Override
    public void delete(Long observationId, Long enseignantId) {
        ObservationResponse o = observations.stream().filter(x -> x.id().equals(observationId)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Observation", observationId));
        if (!enseignantId.equals(o.auteurId())) {
            throw new BusinessException("Vous n'êtes pas l'auteur de cette observation");
        }
        observations.remove(o);
    }
}