package tn.iit.gestionstages.web.mvc;

import org.springframework.context.annotation.Profile;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.iit.gestionstages.domain.enums.StatutEtape;
import tn.iit.gestionstages.domain.enums.StatutStage;
import tn.iit.gestionstages.domain.enums.TypeObservation;
import tn.iit.gestionstages.dto.CompteRenduRequest;
import tn.iit.gestionstages.dto.EtapeRequest;
import tn.iit.gestionstages.dto.EtapeResponse;
import tn.iit.gestionstages.dto.ObservationRequest;
import tn.iit.gestionstages.dto.ReunionRequest;
import tn.iit.gestionstages.dto.StageResponse;
import tn.iit.gestionstages.dto.ValidationEtapeRequest;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.service.AvancementService;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EtapeProgressionService;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ReunionSuiviService;
import tn.iit.gestionstages.service.StageService;

@Controller
@Profile("!rest") // absent du conteneur REST/CSR
@RequestMapping("/enseignant/{enseignantId}")
public class EnseignantController {

    private final EnseignantService enseignantService;
    private final StageService stageService;
    private final ReunionSuiviService reunionService;
    private final EtapeProgressionService etapeService;
    private final ObservationService observationService;
    private final AvancementService avancementService;
    private final LivrableService livrableService;

    public EnseignantController(EnseignantService enseignantService, StageService stageService,
                                ReunionSuiviService reunionService, EtapeProgressionService etapeService,
                                ObservationService observationService, AvancementService avancementService,
                                LivrableService livrableService) {
        this.enseignantService = enseignantService;
        this.stageService = stageService;
        this.reunionService = reunionService;
        this.etapeService = etapeService;
        this.observationService = observationService;
        this.avancementService = avancementService;
        this.livrableService = livrableService;
    }

    /* ---------- Outils ---------- */

    /** Onglets de la page de suivi. */
    private static final Set<String> ONGLETS =
            Set.of("etapes", "reunions", "observations", "avancements", "livrables");

    /** Retour à la page de suivi, sur l'onglet où l'action a été faite. */
    private String retourSuivi(Long enseignantId, Long stageId, String onglet) {
        return "redirect:/enseignant/" + enseignantId + "/stages/" + stageId + "?onglet=" + onglet;
    }

    private String messageErreurs(BindingResult br) {
        return br.getAllErrors().stream()
                .map(e -> e instanceof FieldError fe ? fe.getField() + " : " + fe.getDefaultMessage()
                                                     : e.getDefaultMessage())
                .collect(Collectors.joining(", "));
    }

    /* ---------- Pages ---------- */

    /** Une étape soumise qui attend la validation de l'enseignant. */
    public record EtapeAValider(Long stageId, String etudiant, String titre) { }

    /** Données communes aux pages de l'espace enseignant. */
    private void espace(Long enseignantId, Model model) {
        model.addAttribute("enseignant", enseignantService.findById(enseignantId));
        model.addAttribute("etudiants", enseignantService.findEtudiantsAffectes(enseignantId));
        model.addAttribute("stages", stageService.findByEncadrant(enseignantId));
        model.addAttribute("reunions", reunionService.findProchainesParEnseignant(enseignantId));
    }

    /** Tableau de bord : chiffres clés, graphiques et tâches à traiter. */
    @GetMapping("/tableau-de-bord")
    public String tableauDeBord(@PathVariable Long enseignantId, Model model) {
        espace(enseignantId, model);
        List<StageResponse> stages = stageService.findByEncadrant(enseignantId);

        Map<StatutStage, Long> stagesParStatut = new EnumMap<>(StatutStage.class);
        for (StatutStage st : StatutStage.values()) {
            long n = stages.stream().filter(x -> x.statut() == st).count();
            if (n > 0) {
                stagesParStatut.put(st, n);
            }
        }

        Map<StatutEtape, Long> etapesParStatut = new EnumMap<>(StatutEtape.class);
        for (StatutEtape st : StatutEtape.values()) {
            etapesParStatut.put(st, 0L);
        }
        List<EtapeAValider> aValider = new ArrayList<>();
        for (StageResponse stage : stages) {
            for (EtapeResponse e : etapeService.findByStage(stage.id())) {
                etapesParStatut.merge(e.statut(), 1L, Long::sum);
                if (e.statut() == StatutEtape.SOUMISE) {
                    aValider.add(new EtapeAValider(stage.id(), stage.etudiantNomComplet(), e.titre()));
                }
            }
        }
        long totalEtapes = etapesParStatut.values().stream().mapToLong(Long::longValue).sum();

        model.addAttribute("stagesParStatut", stagesParStatut);
        model.addAttribute("etapesParStatut", etapesParStatut);
        model.addAttribute("totalEtapes", totalEtapes);
        model.addAttribute("etapesAValider", aValider);
        model.addAttribute("avancementMoyen",
                stages.stream().mapToInt(StageResponse::pourcentageAvancement).average().orElse(0));
        return "enseignant/tableau-de-bord";
    }

    @GetMapping("/etudiants")
    public String etudiants(@PathVariable Long enseignantId, Model model) {
        espace(enseignantId, model);
        return "enseignant/etudiants";
    }

    @GetMapping("/stages")
    public String stages(@PathVariable Long enseignantId, Model model) {
        espace(enseignantId, model);
        return "enseignant/stages";
    }

    @GetMapping("/reunions")
    public String reunions(@PathVariable Long enseignantId, Model model) {
        espace(enseignantId, model);
        return "enseignant/reunions";
    }

    @GetMapping("/stages/{stageId}")
    public String suivi(@PathVariable Long enseignantId, @PathVariable Long stageId,
                        @RequestParam(defaultValue = "etapes") String onglet,
                        Model model, RedirectAttributes ra) {
        StageResponse stage = stageService.findById(stageId);
        if (!enseignantId.equals(stage.encadrantId())) {
            ra.addFlashAttribute("erreur", "Vous n'êtes pas l'encadrant de ce stage");
            return "redirect:/enseignant/" + enseignantId + "/stages";
        }
        model.addAttribute("enseignantId", enseignantId);
        model.addAttribute("stage", stage);
        List<EtapeResponse> etapes = etapeService.findByStage(stageId);
        model.addAttribute("onglet", ONGLETS.contains(onglet) ? onglet : "etapes");
        model.addAttribute("etapes", etapes);
        model.addAttribute("etapesAValider",
                etapes.stream().filter(e -> e.statut() == StatutEtape.SOUMISE).count());
        model.addAttribute("reunions", reunionService.findByStage(stageId));
        model.addAttribute("observations", observationService.findByStage(stageId));
        model.addAttribute("avancements", avancementService.findByStage(stageId));
        model.addAttribute("livrables", livrableService.findByStage(stageId));
        model.addAttribute("typesObservation", TypeObservation.values());
        return "enseignant/suivi";
    }

    /* ---------- Réunions ---------- */

    @PostMapping("/stages/{stageId}/reunions")
    public String planifierReunion(@PathVariable Long enseignantId, @PathVariable Long stageId,
                                   @Valid ReunionRequest req, BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            ra.addFlashAttribute("erreur", messageErreurs(br));
        } else {
            try {
                reunionService.planifier(stageId, enseignantId, req);
                ra.addFlashAttribute("message", "Réunion planifiée");
            } catch (BusinessException e) {
                ra.addFlashAttribute("erreur", e.getMessage());
            }
        }
        return retourSuivi(enseignantId, stageId, "reunions");
    }

    @PostMapping("/reunions/{id}/compte-rendu")
    public String compteRendu(@PathVariable Long enseignantId, @PathVariable Long id,
                              @Valid CompteRenduRequest req, BindingResult br, RedirectAttributes ra) {
        Long stageId = reunionService.findById(id).stageId();
        if (br.hasErrors()) {
            ra.addFlashAttribute("erreur", messageErreurs(br));
        } else {
            try {
                reunionService.enregistrerCompteRendu(id, enseignantId, req);
                ra.addFlashAttribute("message", "Compte rendu enregistré");
            } catch (BusinessException e) {
                ra.addFlashAttribute("erreur", e.getMessage());
            }
        }
        return retourSuivi(enseignantId, stageId, "reunions");
    }

    /** Modifier (déplacer) une réunion encore PLANIFIEE. Le service refuse sinon (BusinessException). */
    @PostMapping("/reunions/{id}/modifier")
    public String modifierReunion(@PathVariable Long enseignantId, @PathVariable Long id,
                                  @Valid ReunionRequest req, BindingResult br, RedirectAttributes ra) {
        Long stageId = reunionService.findById(id).stageId();
        if (br.hasErrors()) {
            ra.addFlashAttribute("erreur", messageErreurs(br));
        } else {
            try {
                reunionService.update(id, enseignantId, req);
                ra.addFlashAttribute("message", "Réunion modifiée");
            } catch (BusinessException e) {
                ra.addFlashAttribute("erreur", e.getMessage());
            }
        }
        return retourSuivi(enseignantId, stageId, "reunions");
    }

    @PostMapping("/reunions/{id}/annuler")
    public String annulerReunion(@PathVariable Long enseignantId, @PathVariable Long id,
                                 RedirectAttributes ra) {
        Long stageId = reunionService.findById(id).stageId();
        try {
            reunionService.annuler(id, enseignantId);
            ra.addFlashAttribute("message", "Réunion annulée");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return retourSuivi(enseignantId, stageId, "reunions");
    }

    /* ---------- Observations ---------- */

    @PostMapping("/stages/{stageId}/observations")
    public String ajouterObservation(@PathVariable Long enseignantId, @PathVariable Long stageId,
                                     @Valid ObservationRequest req, BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            ra.addFlashAttribute("erreur", messageErreurs(br));
        } else {
            try {
                observationService.ajouter(stageId, enseignantId, req);
                ra.addFlashAttribute("message", "Observation ajoutée");
            } catch (BusinessException e) {
                ra.addFlashAttribute("erreur", e.getMessage());
            }
        }
        return retourSuivi(enseignantId, stageId, "observations");
    }

    /* ---------- Étapes ---------- */

    @PostMapping("/stages/{stageId}/etapes")
    public String creerEtape(@PathVariable Long enseignantId, @PathVariable Long stageId,
                             @Valid EtapeRequest req, BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            ra.addFlashAttribute("erreur", messageErreurs(br));
        } else {
            try {
                etapeService.create(stageId, req);
                ra.addFlashAttribute("message", "Étape créée");
            } catch (BusinessException e) {
                ra.addFlashAttribute("erreur", e.getMessage());
            }
        }
        return retourSuivi(enseignantId, stageId, "etapes");
    }

    @PostMapping("/etapes/{id}/validation")
    public String validerEtape(@PathVariable Long enseignantId, @PathVariable Long id,
                               @Valid ValidationEtapeRequest req, BindingResult br, RedirectAttributes ra) {
        Long stageId = etapeService.findById(id).stageId();
        if (br.hasErrors()) {
            ra.addFlashAttribute("erreur", messageErreurs(br));
        } else {
            try {
                etapeService.valider(id, enseignantId, req);
                ra.addFlashAttribute("message", req.validee() ? "Étape validée" : "Étape rejetée");
            } catch (BusinessException e) {
                ra.addFlashAttribute("erreur", e.getMessage());
            }
        }
        return retourSuivi(enseignantId, stageId, "etapes");
    }
}