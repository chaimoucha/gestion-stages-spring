package tn.iit.gestionstages.config;

import org.springframework.context.annotation.Profile;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.enums.StatutStage;
import tn.iit.gestionstages.domain.enums.TypeObservation;
import tn.iit.gestionstages.dto.*;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.service.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Donnees de demonstration chargees au demarrage si la base est vide.
 * Passe par les services : les regles metier sont donc aussi testees au lancement.
 */
@Component
@Profile("!rest") // un seul conteneur remplit la base
public class DataInitializer implements CommandLineRunner {

    private final EtudiantRepository etudiantRepository;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;
    private final StageService stageService;
    private final EtapeProgressionService etapeService;
    private final ReunionSuiviService reunionService;
    private final ObservationService observationService;
    private final AvancementService avancementService;
    private final LivrableService livrableService;

    public DataInitializer(EtudiantRepository etudiantRepository,
                           EtudiantService etudiantService,
                           EnseignantService enseignantService,
                           EntrepriseService entrepriseService,
                           StageService stageService,
                           EtapeProgressionService etapeService,
                           ReunionSuiviService reunionService,
                           ObservationService observationService,
                           AvancementService avancementService,
                           LivrableService livrableService) {
        this.etudiantRepository = etudiantRepository;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
        this.stageService = stageService;
        this.etapeService = etapeService;
        this.reunionService = reunionService;
        this.observationService = observationService;
        this.avancementService = avancementService;
        this.livrableService = livrableService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (etudiantRepository.count() > 0) {
            return;
        }

        // Enseignants
        EnseignantResponse zayani = enseignantService.create(new EnseignantRequest(
                "Zayani", "Mohamed", "mohamed.zayani@iit.tn", "Maître assistant", "Informatique"));
        EnseignantResponse benali = enseignantService.create(new EnseignantRequest(
                "Ben Ali", "Sana", "sana.benali@iit.tn", "Maître de conférences", "Informatique"));

        // Entreprises
        EntrepriseResponse vermeg = entrepriseService.create(new EntrepriseRequest(
                "Vermeg", "Logiciel financier", "Centre urbain Nord", "Tunis", "rh@vermeg.com", "71000000"));
        EntrepriseResponse telnet = entrepriseService.create(new EntrepriseRequest(
                "Telnet", "Ingénierie et télécoms", "Route de Tunis", "Sfax", "contact@telnet.tn", "74000000"));
        entrepriseService.create(new EntrepriseRequest(
                "Sofrecom", "Conseil télécoms", "Les Berges du Lac", "Tunis", "stages@sofrecom.tn", "71111111"));

        // Etudiants
        EtudiantResponse amira = etudiantService.create(new EtudiantRequest(
                "IIT2026001", "Trabelsi", "Amira", "amira.trabelsi@iit.tn", "Génie logiciel", "3e année"));
        EtudiantResponse youssef = etudiantService.create(new EtudiantRequest(
                "IIT2026002", "Gharbi", "Youssef", "youssef.gharbi@iit.tn", "Génie logiciel", "3e année"));
        EtudiantResponse nour = etudiantService.create(new EtudiantRequest(
                "IIT2026003", "Kammoun", "Nour", "nour.kammoun@iit.tn", "Réseaux", "3e année"));
        etudiantService.create(new EtudiantRequest(
                "IIT2026004", "Masmoudi", "Ahmed", "ahmed.masmoudi@iit.tn", "Réseaux", "3e année"));

        // Affectations
        etudiantService.affecterEncadrant(amira.id(), zayani.id());
        etudiantService.affecterEncadrant(youssef.id(), zayani.id());
        etudiantService.affecterEncadrant(nour.id(), benali.id());

        // Stages
        LocalDate debut = LocalDate.of(2027, 2, 1);
        StageResponse stageAmira = stageService.create(new StageRequest(
                "Plateforme de suivi des réclamations clients", "Application Spring Boot et Angular",
                debut, debut.plusMonths(4), "M. Karim Haddad", amira.id(), vermeg.id()));
        StageResponse stageYoussef = stageService.create(new StageRequest(
                "Tableau de bord de supervision réseau", "Collecte de métriques et visualisation",
                debut, debut.plusMonths(4), "Mme Ines Sellami", youssef.id(), telnet.id()));
        stageService.create(new StageRequest(
                "Automatisation des tests d'intégration", "Mise en place d'une chaîne CI",
                debut.plusWeeks(2), debut.plusMonths(4), "M. Walid Jlassi", nour.id(), telnet.id()));

        stageService.changerStatut(stageAmira.id(), StatutStage.EN_COURS);
        stageService.changerStatut(stageYoussef.id(), StatutStage.EN_COURS);

        // Etapes du stage d'Amira
        EtapeResponse e1 = etapeService.create(stageAmira.id(), new EtapeRequest(
                "Analyse des besoins", "Cahier des charges validé par l'entreprise", 1, debut.plusWeeks(3)));
        etapeService.create(stageAmira.id(), new EtapeRequest(
                "Conception", "Diagrammes UML et architecture", 2, debut.plusWeeks(6)));
        etapeService.create(stageAmira.id(), new EtapeRequest(
                "Réalisation", "Développement des fonctionnalités", 3, debut.plusWeeks(14)));
        etapeService.create(stageAmira.id(), new EtapeRequest(
                "Rapport et soutenance", "Rédaction et préparation", 4, debut.plusMonths(4)));

        etapeService.soumettre(e1.id(), amira.id());
        etapeService.valider(e1.id(), zayani.id(), new ValidationEtapeRequest(true, "Bon travail d'analyse."));

        // Suivi
        avancementService.declarer(stageAmira.id(), amira.id(), new AvancementRequest(
                "Analyse terminée, début de la conception.", 25, e1.id()));
        avancementService.declarer(stageYoussef.id(), youssef.id(), new AvancementRequest(
                "Installation de l'environnement de supervision.", 10, null));

        ReunionResponse reunion = reunionService.planifier(stageAmira.id(), zayani.id(), new ReunionRequest(
                LocalDateTime.of(2027, 2, 20, 10, 0), "Salle B12", "Point sur l'analyse des besoins"));
        reunionService.enregistrerCompteRendu(reunion.id(), zayani.id(),
                new CompteRenduRequest("Analyse validée. Démarrer la conception UML."));
        reunionService.planifier(stageAmira.id(), zayani.id(), new ReunionRequest(
                LocalDateTime.now().plusDays(7).withHour(14).withMinute(0).withSecond(0).withNano(0),
                "Google Meet", "Revue des diagrammes de classes"));

        observationService.ajouter(stageAmira.id(), zayani.id(), new ObservationRequest(
                "Pensez à documenter les choix d'architecture dans le rapport.", TypeObservation.RECOMMANDATION));

        livrableService.deposer(stageAmira.id(), amira.id(), new LivrableRequest(
                "Cahier des charges", "Version validée par le tuteur",
                "https://github.com/exemple/cahier-des-charges"));
    }
}
