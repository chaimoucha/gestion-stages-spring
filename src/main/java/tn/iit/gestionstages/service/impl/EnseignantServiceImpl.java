package tn.iit.gestionstages.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.Enseignant;
import tn.iit.gestionstages.dto.EnseignantRequest;
import tn.iit.gestionstages.dto.EnseignantResponse;
import tn.iit.gestionstages.dto.EtudiantResponse;
import tn.iit.gestionstages.exception.BusinessException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.service.EnseignantService;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EnseignantServiceImpl implements EnseignantService {

    private final EnseignantRepository enseignantRepository;
    private final EtudiantRepository etudiantRepository;

    public EnseignantServiceImpl(EnseignantRepository enseignantRepository, EtudiantRepository etudiantRepository) {
        this.enseignantRepository = enseignantRepository;
        this.etudiantRepository = etudiantRepository;
    }

    @Override
    public List<EnseignantResponse> findAll() {
        return enseignantRepository.findAll().stream().map(Mapper::toEnseignantResponse).toList();
    }

    @Override
    public EnseignantResponse findById(Long id) {
        return Mapper.toEnseignantResponse(getEnseignant(id));
    }

    @Override
    @Transactional
    public EnseignantResponse create(EnseignantRequest request) {
        if (enseignantRepository.existsByEmail(request.email().trim().toLowerCase())) {
            throw new BusinessException("Un enseignant avec l'email " + request.email() + " existe déjà");
        }
        Enseignant enseignant = new Enseignant();
        Mapper.copier(request, enseignant);
        return Mapper.toEnseignantResponse(enseignantRepository.save(enseignant));
    }

    @Override
    @Transactional
    public EnseignantResponse update(Long id, EnseignantRequest request) {
        Enseignant enseignant = getEnseignant(id);
        enseignantRepository.findByEmail(request.email().trim().toLowerCase())
                .filter(autre -> !autre.getId().equals(id))
                .ifPresent(autre -> {
                    throw new BusinessException("L'email " + request.email() + " est déjà utilisé");
                });
        Mapper.copier(request, enseignant);
        return Mapper.toEnseignantResponse(enseignant);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Enseignant enseignant = getEnseignant(id);
        if (!etudiantRepository.findByEncadrantId(id).isEmpty()) {
            throw new BusinessException("Impossible de supprimer un enseignant qui encadre encore des étudiants");
        }
        enseignantRepository.delete(enseignant);
    }

    @Override
    public List<EtudiantResponse> findEtudiantsAffectes(Long enseignantId) {
        getEnseignant(enseignantId);
        return etudiantRepository.findByEncadrantId(enseignantId).stream()
                .map(Mapper::toEtudiantResponse).toList();
    }

    private Enseignant getEnseignant(Long id) {
        return enseignantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));
    }
}
