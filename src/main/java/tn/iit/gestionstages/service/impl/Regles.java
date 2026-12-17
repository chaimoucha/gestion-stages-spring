package tn.iit.gestionstages.service.impl;

import tn.iit.gestionstages.domain.Enseignant;
import tn.iit.gestionstages.domain.Stage;
import tn.iit.gestionstages.exception.BusinessException;

import java.time.LocalDate;

/** Regles metier communes a plusieurs services. */
final class Regles {

    private Regles() {
    }

    /** L'enseignant doit etre l'encadrant de l'etudiant du stage. */
    static void verifierEncadrant(Stage stage, Long enseignantId) {
        Enseignant encadrant = stage.getEtudiant().getEncadrant();
        if (enseignantId == null || encadrant == null || !encadrant.getId().equals(enseignantId)) {
            throw new BusinessException("Seul l'encadrant de l'étudiant peut effectuer cette action");
        }
    }

    /** L'etudiant doit etre celui du stage. */
    static void verifierEtudiant(Stage stage, Long etudiantId) {
        if (etudiantId == null || !stage.getEtudiant().getId().equals(etudiantId)) {
            throw new BusinessException("Seul l'étudiant du stage peut effectuer cette action");
        }
    }

    /** La date de fin doit etre strictement apres la date de debut. */
    static void verifierDates(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null || !fin.isAfter(debut)) {
            throw new BusinessException("La date de fin doit être postérieure à la date de début");
        }
    }
}
