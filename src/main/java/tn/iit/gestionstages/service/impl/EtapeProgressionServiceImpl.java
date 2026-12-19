package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.EtapeProgression;
import tn.iit.gestionstages.domain.Stage;
import tn.iit.gestionstages.domain.enums.StatutEtape;
import tn.iit.gestionstages.dto.EtapeRequest;
import tn.iit.gestionstages.dto.EtapeResponse;
import tn.iit.gestionstages.dto.ValidationEtapeRequest;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.AvancementRepository;
import tn.iit.gestionstages.repository.EtapeProgressionRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.EtapeProgressionService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class EtapeProgressionServiceImpl implements EtapeProgressionService {

    private final EtapeProgressionRepository etapeRepository;
    private final StageRepository stageRepository;
    private final AvancementRepository avancementRepository;

    public EtapeProgressionServiceImpl(EtapeProgressionRepository etapeRepository,
                                       StageRepository stageRepository,
                                       AvancementRepository avancementRepository) {
        this.etapeRepository = etapeRepository;
        this.stageRepository = stageRepository;
        this.avancementRepository = avancementRepository;
    }

    @Override
    public List<EtapeResponse> findByStage(Long stageId) {
        getStage(stageId);
        return etapeRepository.findByStageIdOrderByOrdreAsc(stageId).stream()
                .map(Mapper::toEtapeResponse).toList();
    }

    @Override
    public EtapeResponse findById(Long etapeId) {
        return Mapper.toEtapeResponse(getEtape(etapeId));
    }

    @Override
    @Transactional
    public EtapeResponse create(Long stageId, EtapeRequest request) {
        Stage stage = getStage(stageId);
        if (etapeRepository.existsByStageIdAndOrdre(stageId, request.ordre())) {
            throw new BusinessException("Une étape avec l'ordre " + request.ordre() + " existe déjà pour ce stage");
        }
        EtapeProgression etape = new EtapeProgression();
        Mapper.copier(request, etape);
        etape.setStatut(StatutEtape.A_FAIRE);
        etape.setStage(stage);
        EtapeProgression enregistree = etapeRepository.save(etape);
        stage.getEtapes().add(enregistree);
        return Mapper.toEtapeResponse(enregistree);
    }

    @Override
    @Transactional
    public EtapeResponse update(Long etapeId, EtapeRequest request) {
        EtapeProgression etape = getEtape(etapeId);
        if (etape.getStatut() == StatutEtape.VALIDEE) {
            throw new BusinessException("Une étape validée ne peut plus être modifiée");
        }
        if (etape.getOrdre() != request.ordre()
                && etapeRepository.existsByStageIdAndOrdre(etape.getStage().getId(), request.ordre())) {
            throw new BusinessException("Une étape avec l'ordre " + request.ordre() + " existe déjà pour ce stage");
        }
        Mapper.copier(request, etape);
        return Mapper.toEtapeResponse(etape);
    }

    @Override
    @Transactional
    public void delete(Long etapeId) {
        EtapeProgression etape = getEtape(etapeId);
        if (etape.getStatut() == StatutEtape.VALIDEE) {
            throw new BusinessException("Une étape validée ne peut pas être supprimée");
        }
        if (avancementRepository.existsByEtapeId(etapeId)) {
            throw new BusinessException("Des déclarations d'avancement font référence à cette étape");
        }
        // orphanRemoval = true sur Stage.etapes : retirer de la liste suffit a supprimer
        etape.getStage().getEtapes().remove(etape);
    }

    @Override
    @Transactional
    public EtapeResponse soumettre(Long etapeId, Long etudiantId) {
        EtapeProgression etape = getEtape(etapeId);
        Regles.verifierEtudiant(etape.getStage(), etudiantId);
        if (etape.getStatut() != StatutEtape.A_FAIRE && etape.getStatut() != StatutEtape.REJETEE) {
            throw new BusinessException("Seule une étape À FAIRE ou REJETÉE peut être soumise");
        }
        etape.setStatut(StatutEtape.SOUMISE);
        return Mapper.toEtapeResponse(etape);
    }

    @Override
    @Transactional
    public EtapeResponse valider(Long etapeId, Long enseignantId, ValidationEtapeRequest request) {
        EtapeProgression etape = getEtape(etapeId);
        Regles.verifierEncadrant(etape.getStage(), enseignantId);
        if (etape.getStatut() != StatutEtape.SOUMISE) {
            throw new BusinessException("Seule une étape SOUMISE peut être validée ou rejetée");
        }
        etape.setStatut(request.validee() ? StatutEtape.VALIDEE : StatutEtape.REJETEE);
        etape.setDateValidation(LocalDateTime.now());
        etape.setCommentaireValidation(request.commentaire());
        return Mapper.toEtapeResponse(etape);
    }

    private Stage getStage(Long id) {
        return stageRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Stage", id));
    }

    private EtapeProgression getEtape(Long id) {
        return etapeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Etape", id));
    }
}
