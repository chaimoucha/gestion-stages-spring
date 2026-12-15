package tn.iit.gestionstages.web.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.ReunionSuiviService;
import tn.iit.gestionstages.service.StageService;

@Controller
@RequestMapping("/enseignant/{enseignantId}")
public class EnseignantController {

    private final EnseignantService enseignantService;
    private final StageService stageService;
    private final ReunionSuiviService reunionService;

    public EnseignantController(EnseignantService enseignantService, StageService stageService,
                                ReunionSuiviService reunionService) {
        this.enseignantService = enseignantService;
        this.stageService = stageService;
        this.reunionService = reunionService;
    }

    @GetMapping("/etudiants")
    public String etudiants(@PathVariable Long enseignantId, Model model) {
        model.addAttribute("enseignant", enseignantService.findById(enseignantId));
        model.addAttribute("etudiants", enseignantService.findEtudiantsAffectes(enseignantId));
        model.addAttribute("stages", stageService.findByEncadrant(enseignantId));
        model.addAttribute("reunions", reunionService.findProchainesParEnseignant(enseignantId));
        return "enseignant/etudiants";
    }
}