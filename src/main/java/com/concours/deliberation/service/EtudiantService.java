package com.concours.deliberation.service;

import com.concours.deliberation.model.Etudiant;
import com.concours.deliberation.repository.EtudiantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EtudiantService {
    @Autowired
    private EtudiantRepository etudiantRepository;

    public EtudiantService(EtudiantRepository etudiantRepository) {
        this.etudiantRepository = etudiantRepository;
    }

    public String create(Etudiant etudiant) {
        etudiantRepository.save(etudiant);
        return "Etudiant(e) créé(e)";
    }

    public List<Etudiant> getAll() {
        return etudiantRepository.findAll();
    }

    public Optional<Etudiant> getById(String id) {
        return etudiantRepository.findById(id);
    }

    public String update(Etudiant etudiant) {
        etudiantRepository.findById(etudiant.getMatricule()).map(e -> {
            e.setNom(etudiant.getNom());
            e.setPrenom(etudiant.getPrenom());
            e.setEmail(etudiant.getEmail());
            e.setConcoursId(etudiant.getConcoursId());
            return etudiantRepository.save(e);
        }).orElseThrow(() -> new RuntimeException("Etudiant(e) non trouvé(e)"));
        return "Etudiant(e) modifié(e)";
    }

    public String delete(String id) {
        etudiantRepository.deleteById(id);
        return "Etudiant(e) supprimé(e)";
    }
}
