package com.concours.deliberation.service;

import com.concours.deliberation.model.DeliberationResultEtudiant;
import com.concours.deliberation.model.Etudiant;
import com.concours.deliberation.repository.DeliberationResultEtudiantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeliberationResultEtudiantService {
    @Autowired
    private DeliberationResultEtudiantRepository deliberationResultRepository;

    public List<Etudiant> getEtudiantsAdmis() {
        return deliberationResultRepository.findEtudiantsAdmis();
    }

    public List<Etudiant> getEtudiantsAdmis(String concoursId) {

        return deliberationResultRepository.findAdmisByConcours(concoursId)
                .stream()
                .map(DeliberationResultEtudiant::getEtudiant)
                .distinct()
                .toList();
    }
}
