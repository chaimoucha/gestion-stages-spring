package tn.iit.gestionstages.web.mvc.fake;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import tn.iit.gestionstages.dto.EnseignantResponse;
import tn.iit.gestionstages.dto.EtudiantRequest;
import tn.iit.gestionstages.dto.EtudiantResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EtudiantService;

/** TEMPORAIRE : à supprimer quand l'implémentation de Chaima sera dans main. */
@Service
public class FakeEtudiantService implements EtudiantService {

    private final List<EtudiantResponse> etudiants = new ArrayList<>();
    private final AtomicLong sequence = new AtomicLong();
    private final EnseignantService enseignantService;

    public FakeEtudiantService(EnseignantService enseignantService) {
        this.enseignantService = enseignantService;
        etudiants.add(new EtudiantResponse(sequence.incrementAndGet(), "E001", "Ben Ali", "Sami",
                "sami@iit.tn", "Génie logiciel", "3e année", 1L, "Mohamed Trabelsi", null));
        etudiants.add(new EtudiantResponse(sequence.incrementAndGet(), "E002", "Gharbi", "Ines",
                "ines@iit.tn", "Génie logiciel", "3e année", null, null, null));
    }

    @Override
    public List<EtudiantResponse> findAll() {
        return List.copyOf(etudiants);
    }

    @Override
    public EtudiantResponse findById(Long id) {
        return etudiants.stream().filter(e -> e.id().equals(id)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Etudiant", id));
    }

    @Override
    public EtudiantResponse create(EtudiantRequest r) {
        if (etudiants.stream().anyMatch(e -> e.matricule().equals(r.matricule()))) {
            throw new BusinessException("Ce matricule existe déjà");
        }
        EtudiantResponse e = new EtudiantResponse(sequence.incrementAndGet(), r.matricule(), r.nom(),
                r.prenom(), r.email(), r.filiere(), r.niveau(), null, null, null);
        etudiants.add(e);
        return e;
    }

    @Override
    public EtudiantResponse update(Long id, EtudiantRequest r) {
        EtudiantResponse old = findById(id);
        EtudiantResponse e = new EtudiantResponse(id, r.matricule(), r.nom(), r.prenom(), r.email(),
                r.filiere(), r.niveau(), old.encadrantId(), old.encadrantNomComplet(), old.stageId());
        etudiants.set(etudiants.indexOf(old), e);
        return e;
    }

    @Override
    public void delete(Long id) {
        EtudiantResponse e = findById(id);
        if (e.stageId() != null) {
            throw new BusinessException("Cet étudiant a déjà un stage");
        }
        etudiants.remove(e);
    }

    @Override
    public EtudiantResponse affecterEncadrant(Long etudiantId, Long enseignantId) {
        EtudiantResponse old = findById(etudiantId);
        EnseignantResponse ens = enseignantService.findById(enseignantId);
        EtudiantResponse e = new EtudiantResponse(old.id(), old.matricule(), old.nom(), old.prenom(),
                old.email(), old.filiere(), old.niveau(), enseignantId,
                ens.prenom() + " " + ens.nom(), old.stageId());
        etudiants.set(etudiants.indexOf(old), e);
        return e;
    }

    @Override
    public EtudiantResponse retirerEncadrant(Long etudiantId) {
        EtudiantResponse old = findById(etudiantId);
        EtudiantResponse e = new EtudiantResponse(old.id(), old.matricule(), old.nom(), old.prenom(),
                old.email(), old.filiere(), old.niveau(), null, null, old.stageId());
        etudiants.set(etudiants.indexOf(old), e);
        return e;
    }

    @Override
    public List<EtudiantResponse> findSansEncadrant() {
        return etudiants.stream().filter(e -> e.encadrantId() == null).toList();
    }
}