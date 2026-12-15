package tn.iit.gestionstages.web.mvc.fake;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import tn.iit.gestionstages.domain.enums.StatutReunion;
import tn.iit.gestionstages.dto.CompteRenduRequest;
import tn.iit.gestionstages.dto.ReunionRequest;
import tn.iit.gestionstages.dto.ReunionResponse;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.ReunionSuiviService;
import tn.iit.gestionstages.service.StageService;

/** TEMPORAIRE : à supprimer quand l'implémentation de Chaima sera dans main. */
@Service
public class FakeReunionSuiviService implements ReunionSuiviService {

    private final List<ReunionResponse> reunions = new ArrayList<>();
    private final AtomicLong sequence = new AtomicLong();
    private final StageService stageService;

    public FakeReunionSuiviService(StageService stageService) {
        this.stageService = stageService;
        reunions.add(new ReunionResponse(sequence.incrementAndGet(), LocalDateTime.of(2026, 12, 1, 10, 0),
                "Bureau B12", "Présentation du sujet", "Sujet validé, planning à préparer",
                StatutReunion.EFFECTUEE, 1L, "Sami Ben Ali"));
        reunions.add(new ReunionResponse(sequence.incrementAndGet(), LocalDateTime.of(2027, 1, 10, 10, 0),
                "Bureau B12", "Point sur la conception", null,
                StatutReunion.PLANIFIEE, 1L, "Sami Ben Ali"));
    }

    private StageResponse verifierEncadrant(Long stageId, Long enseignantId) {
        StageResponse s = stageService.findById(stageId);
        if (!enseignantId.equals(s.encadrantId())) {
            throw new BusinessException("Vous n'êtes pas l'encadrant de ce stage");
        }
        return s;
    }

    private ReunionResponse copie(ReunionResponse r, LocalDateTime dateHeure, String lieu, String ordreDuJour,
                                  String compteRendu, StatutReunion statut) {
        return new ReunionResponse(r.id(), dateHeure, lieu, ordreDuJour, compteRendu, statut,
                r.stageId(), r.etudiantNomComplet());
    }

    @Override
    public List<ReunionResponse> findByStage(Long stageId) {
        stageService.findById(stageId);
        return reunions.stream().filter(r -> r.stageId().equals(stageId))
                .sorted(Comparator.comparing(ReunionResponse::dateHeure).reversed()).toList();
    }

    @Override
    public List<ReunionResponse> findProchainesParEnseignant(Long enseignantId) {
        Set<Long> stageIds = stageService.findByEncadrant(enseignantId).stream()
                .map(StageResponse::id).collect(Collectors.toSet());
        return reunions.stream()
                .filter(r -> stageIds.contains(r.stageId()))
                .filter(r -> r.statut() == StatutReunion.PLANIFIEE && r.dateHeure().isAfter(LocalDateTime.now()))
                .sorted(Comparator.comparing(ReunionResponse::dateHeure)).toList();
    }

    @Override
    public ReunionResponse findById(Long reunionId) {
        return reunions.stream().filter(r -> r.id().equals(reunionId)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Reunion", reunionId));
    }

    @Override
    public ReunionResponse planifier(Long stageId, Long enseignantId, ReunionRequest req) {
        StageResponse s = verifierEncadrant(stageId, enseignantId);
        ReunionResponse r = new ReunionResponse(sequence.incrementAndGet(), req.dateHeure(), req.lieu(),
                req.ordreDuJour(), null, StatutReunion.PLANIFIEE, stageId, s.etudiantNomComplet());
        reunions.add(r);
        return r;
    }

    @Override
    public ReunionResponse update(Long reunionId, Long enseignantId, ReunionRequest req) {
        ReunionResponse old = findById(reunionId);
        verifierEncadrant(old.stageId(), enseignantId);
        if (old.statut() != StatutReunion.PLANIFIEE) {
            throw new BusinessException("Seule une réunion planifiée peut être modifiée");
        }
        ReunionResponse r = copie(old, req.dateHeure(), req.lieu(), req.ordreDuJour(), null, old.statut());
        reunions.set(reunions.indexOf(old), r);
        return r;
    }

    @Override
    public ReunionResponse enregistrerCompteRendu(Long reunionId, Long enseignantId, CompteRenduRequest req) {
        ReunionResponse old = findById(reunionId);
        verifierEncadrant(old.stageId(), enseignantId);
        if (old.statut() == StatutReunion.ANNULEE) {
            throw new BusinessException("Cette réunion est annulée");
        }
        ReunionResponse r = copie(old, old.dateHeure(), old.lieu(), old.ordreDuJour(), req.compteRendu(),
                StatutReunion.EFFECTUEE);
        reunions.set(reunions.indexOf(old), r);
        return r;
    }

    @Override
    public ReunionResponse annuler(Long reunionId, Long enseignantId) {
        ReunionResponse old = findById(reunionId);
        verifierEncadrant(old.stageId(), enseignantId);
        if (old.statut() == StatutReunion.EFFECTUEE) {
            throw new BusinessException("Cette réunion a déjà eu lieu");
        }
        ReunionResponse r = copie(old, old.dateHeure(), old.lieu(), old.ordreDuJour(), old.compteRendu(),
                StatutReunion.ANNULEE);
        reunions.set(reunions.indexOf(old), r);
        return r;
    }

    @Override
    public void delete(Long reunionId, Long enseignantId) {
        ReunionResponse old = findById(reunionId);
        verifierEncadrant(old.stageId(), enseignantId);
        reunions.remove(old);
    }
}