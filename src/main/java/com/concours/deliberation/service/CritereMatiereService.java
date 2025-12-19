package com.concours.deliberation.service;

import com.concours.deliberation.dto.CritereMatiereDto;
import com.concours.deliberation.model.Critere;
import com.concours.deliberation.model.CritereMatiere;
import com.concours.deliberation.model.Matiere;
import com.concours.deliberation.repository.CritereMatiereRepository;
import com.concours.deliberation.repository.CritereRepository;
import com.concours.deliberation.repository.MatiereRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CritereMatiereService {
    @Autowired
    private CritereMatiereRepository critereMatiereRepository;

    @Autowired
    private CritereRepository critereRepository;

    @Autowired
    private MatiereRepository matiereRepository;

    public String create(CritereMatiereDto critere) {
        Matiere mat = matiereRepository.findById(critere.getCodeMat()).orElseThrow(() -> new RuntimeException("Matiere non trouvée"));
        Critere ct = critereRepository.findById(critere.getIdCritere()).orElseThrow(() -> new RuntimeException("Critere non trouvé"));

        CritereMatiere cm = new CritereMatiere();
        cm.setCritere(ct);
        cm.setMatiere(mat);
        cm.setSeuilMinimum(critere.getSeuilMinimum());
        cm.setNoteEliminatoire(critere.getNoteEliminatoire());
        critereMatiereRepository.save(cm);
        return "Critere matiere ajouté";
    }

    public List<CritereMatiere> getAll() {
        return critereMatiereRepository.findAll();
    }

    public Optional<CritereMatiere> getById(Long id) {
        return critereMatiereRepository.findById(id);
    }

    public String update(CritereMatiereDto critere) {
        critereMatiereRepository.findByCritereIdAndMatiereCodeCustom(critere.getIdCritere(), critere.getCodeMat()).map(c -> {
            c.setSeuilMinimum(critere.getSeuilMinimum());
            c.setNoteEliminatoire(critere.getNoteEliminatoire());
//            c.setCritere(critere.getCritere());
//            c.setMatiere(critere.getMatiere());
            return critereMatiereRepository.save(c);
        }).orElseThrow(() -> new RuntimeException("Critere matiere non trouvé"));
        return "Critere matiere modifié";
    }

    public String delete(String idCritere, String codeMat) {
        CritereMatiere critereMatiere = critereMatiereRepository
                .findByCritereIdAndMatiereCodeCustom(idCritere, codeMat)
                .orElseThrow(() -> new RuntimeException("Critere matiere non trouvé"));

        critereMatiereRepository.delete(critereMatiere);
        return "Critere matiere supprimé";
    }

}
