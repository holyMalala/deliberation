package com.concours.deliberation.service;

import com.concours.deliberation.model.Critere;
import com.concours.deliberation.repository.CritereRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CritereService {
    @Autowired
    private CritereRepository critereRepository;

    public CritereService(CritereRepository critereRepository) {
        this.critereRepository = critereRepository;
    }

    public String create(Critere critere) {
        critereRepository.save(critere);
        return "Critere ajouté";
    }

    public List<Critere> getAll() {
        return critereRepository.findAll();
    }

    public Optional<Critere> getById(String id) {
        return critereRepository.findById(id);
    }

    public String update(Critere critere) {
        critereRepository.findById(critere.getIdCritere()).map(c -> {
            c.setSeuilGlobal(critere.getSeuilGlobal());
            c.setPonderation(critere.getPonderation());
            c.setActif(critere.isActif());
            return critereRepository.save(c);
        }).orElseThrow(() -> new RuntimeException("Critere non trouvé"));
        return "Critere modifié";
    }

    public String delete(String id) {
        critereRepository.deleteById(id);
        return "Critere supprimé";
    }

    public Optional<Critere> getActif() {
        return critereRepository.findByActifTrue();
    }
}
