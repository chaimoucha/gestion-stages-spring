package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.domain.Etudiant;

import java.util.List;
import java.util.Optional;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    Optional<Etudiant> findByMatricule(String matricule);

    Optional<Etudiant> findByEmail(String email);

    boolean existsByMatricule(String matricule);

    boolean existsByEmail(String email);

    /** Etudiants encadres par un enseignant. */
    List<Etudiant> findByEncadrantId(Long enseignantId);

    /** Etudiants sans encadrant (a affecter). */
    List<Etudiant> findByEncadrantIsNull();

    long countByEncadrantIsNull();

    /** Etudiants qui n'ont pas encore de stage. */
    long countByStageIsNull();
}
