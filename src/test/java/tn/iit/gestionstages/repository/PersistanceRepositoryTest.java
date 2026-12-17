package tn.iit.gestionstages.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import tn.iit.gestionstages.domain.*;
import tn.iit.gestionstages.domain.enums.StatutStage;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de la couche persistance (entites JPA + repositories).
 * @DataJpaTest remplace MySQL par une base H2 en memoire : aucun serveur n'est necessaire,
 * et chaque test est annule (rollback) a la fin.
 */
@DataJpaTest
class PersistanceRepositoryTest {

    @Autowired
    private EtudiantRepository etudiantRepository;
    @Autowired
    private EnseignantRepository enseignantRepository;
    @Autowired
    private EntrepriseRepository entrepriseRepository;
    @Autowired
    private StageRepository stageRepository;
    @Autowired
    private AvancementRepository avancementRepository;

    // ---------- Jeux de donnees ----------

    private Enseignant enseignant(String email) {
        Enseignant e = new Enseignant();
        e.setNom("Zayani");
        e.setPrenom("Mohamed");
        e.setEmail(email);
        return enseignantRepository.save(e);
    }

    private Etudiant etudiant(String matricule, Enseignant encadrant) {
        Etudiant e = new Etudiant();
        e.setMatricule(matricule);
        e.setNom("Nom" + matricule);
        e.setPrenom("Prenom");
        e.setEmail(matricule.toLowerCase() + "@iit.tn");
        e.setEncadrant(encadrant);
        return etudiantRepository.save(e);
    }

    private Entreprise entreprise(String nom) {
        Entreprise e = new Entreprise();
        e.setNom(nom);
        return entrepriseRepository.save(e);
    }

    private Stage stage(Etudiant etudiant, Entreprise entreprise, StatutStage statut) {
        Stage s = new Stage();
        s.setSujet("Sujet de " + etudiant.getMatricule());
        s.setDateDebut(LocalDate.of(2027, 2, 1));
        s.setDateFin(LocalDate.of(2027, 6, 1));
        s.setStatut(statut);
        s.setEtudiant(etudiant);
        s.setEntreprise(entreprise);
        return stageRepository.save(s);
    }

    private void avancement(Stage stage, int pourcentage) {
        Avancement a = new Avancement();
        a.setStage(stage);
        a.setDateDeclaration(LocalDate.now());
        a.setDescription("Avancement " + pourcentage + " %");
        a.setPourcentage(pourcentage);
        avancementRepository.save(a);
    }

    // ---------- Tests ----------

    @Test
    void sauvegardeEtRechercheParMatricule() {
        Etudiant e = etudiant("IIT001", null);

        assertNotNull(e.getId(), "l'id doit etre genere par la base");
        assertTrue(etudiantRepository.findByMatricule("IIT001").isPresent());
        assertTrue(etudiantRepository.existsByEmail("iit001@iit.tn"));
        assertFalse(etudiantRepository.existsByMatricule("INCONNU"));
    }

    @Test
    void matriculeUniqueImposeParLaBase() {
        etudiant("IIT001", null);

        Etudiant doublon = new Etudiant();
        doublon.setMatricule("IIT001");
        doublon.setNom("Autre");
        doublon.setPrenom("Autre");
        doublon.setEmail("autre@iit.tn");

        assertThrows(DataIntegrityViolationException.class, () -> etudiantRepository.saveAndFlush(doublon));
    }

    @Test
    void etudiantsSansEncadrantEtSansStage() {
        Enseignant ens = enseignant("ens@iit.tn");
        Etudiant avecEncadrant = etudiant("IIT001", ens);
        etudiant("IIT002", null);
        stage(avecEncadrant, entreprise("Vermeg"), StatutStage.EN_COURS);

        assertEquals(1, etudiantRepository.countByEncadrantIsNull());
        assertEquals(1, etudiantRepository.findByEncadrantIsNull().size());
        assertEquals(1, etudiantRepository.countSansStage());
        assertEquals(1, etudiantRepository.findByEncadrantId(ens.getId()).size());
    }

    @Test
    void stagesDUnEncadrant() {
        Enseignant ens1 = enseignant("ens1@iit.tn");
        Enseignant ens2 = enseignant("ens2@iit.tn");
        Entreprise ent = entreprise("Telnet");
        stage(etudiant("IIT001", ens1), ent, StatutStage.EN_COURS);
        stage(etudiant("IIT002", ens1), ent, StatutStage.EN_ATTENTE);
        stage(etudiant("IIT003", ens2), ent, StatutStage.EN_COURS);

        assertEquals(2, stageRepository.findByEtudiantEncadrantId(ens1.getId()).size());
        assertEquals(1, stageRepository.findByEtudiantEncadrantId(ens2.getId()).size());
        assertEquals(3, stageRepository.countByEntrepriseId(ent.getId()));
    }

    @Test
    void statistiquesParStatutEtParEntreprise() {
        Entreprise vermeg = entreprise("Vermeg");
        Entreprise telnet = entreprise("Telnet");
        stage(etudiant("IIT001", null), vermeg, StatutStage.EN_COURS);
        stage(etudiant("IIT002", null), vermeg, StatutStage.EN_COURS);
        stage(etudiant("IIT003", null), telnet, StatutStage.VALIDE);

        List<Object[]> parStatut = stageRepository.compterParStatut();
        long enCours = parStatut.stream()
                .filter(l -> l[0] == StatutStage.EN_COURS).mapToLong(l -> (Long) l[1]).sum();
        assertEquals(2, enCours);

        List<Object[]> parEntreprise = stageRepository.compterParEntreprise();
        long chezVermeg = parEntreprise.stream()
                .filter(l -> "Vermeg".equals(l[0])).mapToLong(l -> (Long) l[1]).sum();
        assertEquals(2, chezVermeg);
    }

    @Test
    void moyenneDuDernierAvancementDeChaqueStage() {
        Entreprise ent = entreprise("Vermeg");
        Stage s1 = stage(etudiant("IIT001", null), ent, StatutStage.EN_COURS);
        Stage s2 = stage(etudiant("IIT002", null), ent, StatutStage.EN_COURS);
        avancement(s1, 20);
        avancement(s1, 60);   // derniere declaration du stage 1
        avancement(s2, 40);   // derniere declaration du stage 2

        assertEquals(50.0, avancementRepository.moyenneDernierAvancement().doubleValue(), 0.001);
        assertEquals(60, avancementRepository
                .findFirstByStageIdOrderByDateDeclarationDescIdDesc(s1.getId()).orElseThrow().getPourcentage());
    }
}
