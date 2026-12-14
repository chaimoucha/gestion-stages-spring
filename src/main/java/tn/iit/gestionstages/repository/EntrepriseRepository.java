package tn.iit.gestionstages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.iit.gestionstages.domain.Entreprise;

import java.util.List;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

    List<Entreprise> findByNomContainingIgnoreCase(String nom);

    boolean existsByNomIgnoreCase(String nom);
}
