package tn.iit.gestionstages.web.mvc;

import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.iit.gestionstages.domain.enums.TypeObservation;
import tn.iit.gestionstages.dto.CompteRenduRequest;
import tn.iit.gestionstages.dto.EtapeRequest;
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

    private String retourSuivi(Long enseignantId, Long stageId) {
        return "redirect:/enseignant/" + enseignantId + "/stages/" + stageId;
    }

    private String messageErreurs(BindingResult br) {
        return br.getAllErrors().stream()
                .map(e -> e instanceof FieldError fe ? fe.getField() + " : " + fe.getDefaultMessage()
                                                     : e.getDefaultMessage())
                .collect(Collectors.joining(", "));
    }

    /* ---------- Pages ---------- */

    @GetMapping("/etudiants")
    public String etudiants(@PathVariable Long enseignantId, Model model) {
        model.addAttribute("enseignant", enseignantService.findById(enseignantId));
        model.addAttribute("etudiants", enseignantService.findEtudiantsAffectes(enseignantId));
        model.addAttribute("stages", stageService.findByEncadrant(enseignantId));
        model.addAttribute("reunions", reunionService.findProchainesParEnseignant(enseignantId));
        return "enseignant/etudiants";
    }

    @GetMapping("/stages/{stageId}")
    public String suivi(@PathVariable Long enseignantId, @PathVariable Long stageId,
                        Model model, RedirectAttributes ra) {
        StageResponse stage = stageService.findById(stageId);
        if (!enseignantId.equals(stage.encadrantId())) {
            ra.addFlashAttribute("erreur", "Vous n'êtes pas l'encadrant de ce stage");
            return "redirect:/enseignant/" + enseignantId + "/etudiants";
        }
        model.addAttribute("enseignantId", enseignantId);
        model.addAttribute("stage", stage);
        model.addAttribute("etapes", etapeService.findByStage(stageId));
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
        return retourSuivi(enseignantId, stageId);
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
        return retourSuivi(enseignantId, stageId);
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
        return retourSuivi(enseignantId, stageId);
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
        return retourSuivi(enseignantId, stageId);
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
        return retourSuivi(enseignantId, stageId);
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
        return retourSuivi(enseignantId, stageId);
    }
}