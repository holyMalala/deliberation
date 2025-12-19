package com.concours.deliberation.service.ml;

import com.concours.deliberation.model.*;
import com.concours.deliberation.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class FeatureExtractorService {

    private final NoteRepository noteRepository;

    public Map<String, Double> extractFeaturesForStudent(Etudiant etudiant) {
        List<Note> notes = noteRepository.findByEtudiant(etudiant);

        Map<String, Double> features = new HashMap<>();

        double sum = 0.0;
        double coefSum = 0.0;
        List<Double> vals = new ArrayList<>();

        for (Note n : notes) {
            if (n.getMatiere() == null) continue;
            double value = Optional.ofNullable(n.getValeur()).orElse(0.0);
            double coef = Optional.ofNullable(n.getMatiere().getCoefficient()).orElse(1.0);
            sum += value * coef;
            coefSum += coef;
            vals.add(value);
            String code = n.getMatiere().getCodeMat() != null ? n.getMatiere().getNom() : n.getMatiere().getCodeMat();
            features.put("matiere_" + code, value);
        }

        double moyennePonderee = coefSum == 0 ? 0.0 : sum / coefSum;
        features.put("moyenne_ponderee", moyennePonderee);

        double mean = vals.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double variance = vals.stream().mapToDouble(v -> Math.pow(v - mean, 2)).average().orElse(0.0);
        features.put("std_notes", Math.sqrt(variance));

        features.put("nb_missing", (double) (int) notes.stream().filter(n -> n.getValeur() == null).count());

        return features;
    }
}
