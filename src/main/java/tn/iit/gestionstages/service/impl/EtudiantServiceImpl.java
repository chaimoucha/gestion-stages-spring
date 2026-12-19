package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.Enseignant;
import tn.iit.gestionstages.domain.Etudiant;
import tn.iit.gestionstages.dto.EtudiantRequest;
import tn.iit.gestionstages.dto.EtudiantResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.service.EtudiantService;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EtudiantServiceImpl implements EtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;

    public EtudiantServiceImpl(EtudiantRepository etudiantRepository, EnseignantRepository enseignantRepository) {
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
    }

    @Override
    public List<EtudiantResponse> findAll() {
        return etudiantRepository.findAll().stream().map(Mapper::toEtudiantResponse).toList();
    }

    @Override
    public EtudiantResponse findById(Long id) {
        return Mapper.toEtudiantResponse(getEtudiant(id));
    }

    @Override
    @Transactional
    public EtudiantResponse create(EtudiantRequest request) {
        if (etudiantRepository.existsByMatricule(request.matricule().trim())) {
            throw new BusinessException("Un étudiant avec le matricule " + request.matricule() + " existe déjà");
        }
        if (etudiantRepository.existsByEmail(request.email().trim().toLowerCase())) {
            throw new BusinessException("Un étudiant avec l'email " + request.email() + " existe déjà");
        }
        Etudiant etudiant = new Etudiant();
        Mapper.copier(request, etudiant);
        return Mapper.toEtudiantResponse(etudiantRepository.save(etudiant));
    }

    @Override
    @Transactional
    public EtudiantResponse update(Long id, EtudiantRequest request) {
        Etudiant etudiant = getEtudiant(id);
        etudiantRepository.findByMatricule(request.matricule().trim())
                .filter(autre -> !autre.getId().equals(id))
                .ifPresent(autre -> {
                    throw new BusinessException("Le matricule " + request.matricule() + " est déjà utilisé");
                });
        etudiantRepository.findByEmail(request.email().trim().toLowerCase())
                .filter(autre -> !autre.getId().equals(id))
                .ifPresent(autre -> {
                    throw new BusinessException("L'email " + request.email() + " est déjà utilisé");
                });
        Mapper.copier(request, etudiant);
        return Mapper.toEtudiantResponse(etudiant);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Etudiant etudiant = getEtudiant(id);
        if (etudiant.getStage() != null) {
            throw new BusinessException("Impossible de supprimer un étudiant qui a un stage");
        }
        if (etudiant.getEncadrant() != null) {
            etudiant.getEncadrant().getEtudiants().remove(etudiant);
        }
        etudiantRepository.delete(etudiant);
    }

    @Override
    @Transactional
    public EtudiantResponse affecterEncadrant(Long etudiantId, Long enseignantId) {
        Etudiant etudiant = getEtudiant(etudiantId);
        Enseignant enseignant = enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", enseignantId));
        if (etudiant.getEncadrant() != null) {
            etudiant.getEncadrant().getEtudiants().remove(etudiant);
        }
        etudiant.setEncadrant(enseignant);
        enseignant.getEtudiants().add(etudiant);
        return Mapper.toEtudiantResponse(etudiant);
    }

    @Override
    @Transactional
    public EtudiantResponse retirerEncadrant(Long etudiantId) {
        Etudiant etudiant = getEtudiant(etudiantId);
        if (etudiant.getEncadrant() != null) {
            etudiant.getEncadrant().getEtudiants().remove(etudiant);
            etudiant.setEncadrant(null);
        }
        return Mapper.toEtudiantResponse(etudiant);
    }

    @Override
    public List<EtudiantResponse> findSansEncadrant() {
        return etudiantRepository.findByEncadrantIsNull().stream().map(Mapper::toEtudiantResponse).toList();
    }

    private Etudiant getEtudiant(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etudiant", id));
    }
}
