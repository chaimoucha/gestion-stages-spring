package tn.iit.gestionstages.web.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.iit.gestionstages.dto.StageResponse;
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
        return "enseignant/suivi";
    }
}