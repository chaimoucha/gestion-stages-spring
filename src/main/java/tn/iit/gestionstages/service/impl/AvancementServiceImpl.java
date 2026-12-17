package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.Avancement;
import tn.iit.gestionstages.domain.EtapeProgression;
import tn.iit.gestionstages.domain.Stage;
import tn.iit.gestionstages.domain.enums.StatutStage;
import tn.iit.gestionstages.dto.AvancementRequest;
import tn.iit.gestionstages.dto.AvancementResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.AvancementRepository;
import tn.iit.gestionstages.repository.EtapeProgressionRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.AvancementService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class AvancementServiceImpl implements AvancementService {

    private final AvancementRepository avancementRepository;
    private final StageRepository stageRepository;
    private final EtapeProgressionRepository etapeRepository;

    public AvancementServiceImpl(AvancementRepository avancementRepository,
                                 StageRepository stageRepository,
                                 EtapeProgressionRepository etapeRepository) {
        this.avancementRepository = avancementRepository;
        this.stageRepository = stageRepository;
        this.etapeRepository = etapeRepository;
    }

    @Override
    public List<AvancementResponse> findByStage(Long stageId) {
        getStage(stageId);
        return avancementRepository.findByStageIdOrderByDateDeclarationDescIdDesc(stageId).stream()
                .map(Mapper::toAvancementResponse).toList();
    }

    @Override
    public Optional<AvancementResponse> findDernier(Long stageId) {
        getStage(stageId);
        return avancementRepository.findFirstByStageIdOrderByDateDeclarationDescIdDesc(stageId)
                .map(Mapper::toAvancementResponse);
    }

    @Override
    @Transactional
    public AvancementResponse declarer(Long stageId, Long etudiantId, AvancementRequest request) {
        Stage stage = getStage(stageId);
        Regles.verifierEtudiant(stage, etudiantId);
        if (stage.getStatut() != StatutStage.EN_COURS) {
            throw new BusinessException("L'avancement ne peut être déclaré que pour un stage EN COURS");
        }

        EtapeProgression etape = null;
        if (request.etapeId() != null) {
            etape = etapeRepository.findById(request.etapeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Etape", request.etapeId()));
            if (!etape.getStage().getId().equals(stageId)) {
                throw new BusinessException("Cette étape n'appartient pas à ce stage");
            }
        }

        Avancement avancement = new Avancement();
        avancement.setDateDeclaration(LocalDate.now());
        avancement.setDescription(request.description().trim());
        avancement.setPourcentage(request.pourcentage());
        avancement.setStage(stage);
        avancement.setEtape(etape);
        Avancement enregistre = avancementRepository.save(avancement);
        stage.getAvancements().add(enregistre);
        return Mapper.toAvancementResponse(enregistre);
    }

    private Stage getStage(Long id) {
        return stageRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Stage", id));
    }
}
