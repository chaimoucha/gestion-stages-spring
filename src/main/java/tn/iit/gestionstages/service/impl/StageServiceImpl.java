package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.Entreprise;
import tn.iit.gestionstages.domain.Etudiant;
import tn.iit.gestionstages.domain.Stage;
import tn.iit.gestionstages.domain.enums.StatutStage;
import tn.iit.gestionstages.dto.StageRequest;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.dto.StatistiquesResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.*;
import tn.iit.gestionstages.service.StageService;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class StageServiceImpl implements StageService {

    /** Transitions de statut autorisees. */
    private static final Map<StatutStage, Set<StatutStage>> TRANSITIONS = new EnumMap<>(StatutStage.class);

    static {
        TRANSITIONS.put(StatutStage.EN_ATTENTE, EnumSet.of(StatutStage.EN_COURS, StatutStage.ANNULE));
        TRANSITIONS.put(StatutStage.EN_COURS, EnumSet.of(StatutStage.TERMINE, StatutStage.ANNULE));
        TRANSITIONS.put(StatutStage.TERMINE, EnumSet.of(StatutStage.VALIDE));
        TRANSITIONS.put(StatutStage.VALIDE, EnumSet.noneOf(StatutStage.class));
        TRANSITIONS.put(StatutStage.ANNULE, EnumSet.noneOf(StatutStage.class));
    }

    private final StageRepository stageRepository;
    private final EtudiantRepository etudiantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final EnseignantRepository enseignantRepository;
    private final AvancementRepository avancementRepository;

    public StageServiceImpl(StageRepository stageRepository,
                            EtudiantRepository etudiantRepository,
                            EntrepriseRepository entrepriseRepository,
                            EnseignantRepository enseignantRepository,
                            AvancementRepository avancementRepository) {
        this.stageRepository = stageRepository;
        this.etudiantRepository = etudiantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.enseignantRepository = enseignantRepository;
        this.avancementRepository = avancementRepository;
    }

    @Override
    public List<StageResponse> findAll(StatutStage statut) {
        List<Stage> stages = statut == null ? stageRepository.findAll() : stageRepository.findByStatut(statut);
        return stages.stream().map(Mapper::toStageResponse).toList();
    }

    @Override
    public StageResponse findById(Long id) {
        return Mapper.toStageResponse(getStage(id));
    }

    @Override
    @Transactional
    public StageResponse create(StageRequest request) {
        Regles.verifierDates(request.dateDebut(), request.dateFin());
        Etudiant etudiant = getEtudiant(request.etudiantId());
        if (stageRepository.existsByEtudiantId(etudiant.getId())) {
            throw new BusinessException("L'étudiant " + Mapper.nomComplet(etudiant) + " a déjà un stage");
        }
        Entreprise entreprise = getEntreprise(request.entrepriseId());

        Stage stage = new Stage();
        Mapper.copier(request, stage);
        stage.setStatut(StatutStage.EN_ATTENTE);
        stage.setEtudiant(etudiant);
        stage.setEntreprise(entreprise);
        Stage enregistre = stageRepository.save(stage);

        etudiant.setStage(enregistre);
        entreprise.getStages().add(enregistre);
        return Mapper.toStageResponse(enregistre);
    }

    @Override
    @Transactional
    public StageResponse update(Long id, StageRequest request) {
        Stage stage = getStage(id);
        Regles.verifierDates(request.dateDebut(), request.dateFin());

        if (!stage.getEtudiant().getId().equals(request.etudiantId())) {
            Etudiant nouvelEtudiant = getEtudiant(request.etudiantId());
            if (stageRepository.existsByEtudiantId(nouvelEtudiant.getId())) {
                throw new BusinessException("L'étudiant " + Mapper.nomComplet(nouvelEtudiant) + " a déjà un stage");
            }
            stage.getEtudiant().setStage(null);
            stage.setEtudiant(nouvelEtudiant);
            nouvelEtudiant.setStage(stage);
        }
        if (!stage.getEntreprise().getId().equals(request.entrepriseId())) {
            Entreprise nouvelle = getEntreprise(request.entrepriseId());
            stage.getEntreprise().getStages().remove(stage);
            stage.setEntreprise(nouvelle);
            nouvelle.getStages().add(stage);
        }
        Mapper.copier(request, stage);
        return Mapper.toStageResponse(stage);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Stage stage = getStage(id);
        stage.getEtudiant().setStage(null);
        stage.getEntreprise().getStages().remove(stage);
        stageRepository.delete(stage);
    }

    @Override
    public StageResponse findByEtudiant(Long etudiantId) {
        getEtudiant(etudiantId);
        return stageRepository.findByEtudiantId(etudiantId)
                .map(Mapper::toStageResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Stage de l'étudiant", etudiantId));
    }

    @Override
    public List<StageResponse> findByEncadrant(Long enseignantId) {
        if (!enseignantRepository.existsById(enseignantId)) {
            throw new ResourceNotFoundException("Enseignant", enseignantId);
        }
        return stageRepository.findByEtudiantEncadrantId(enseignantId).stream()
                .map(Mapper::toStageResponse).toList();
    }

    @Override
    public List<StageResponse> findByEntreprise(Long entrepriseId) {
        getEntreprise(entrepriseId);
        return stageRepository.findByEntrepriseId(entrepriseId).stream()
                .map(Mapper::toStageResponse).toList();
    }

    @Override
    @Transactional
    public StageResponse changerStatut(Long id, StatutStage nouveauStatut) {
        Stage stage = getStage(id);
        StatutStage actuel = stage.getStatut();
        if (actuel == nouveauStatut) {
            return Mapper.toStageResponse(stage);
        }
        if (!TRANSITIONS.get(actuel).contains(nouveauStatut)) {
            throw new BusinessException("Passage de " + actuel + " à " + nouveauStatut + " interdit");
        }
        stage.setStatut(nouveauStatut);
        return Mapper.toStageResponse(stage);
    }

    @Override
    public StatistiquesResponse getStatistiques() {
        Map<StatutStage, Long> parStatut = new EnumMap<>(StatutStage.class);
        for (StatutStage s : StatutStage.values()) {
            parStatut.put(s, 0L);
        }
        for (Object[] ligne : stageRepository.compterParStatut()) {
            parStatut.put((StatutStage) ligne[0], (Long) ligne[1]);
        }

        Map<String, Long> parEntreprise = new LinkedHashMap<>();
        for (Object[] ligne : stageRepository.compterParEntreprise()) {
            parEntreprise.put((String) ligne[0], (Long) ligne[1]);
        }

        Double moyenne = avancementRepository.moyenneDernierAvancement();
        double avancementMoyen = moyenne == null ? 0.0 : Math.round(moyenne * 10.0) / 10.0;

        return new StatistiquesResponse(
                stageRepository.count(),
                etudiantRepository.count(),
                enseignantRepository.count(),
                entrepriseRepository.count(),
                parStatut,
                parEntreprise,
                etudiantRepository.countByEncadrantIsNull(),
                etudiantRepository.countSansStage(),
                avancementMoyen);
    }

    private Stage getStage(Long id) {
        return stageRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Stage", id));
    }

    private Etudiant getEtudiant(Long id) {
        return etudiantRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Etudiant", id));
    }

    private Entreprise getEntreprise(Long id) {
        return entrepriseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Entreprise", id));
    }
}
