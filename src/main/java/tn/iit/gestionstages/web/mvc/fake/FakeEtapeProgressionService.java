package tn.iit.gestionstages.web.mvc.fake;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import tn.iit.gestionstages.domain.enums.StatutEtape;
import tn.iit.gestionstages.dto.EtapeRequest;
import tn.iit.gestionstages.dto.EtapeResponse;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.dto.ValidationEtapeRequest;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.EtapeProgressionService;
import tn.iit.gestionstages.service.StageService;

/** TEMPORAIRE : à supprimer quand l'implémentation de Chaima sera dans main. */
@Service
public class FakeEtapeProgressionService implements EtapeProgressionService {

    private final List<EtapeResponse> etapes = new ArrayList<>();
    private final AtomicLong sequence = new AtomicLong();
    private final StageService stageService;

    public FakeEtapeProgressionService(StageService stageService) {
        this.stageService = stageService;
        etapes.add(new EtapeResponse(sequence.incrementAndGet(), "Étude de l'existant", null, 1,
                LocalDate.of(2027, 2, 20), StatutEtape.VALIDEE, LocalDateTime.of(2027, 2, 21, 9, 0),
                "Bon travail", 1L));
        etapes.add(new EtapeResponse(sequence.incrementAndGet(), "Conception", "Diagrammes UML", 2,
                LocalDate.of(2027, 3, 31), StatutEtape.SOUMISE, null, null, 1L));
        etapes.add(new EtapeResponse(sequence.incrementAndGet(), "Développement", null, 3,
                LocalDate.of(2027, 5, 31), StatutEtape.A_FAIRE, null, null, 1L));
    }

    private EtapeResponse copie(EtapeResponse e, String titre, String description, int ordre,
                                LocalDate echeance, StatutEtape statut, LocalDateTime dateValidation,
                                String commentaire) {
        return new EtapeResponse(e.id(), titre, description, ordre, echeance, statut, dateValidation,
                commentaire, e.stageId());
    }

    private void remplacer(EtapeResponse old, EtapeResponse nouvelle) {
        etapes.set(etapes.indexOf(old), nouvelle);
    }

    @Override
    public List<EtapeResponse> findByStage(Long stageId) {
        stageService.findById(stageId);
        return etapes.stream().filter(e -> e.stageId().equals(stageId))
                .sorted(Comparator.comparingInt(EtapeResponse::ordre)).toList();
    }

    @Override
    public EtapeResponse findById(Long etapeId) {
        return etapes.stream().filter(e -> e.id().equals(etapeId)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Etape", etapeId));
    }

    @Override
    public EtapeResponse create(Long stageId, EtapeRequest r) {
        stageService.findById(stageId);
        if (etapes.stream().anyMatch(e -> e.stageId().equals(stageId) && e.ordre() == r.ordre())) {
            throw new BusinessException("Une étape a déjà l'ordre " + r.ordre());
        }
        EtapeResponse e = new EtapeResponse(sequence.incrementAndGet(), r.titre(), r.description(),
                r.ordre(), r.dateEcheance(), StatutEtape.A_FAIRE, null, null, stageId);
        etapes.add(e);
        return e;
    }

    @Override
    public EtapeResponse update(Long etapeId, EtapeRequest r) {
        EtapeResponse old = findById(etapeId);
        if (old.statut() == StatutEtape.VALIDEE) {
            throw new BusinessException("Une étape validée ne peut plus être modifiée");
        }
        EtapeResponse e = copie(old, r.titre(), r.description(), r.ordre(), r.dateEcheance(),
                old.statut(), old.dateValidation(), old.commentaireValidation());
        remplacer(old, e);
        return e;
    }

    @Override
    public void delete(Long etapeId) {
        EtapeResponse old = findById(etapeId);
        if (old.statut() == StatutEtape.VALIDEE) {
            throw new BusinessException("Une étape validée ne peut pas être supprimée");
        }
        etapes.remove(old);
    }

    @Override
    public EtapeResponse soumettre(Long etapeId, Long etudiantId) {
        EtapeResponse old = findById(etapeId);
        StageResponse s = stageService.findById(old.stageId());
        if (!etudiantId.equals(s.etudiantId())) {
            throw new BusinessException("Ce n'est pas votre stage");
        }
        if (old.statut() != StatutEtape.A_FAIRE && old.statut() != StatutEtape.REJETEE) {
            throw new BusinessException("Cette étape ne peut pas être soumise");
        }
        EtapeResponse e = copie(old, old.titre(), old.description(), old.ordre(), old.dateEcheance(),
                StatutEtape.SOUMISE, null, old.commentaireValidation());
        remplacer(old, e);
        return e;
    }

    @Override
    public EtapeResponse valider(Long etapeId, Long enseignantId, ValidationEtapeRequest r) {
        EtapeResponse old = findById(etapeId);
        StageResponse s = stageService.findById(old.stageId());
        if (!enseignantId.equals(s.encadrantId())) {
            throw new BusinessException("Vous n'êtes pas l'encadrant de ce stage");
        }
        if (old.statut() != StatutEtape.SOUMISE) {
            throw new BusinessException("Seule une étape soumise peut être validée ou rejetée");
        }
        EtapeResponse e = copie(old, old.titre(), old.description(), old.ordre(), old.dateEcheance(),
                r.validee() ? StatutEtape.VALIDEE : StatutEtape.REJETEE, LocalDateTime.now(),
                r.commentaire());
        remplacer(old, e);
        return e;
    }
}