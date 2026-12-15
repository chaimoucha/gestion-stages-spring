package tn.iit.gestionstages.web.mvc.fake;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import tn.iit.gestionstages.dto.LivrableRequest;
import tn.iit.gestionstages.dto.LivrableResponse;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.StageService;

/** TEMPORAIRE : à supprimer quand l'implémentation de Chaima sera dans main. */
@Service
public class FakeLivrableService implements LivrableService {

    private final List<LivrableResponse> livrables = new ArrayList<>();
    private final AtomicLong sequence = new AtomicLong();
    private final StageService stageService;

    public FakeLivrableService(StageService stageService) {
        this.stageService = stageService;
        livrables.add(new LivrableResponse(sequence.incrementAndGet(), "Cahier des charges",
                "Version 1", "https://example.com/cahier-des-charges.pdf",
                LocalDateTime.of(2026, 12, 5, 14, 0), 1L));
    }

    private LivrableResponse trouver(Long id) {
        return livrables.stream().filter(l -> l.id().equals(id)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Livrable", id));
    }

    private void verifierEtudiant(Long stageId, Long etudiantId) {
        StageResponse s = stageService.findById(stageId);
        if (!etudiantId.equals(s.etudiantId())) {
            throw new BusinessException("Ce n'est pas votre stage");
        }
    }

    @Override
    public List<LivrableResponse> findByStage(Long stageId) {
        stageService.findById(stageId);
        return livrables.stream().filter(l -> l.stageId().equals(stageId))
                .sorted(Comparator.comparing(LivrableResponse::dateDepot).reversed()).toList();
    }

    @Override
    public LivrableResponse deposer(Long stageId, Long etudiantId, LivrableRequest r) {
        verifierEtudiant(stageId, etudiantId);
        LivrableResponse l = new LivrableResponse(sequence.incrementAndGet(), r.titre(), r.description(),
                r.lien(), LocalDateTime.now(), stageId);
        livrables.add(l);
        return l;
    }

    @Override
    public LivrableResponse update(Long livrableId, Long etudiantId, LivrableRequest r) {
        LivrableResponse old = trouver(livrableId);
        verifierEtudiant(old.stageId(), etudiantId);
        LivrableResponse l = new LivrableResponse(old.id(), r.titre(), r.description(), r.lien(),
                old.dateDepot(), old.stageId());
        livrables.set(livrables.indexOf(old), l);
        return l;
    }

    @Override
    public void delete(Long livrableId, Long etudiantId) {
        LivrableResponse old = trouver(livrableId);
        verifierEtudiant(old.stageId(), etudiantId);
        livrables.remove(old);
    }
}