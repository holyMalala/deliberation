package com.concours.deliberation.service;

import com.concours.deliberation.model.Matiere;
import com.concours.deliberation.repository.MatiereRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MatiereService {
    @Autowired
    private MatiereRepository matiereRepository;

    public MatiereService(MatiereRepository matiereRepository) {
        this.matiereRepository = matiereRepository;
    }

    public String create(Matiere matiere) {
        matiereRepository.save(matiere);
        return "Matiere créée";
    }

    public List<Matiere> getAll() {
        return matiereRepository.findAll();
    }

    public Optional<Matiere> getById(String id) {
        return matiereRepository.findById(id);
    }

    public String update(Matiere matiere) {
        matiereRepository.findById(matiere.getCodeMat()).map(e -> {
            e.setNom(matiere.getNom());
            e.setCoefficient(matiere.getCoefficient());
            return matiereRepository.save(e);
        }).orElseThrow(() -> new RuntimeException("Matiere non trouvé"));
        return "Matiere modifiée";
    }

    public String delete(String id) {
        matiereRepository.deleteById(id);
        return "Matiere supprimée";
    }
}
