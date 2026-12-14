package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.domain.EtapeProgression;
import tn.iit.gestionstages.domain.enums.StatutEtape;

import java.util.List;

public interface EtapeProgressionRepository extends JpaRepository<EtapeProgression, Long> {

    List<EtapeProgression> findByStageIdOrderByOrdreAsc(Long stageId);

    long countByStageId(Long stageId);

    long countByStageIdAndStatut(Long stageId, StatutEtape statut);

    boolean existsByStageIdAndOrdre(Long stageId, int ordre);
}
