package tn.iit.gestionstages.web.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.iit.gestionstages.dto.EtudiantRequest;
import tn.iit.gestionstages.exception.BusinessException;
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

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("etudiant", new EtudiantRequest("", "", "", "", "", ""));
        return "admin/etudiants/formulaire";
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("etudiant") EtudiantRequest req,
                        BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) {
            return "admin/etudiants/formulaire";
        }
        try {
            etudiantService.create(req);
        } catch (BusinessException e) {
            br.reject("metier", e.getMessage());
            return "admin/etudiants/formulaire";
        }
        ra.addFlashAttribute("message", "Étudiant ajouté");
        return "redirect:/admin/etudiants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            etudiantService.delete(id);
            ra.addFlashAttribute("message", "Étudiant supprimé");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/etudiants";
    }
}