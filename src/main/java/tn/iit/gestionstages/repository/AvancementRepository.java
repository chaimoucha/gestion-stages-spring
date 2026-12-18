package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.iit.gestionstages.domain.Avancement;

import java.util.List;
import java.util.Optional;

public interface AvancementRepository extends JpaRepository<Avancement, Long> {

    List<Avancement> findByStageIdOrderByDateDeclarationDescIdDesc(Long stageId);

    /** Derniere declaration d'un stage. */
    Optional<Avancement> findFirstByStageIdOrderByDateDeclarationDescIdDesc(Long stageId);

    /** Vrai si au moins une declaration fait reference a cette etape. */
    boolean existsByEtapeId(Long etapeId);

    /** Moyenne du dernier pourcentage declare, tous stages confondus (null si aucun). */
    @Query("""
            select avg(a.pourcentage) from Avancement a
            where a.id = (select max(a2.id) from Avancement a2 where a2.stage = a.stage)
            """)
    Double moyenneDernierAvancement();
}
