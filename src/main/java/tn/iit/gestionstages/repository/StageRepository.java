package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.iit.gestionstages.domain.Stage;
import tn.iit.gestionstages.domain.enums.StatutStage;

import java.util.List;
import java.util.Optional;

public interface StageRepository extends JpaRepository<Stage, Long> {

    Optional<Stage> findByEtudiantId(Long etudiantId);

    boolean existsByEtudiantId(Long etudiantId);

    /** Stages des etudiants encadres par un enseignant. */
    List<Stage> findByEtudiantEncadrantId(Long enseignantId);

    List<Stage> findByEntrepriseId(Long entrepriseId);

    List<Stage> findByStatut(StatutStage statut);

    long countByStatut(StatutStage statut);

    long countByEntrepriseId(Long entrepriseId);

    /** Lignes [StatutStage, Long nombre]. */
    @Query("select s.statut, count(s) from Stage s group by s.statut")
    List<Object[]> compterParStatut();

    /** Lignes [String nomEntreprise, Long nombre]. */
    @Query("select s.entreprise.nom, count(s) from Stage s group by s.entreprise.nom")
    List<Object[]> compterParEntreprise();
}
