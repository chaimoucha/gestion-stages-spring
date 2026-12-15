package tn.iit.gestionstages.web.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import tn.iit.gestionstages.service.EtudiantService;

@Controller
@RequestMapping("/admin/etudiants")
public class AdminEtudiantController {

    private final EtudiantService etudiantService;

    public AdminEtudiantController(EtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("etudiants", etudiantService.findAll());
        return "admin/etudiants/liste";
    }
}