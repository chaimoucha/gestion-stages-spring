package tn.iit.gestionstages.web.mvc;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import tn.iit.gestionstages.service.StageService;

@Controller
@Profile("!rest") // absent du conteneur REST/CSR
public class AdminTableauDeBordController {

    private final StageService stageService;

    public AdminTableauDeBordController(StageService stageService) {
        this.stageService = stageService;
    }

    @GetMapping("/admin")
    public String tableauDeBord(Model model) {
        model.addAttribute("stats", stageService.getStatistiques());
        return "admin/tableau-de-bord";
    }
}