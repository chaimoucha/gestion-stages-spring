package tn.iit.gestionstages.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import tn.iit.gestionstages.domain.enums.StatutEtape;
import tn.iit.gestionstages.domain.enums.StatutStage;
import tn.iit.gestionstages.dto.*;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.impl.*;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests des regles metier des services, avec une vraie persistance (H2 en memoire).
 */
@DataJpaTest
@Import({EtudiantServiceImpl.class, EnseignantServiceImpl.class, EntrepriseServiceImpl.class,
        StageServiceImpl.class, EtapeProgressionServiceImpl.class, AvancementServiceImpl.class})
class ReglesMetierServiceTest {

    @Autowired
    private EtudiantService etudiantService;
    @Autowired
    private EnseignantService enseignantService;
    @Autowired
    private EntrepriseService entrepriseService;
    @Autowired
    private StageService stageService;
    @Autowired
    private EtapeProgressionService etapeService;
    @Autowired
    private AvancementService avancementService;

    private Long encadrantId;
    private Long autreEnseignantId;
    private Long etudiantId;
    private Long entrepriseId;

    private static final LocalDate DEBUT = LocalDate.of(2027, 2, 1);
    private static final LocalDate FIN = LocalDate.of(2027, 6, 1);

    @BeforeEach
    void donnees() {
        encadrantId = enseignantService.create(new EnseignantRequest(
                "Zayani", "Mohamed", "zayani@iit.tn", null, null)).id();
        autreEnseignantId = enseignantService.create(new EnseignantRequest(
                "Ben Ali", "Sana", "benali@iit.tn", null, null)).id();
        entrepriseId = entrepriseService.create(new EntrepriseRequest(
                "Vermeg", null, null, "Tunis", null, null)).id();
        etudiantId = etudiantService.create(new EtudiantRequest(
                "IIT001", "Trabelsi", "Amira", "amira@iit.tn", "GL", "3e")).id();
        etudiantService.affecterEncadrant(etudiantId, encadrantId);
    }

    private StageResponse creerStage() {
        return stageService.create(new StageRequest("Sujet", null, DEBUT, FIN, null, etudiantId, entrepriseId));
    }

    @Test
    void matriculeEnDoubleRefuse() {
        EtudiantRequest doublon = new EtudiantRequest("IIT001", "X", "Y", "autre@iit.tn", null, null);
        assertThrows(BusinessException.class, () -> etudiantService.create(doublon));
    }

    @Test
    void affectationDeLEncadrant() {
        EtudiantResponse e = etudiantService.findById(etudiantId);
        assertEquals(encadrantId, e.encadrantId());
        assertEquals(1, enseignantService.findEtudiantsAffectes(encadrantId).size());
    }

    @Test
    void unSeulStageParEtudiant() {
        StageResponse s = creerStage();
        assertEquals(StatutStage.EN_ATTENTE, s.statut());
        assertThrows(BusinessException.class, this::creerStage);
    }

    @Test
    void dateDeFinAvantDebutRefusee() {
        StageRequest invalide = new StageRequest("Sujet", null, FIN, DEBUT, null, etudiantId, entrepriseId);
        assertThrows(BusinessException.class, () -> stageService.create(invalide));
    }

    @Test
    void transitionsDeStatut() {
        Long stageId = creerStage().id();

        assertThrows(BusinessException.class, () -> stageService.changerStatut(stageId, StatutStage.VALIDE));
        assertEquals(StatutStage.EN_COURS, stageService.changerStatut(stageId, StatutStage.EN_COURS).statut());
        assertEquals(StatutStage.TERMINE, stageService.changerStatut(stageId, StatutStage.TERMINE).statut());
        assertEquals(StatutStage.VALIDE, stageService.changerStatut(stageId, StatutStage.VALIDE).statut());
    }

    @Test
    void seulLEncadrantValideUneEtapeSoumise() {
        Long stageId = creerStage().id();
        Long etapeId = etapeService.create(stageId, new EtapeRequest("Analyse", null, 1, null)).id();
        ValidationEtapeRequest ok = new ValidationEtapeRequest(true, "Bien");

        // pas encore soumise
        assertThrows(BusinessException.class, () -> etapeService.valider(etapeId, encadrantId, ok));

        etapeService.soumettre(etapeId, etudiantId);
        // un autre enseignant ne peut pas valider
        assertThrows(BusinessException.class, () -> etapeService.valider(etapeId, autreEnseignantId, ok));

        EtapeResponse validee = etapeService.valider(etapeId, encadrantId, ok);
        assertEquals(StatutEtape.VALIDEE, validee.statut());
        assertNotNull(validee.dateValidation());
    }

    @Test
    void avancementSeulementSiStageEnCours() {
        Long stageId = creerStage().id();
        AvancementRequest req = new AvancementRequest("Debut", 10, null);

        assertThrows(BusinessException.class, () -> avancementService.declarer(stageId, etudiantId, req));

        stageService.changerStatut(stageId, StatutStage.EN_COURS);
        avancementService.declarer(stageId, etudiantId, req);
        assertEquals(10, stageService.findById(stageId).pourcentageAvancement());
    }

    @Test
    void statistiques() {
        creerStage();
        etudiantService.create(new EtudiantRequest("IIT002", "Gharbi", "Youssef", "youssef@iit.tn", null, null));

        StatistiquesResponse stats = stageService.getStatistiques();
        assertEquals(1, stats.totalStages());
        assertEquals(2, stats.totalEtudiants());
        assertEquals(1, stats.etudiantsSansEncadrant());
        assertEquals(1, stats.etudiantsSansStage());
        assertEquals(1L, stats.stagesParStatut().get(StatutStage.EN_ATTENTE));
    }

    @Test
    void ressourceIntrouvable() {
        assertThrows(ResourceNotFoundException.class, () -> stageService.findById(999L));
        assertThrows(ResourceNotFoundException.class, () -> etudiantService.affecterEncadrant(etudiantId, 999L));
    }
}
