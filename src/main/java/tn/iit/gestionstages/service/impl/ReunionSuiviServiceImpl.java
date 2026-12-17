package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.ReunionSuivi;
import tn.iit.gestionstages.domain.Stage;
import tn.iit.gestionstages.domain.enums.StatutReunion;
import tn.iit.gestionstages.domain.enums.StatutStage;
import tn.iit.gestionstages.dto.CompteRenduRequest;
import tn.iit.gestionstages.dto.ReunionRequest;
import tn.iit.gestionstages.dto.ReunionResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.ReunionSuiviRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.ReunionSuiviService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReunionSuiviServiceImpl implements ReunionSuiviService {

    private final ReunionSuiviRepository reunionRepository;
    private final StageRepository stageRepository;
    private final EnseignantRepository enseignantRepository;

    public ReunionSuiviServiceImpl(ReunionSuiviRepository reunionRepository,
                                   StageRepository stageRepository,
                                   EnseignantRepository enseignantRepository) {
        this.reunionRepository = reunionRepository;
        this.stageRepository = stageRepository;
        this.enseignantRepository = enseignantRepository;
    }

    @Override
    public List<ReunionResponse> findByStage(Long stageId) {
        getStage(stageId);
        return reunionRepository.findByStageIdOrderByDateHeureDesc(stageId).stream()
                .map(Mapper::toReunionResponse).toList();
    }

    @Override
    public List<ReunionResponse> findProchainesParEnseignant(Long enseignantId) {
        if (!enseignantRepository.existsById(enseignantId)) {
            throw new ResourceNotFoundException("Enseignant", enseignantId);
        }
        return reunionRepository
                .findByStageEtudiantEncadrantIdAndDateHeureAfterOrderByDateHeureAsc(enseignantId, LocalDateTime.now())
                .stream()
                .filter(r -> r.getStatut() == StatutReunion.PLANIFIEE)
                .map(Mapper::toReunionResponse)
                .toList();
    }

    @Override
    public ReunionResponse findById(Long reunionId) {
        return Mapper.toReunionResponse(getReunion(reunionId));
    }

    @Override
    @Transactional
    public ReunionResponse planifier(Long stageId, Long enseignantId, ReunionRequest request) {
        Stage stage = getStage(stageId);
        Regles.verifierEncadrant(stage, enseignantId);
        if (stage.getStatut() == StatutStage.ANNULE || stage.getStatut() == StatutStage.VALIDE) {
            throw new BusinessException("Impossible de planifier une réunion pour un stage " + stage.getStatut());
        }
        ReunionSuivi reunion = new ReunionSuivi();
        Mapper.copier(request, reunion);
        reunion.setStatut(StatutReunion.PLANIFIEE);
        reunion.setStage(stage);
        ReunionSuivi enregistree = reunionRepository.save(reunion);
        stage.getReunions().add(enregistree);
        return Mapper.toReunionResponse(enregistree);
    }

    @Override
    @Transactional
    public ReunionResponse update(Long reunionId, Long enseignantId, ReunionRequest request) {
        ReunionSuivi reunion = getReunion(reunionId);
        Regles.verifierEncadrant(reunion.getStage(), enseignantId);
        if (reunion.getStatut() != StatutReunion.PLANIFIEE) {
            throw new BusinessException("Seule une réunion PLANIFIÉE peut être modifiée");
        }
        Mapper.copier(request, reunion);
        return Mapper.toReunionResponse(reunion);
    }

    @Override
    @Transactional
    public ReunionResponse enregistrerCompteRendu(Long reunionId, Long enseignantId, CompteRenduRequest request) {
        ReunionSuivi reunion = getReunion(reunionId);
        Regles.verifierEncadrant(reunion.getStage(), enseignantId);
        if (reunion.getStatut() == StatutReunion.ANNULEE) {
            throw new BusinessException("Impossible d'ajouter un compte rendu à une réunion annulée");
        }
        reunion.setCompteRendu(request.compteRendu());
        reunion.setStatut(StatutReunion.EFFECTUEE);
        return Mapper.toReunionResponse(reunion);
    }

    @Override
    @Transactional
    public ReunionResponse annuler(Long reunionId, Long enseignantId) {
        ReunionSuivi reunion = getReunion(reunionId);
        Regles.verifierEncadrant(reunion.getStage(), enseignantId);
        if (reunion.getStatut() == StatutReunion.EFFECTUEE) {
            throw new BusinessException("Une réunion déjà effectuée ne peut pas être annulée");
        }
        reunion.setStatut(StatutReunion.ANNULEE);
        return Mapper.toReunionResponse(reunion);
    }

    @Override
    @Transactional
    public void delete(Long reunionId, Long enseignantId) {
        ReunionSuivi reunion = getReunion(reunionId);
        Regles.verifierEncadrant(reunion.getStage(), enseignantId);
        reunion.getStage().getReunions().remove(reunion);
    }

    private Stage getStage(Long id) {
        return stageRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Stage", id));
    }

    private ReunionSuivi getReunion(Long id) {
        return reunionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Réunion", id));
    }
}
