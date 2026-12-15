package tn.iit.gestionstages.web.mvc.fake;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import tn.iit.gestionstages.domain.enums.StatutStage;
import tn.iit.gestionstages.dto.EntrepriseResponse;
import tn.iit.gestionstages.dto.EtudiantResponse;
import tn.iit.gestionstages.dto.StageRequest;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.dto.StatistiquesResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.StageService;

/** TEMPORAIRE : à supprimer quand l'implémentation de Chaima sera dans main. */
@Service
public class FakeStageService implements StageService {

    private static final Map<StatutStage, Set<StatutStage>> TRANSITIONS = Map.of(
            StatutStage.EN_ATTENTE, Set.of(StatutStage.EN_COURS, StatutStage.ANNULE),
            StatutStage.EN_COURS, Set.of(StatutStage.TERMINE, StatutStage.ANNULE),
            StatutStage.TERMINE, Set.of(StatutStage.VALIDE));

    private final List<StageResponse> stages = new ArrayList<>();
    private final AtomicLong sequence = new AtomicLong();
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;

    public FakeStageService(EtudiantService etudiantService, EnseignantService enseignantService,
                            EntrepriseService entrepriseService) {
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
        stages.add(construire(sequence.incrementAndGet(),
                new StageRequest("Application de gestion des congés", "Spring Boot et Angular",
                        LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 30), "Karim Jaziri", 1L, 1L),
                StatutStage.EN_COURS, 40));
    }

    private StageResponse construire(Long id, StageRequest r, StatutStage statut, int pourcentage) {
        EtudiantResponse et = etudiantService.findById(r.etudiantId());
        EntrepriseResponse en = entrepriseService.findById(r.entrepriseId());
        return new StageResponse(id, r.sujet(), r.description(), r.dateDebut(), r.dateFin(),
                r.tuteurEntreprise(), statut, et.id(), et.prenom() + " " + et.nom(),
                en.id(), en.nom(), et.encadrantId(), et.encadrantNomComplet(), pourcentage);
    }

    private StageResponse avecStatut(StageResponse s, StatutStage statut) {
        return new StageResponse(s.id(), s.sujet(), s.description(), s.dateDebut(), s.dateFin(),
                s.tuteurEntreprise(), statut, s.etudiantId(), s.etudiantNomComplet(),
                s.entrepriseId(), s.entrepriseNom(), s.encadrantId(), s.encadrantNomComplet(),
                s.pourcentageAvancement());
    }

    private void verifier(Long idStage, StageRequest r) {
        if (!r.dateFin().isAfter(r.dateDebut())) {
            throw new BusinessException("La date de fin doit être après la date de début");
        }
        boolean dejaUnStage = stages.stream()
                .anyMatch(s -> s.etudiantId().equals(r.etudiantId()) && !s.id().equals(idStage));
        if (dejaUnStage) {
            throw new BusinessException("Cet étudiant a déjà un stage");
        }
    }

    @Override
    public List<StageResponse> findAll(StatutStage statut) {
        return stages.stream().filter(s -> statut == null || s.statut() == statut).toList();
    }

    @Override
    public StageResponse findById(Long id) {
        return stages.stream().filter(s -> s.id().equals(id)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Stage", id));
    }

    @Override
    public StageResponse create(StageRequest r) {
        verifier(null, r);
        StageResponse s = construire(sequence.incrementAndGet(), r, StatutStage.EN_ATTENTE, 0);
        stages.add(s);
        return s;
    }

    @Override
    public StageResponse update(Long id, StageRequest r) {
        StageResponse old = findById(id);
        verifier(id, r);
        StageResponse s = construire(id, r, old.statut(), old.pourcentageAvancement());
        stages.set(stages.indexOf(old), s);
        return s;
    }

    @Override
    public void delete(Long id) {
        stages.remove(findById(id));
    }

    @Override
    public StageResponse findByEtudiant(Long etudiantId) {
        return stages.stream().filter(s -> s.etudiantId().equals(etudiantId)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Stage de l'etudiant", etudiantId));
    }

    @Override
    public List<StageResponse> findByEncadrant(Long enseignantId) {
        return stages.stream().filter(s -> enseignantId.equals(s.encadrantId())).toList();
    }

    @Override
    public List<StageResponse> findByEntreprise(Long entrepriseId) {
        return stages.stream().filter(s -> s.entrepriseId().equals(entrepriseId)).toList();
    }

    @Override
    public StageResponse changerStatut(Long id, StatutStage nouveauStatut) {
        StageResponse old = findById(id);
        if (!TRANSITIONS.getOrDefault(old.statut(), Set.of()).contains(nouveauStatut)) {
            throw new BusinessException("Transition interdite : " + old.statut() + " vers " + nouveauStatut);
        }
        StageResponse s = avecStatut(old, nouveauStatut);
        stages.set(stages.indexOf(old), s);
        return s;
    }

    @Override
    public StatistiquesResponse getStatistiques() {
        Map<StatutStage, Long> parStatut = new EnumMap<>(StatutStage.class);
        for (StatutStage st : StatutStage.values()) {
            parStatut.put(st, stages.stream().filter(s -> s.statut() == st).count());
        }
        Map<String, Long> parEntreprise = stages.stream()
                .collect(Collectors.groupingBy(StageResponse::entrepriseNom, Collectors.counting()));
        List<EtudiantResponse> etudiants = etudiantService.findAll();
        long sansEncadrant = etudiants.stream().filter(e -> e.encadrantId() == null).count();
        long sansStage = etudiants.stream()
                .filter(e -> stages.stream().noneMatch(s -> s.etudiantId().equals(e.id()))).count();
        double moyenne = stages.stream().mapToInt(StageResponse::pourcentageAvancement).average().orElse(0);
        return new StatistiquesResponse(stages.size(), etudiants.size(),
                enseignantService.findAll().size(), entrepriseService.findAll().size(),
                parStatut, parEntreprise, sansEncadrant, sansStage, moyenne);
    }
}