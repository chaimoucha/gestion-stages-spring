package tn.iit.gestionstages.web.mvc.fake;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import tn.iit.gestionstages.dto.EnseignantRequest;
import tn.iit.gestionstages.dto.EnseignantResponse;
import tn.iit.gestionstages.dto.EtudiantResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.EnseignantService;
import org.springframework.context.annotation.Lazy;
import tn.iit.gestionstages.service.EtudiantService;

/** TEMPORAIRE : à supprimer quand l'implémentation de Chaima sera dans main. */
@Service
public class FakeEnseignantService implements EnseignantService {

    private final List<EnseignantResponse> enseignants = new ArrayList<>();
    private final AtomicLong sequence = new AtomicLong();
    private final EtudiantService etudiantService;

    public FakeEnseignantService(@Lazy EtudiantService etudiantService) {
    	this.etudiantService = etudiantService;
        enseignants.add(new EnseignantResponse(sequence.incrementAndGet(), "Trabelsi", "Mohamed",
                "m.trabelsi@iit.tn", "Maître assistant", "Informatique", 1));
        enseignants.add(new EnseignantResponse(sequence.incrementAndGet(), "Mansouri", "Leila",
                "l.mansouri@iit.tn", "Professeur", "Informatique", 0));
    }

    @Override
    public List<EnseignantResponse> findAll() {
        return List.copyOf(enseignants);
    }

    @Override
    public EnseignantResponse findById(Long id) {
        return enseignants.stream().filter(e -> e.id().equals(id)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));
    }

    @Override
    public EnseignantResponse create(EnseignantRequest r) {
        if (enseignants.stream().anyMatch(e -> e.email().equalsIgnoreCase(r.email()))) {
            throw new BusinessException("Cet email existe déjà");
        }
        EnseignantResponse e = new EnseignantResponse(sequence.incrementAndGet(), r.nom(), r.prenom(),
                r.email(), r.grade(), r.departement(), 0);
        enseignants.add(e);
        return e;
    }

    @Override
    public EnseignantResponse update(Long id, EnseignantRequest r) {
        EnseignantResponse old = findById(id);
        if (enseignants.stream().anyMatch(e -> !e.id().equals(id) && e.email().equalsIgnoreCase(r.email()))) {
            throw new BusinessException("Cet email appartient à un autre enseignant");
        }
        EnseignantResponse e = new EnseignantResponse(id, r.nom(), r.prenom(), r.email(), r.grade(),
                r.departement(), old.nombreEtudiants());
        enseignants.set(enseignants.indexOf(old), e);
        return e;
    }

    @Override
    public void delete(Long id) {
        EnseignantResponse e = findById(id);
        if (e.nombreEtudiants() > 0) {
            throw new BusinessException("Cet enseignant encadre encore des étudiants");
        }
        enseignants.remove(e);
    }

    @Override
    public List<EtudiantResponse> findEtudiantsAffectes(Long enseignantId) {
        findById(enseignantId);
        return etudiantService.findAll().stream()
                .filter(e -> enseignantId.equals(e.encadrantId()))
                .toList();
    }
}