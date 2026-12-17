package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.Livrable;
import tn.iit.gestionstages.domain.Stage;
import tn.iit.gestionstages.dto.LivrableRequest;
import tn.iit.gestionstages.dto.LivrableResponse;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.LivrableRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.service.LivrableService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class LivrableServiceImpl implements LivrableService {

    private final LivrableRepository livrableRepository;
    private final StageRepository stageRepository;

    public LivrableServiceImpl(LivrableRepository livrableRepository, StageRepository stageRepository) {
        this.livrableRepository = livrableRepository;
        this.stageRepository = stageRepository;
    }

    @Override
    public List<LivrableResponse> findByStage(Long stageId) {
        getStage(stageId);
        return livrableRepository.findByStageIdOrderByDateDepotDesc(stageId).stream()
                .map(Mapper::toLivrableResponse).toList();
    }

    @Override
    @Transactional
    public LivrableResponse deposer(Long stageId, Long etudiantId, LivrableRequest request) {
        Stage stage = getStage(stageId);
        Regles.verifierEtudiant(stage, etudiantId);
        Livrable livrable = new Livrable();
        Mapper.copier(request, livrable);
        livrable.setDateDepot(LocalDateTime.now());
        livrable.setStage(stage);
        Livrable enregistre = livrableRepository.save(livrable);
        stage.getLivrables().add(enregistre);
        return Mapper.toLivrableResponse(enregistre);
    }

    @Override
    @Transactional
    public LivrableResponse update(Long livrableId, Long etudiantId, LivrableRequest request) {
        Livrable livrable = getLivrable(livrableId);
        Regles.verifierEtudiant(livrable.getStage(), etudiantId);
        Mapper.copier(request, livrable);
        return Mapper.toLivrableResponse(livrable);
    }

    @Override
    @Transactional
    public void delete(Long livrableId, Long etudiantId) {
        Livrable livrable = getLivrable(livrableId);
        Regles.verifierEtudiant(livrable.getStage(), etudiantId);
        livrable.getStage().getLivrables().remove(livrable);
    }

    private Stage getStage(Long id) {
        return stageRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Stage", id));
    }

    private Livrable getLivrable(Long id) {
        return livrableRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Livrable", id));
    }
}
