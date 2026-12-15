package tn.iit.gestionstages.web.mvc.fake;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import tn.iit.gestionstages.domain.enums.StatutStage;
import tn.iit.gestionstages.dto.AvancementRequest;
import tn.iit.gestionstages.dto.AvancementResponse;
import tn.iit.gestionstages.dto.EtapeResponse;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.service.AvancementService;
import tn.iit.gestionstages.service.EtapeProgressionService;
import tn.iit.gestionstages.service.StageService;

/** TEMPORAIRE : à supprimer quand l'implémentation de Chaima sera dans main. */
@Service
public class FakeAvancementService implements AvancementService {

    private final List<AvancementResponse> avancements = new ArrayList<>();
    private final AtomicLong sequence = new AtomicLong();
    private final StageService stageService;
    private final EtapeProgressionService etapeService;

    public FakeAvancementService(StageService stageService, EtapeProgressionService etapeService) {
        this.stageService = stageService;
        this.etapeService = etapeService;
        avancements.add(new AvancementResponse(sequence.incrementAndGet(), LocalDate.of(2026, 12, 10),
                "Diagrammes de classes et de cas d'utilisation terminés", 40, 1L, 2L, "Conception"));
    }

    @Override
    public List<AvancementResponse> findByStage(Long stageId) {
        stageService.findById(stageId);
        return avancements.stream().filter(a -> a.stageId().equals(stageId))
                .sorted(Comparator.comparing(AvancementResponse::dateDeclaration).reversed()).toList();
    }

    @Override
    public Optional<AvancementResponse> findDernier(Long stageId) {
        return findByStage(stageId).stream().findFirst();
    }

    @Override
    public AvancementResponse declarer(Long stageId, Long etudiantId, AvancementRequest r) {
        StageResponse s = stageService.findById(stageId);
        if (!etudiantId.equals(s.etudiantId())) {
            throw new BusinessException("Ce n'est pas votre stage");
        }
        if (s.statut() != StatutStage.EN_COURS) {
            throw new BusinessException("Le stage n'est pas en cours");
        }
        String etapeTitre = null;
        if (r.etapeId() != null) {
            EtapeResponse e = etapeService.findById(r.etapeId());
            if (!e.stageId().equals(stageId)) {
                throw new BusinessException("Cette étape n'appartient pas à votre stage");
            }
            etapeTitre = e.titre();
        }
        AvancementResponse a = new AvancementResponse(sequence.incrementAndGet(), LocalDate.now(),
                r.description(), r.pourcentage(), stageId, r.etapeId(), etapeTitre);
        avancements.add(a);
        return a;
    }
}