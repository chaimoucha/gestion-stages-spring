package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.domain.ReunionSuivi;

import java.time.LocalDateTime;
import java.util.List;

public interface ReunionSuiviRepository extends JpaRepository<ReunionSuivi, Long> {

    List<ReunionSuivi> findByStageIdOrderByDateHeureDesc(Long stageId);

    /** Prochaines reunions de tous les etudiants d'un enseignant. */
    List<ReunionSuivi> findByStageEtudiantEncadrantIdAndDateHeureAfterOrderByDateHeureAsc(
            Long enseignantId, LocalDateTime apres);
}
