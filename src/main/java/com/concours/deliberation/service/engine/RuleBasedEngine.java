package com.concours.deliberation.service.engine;

import com.concours.deliberation.dto.*;
import com.concours.deliberation.model.*;
import com.concours.deliberation.repository.*;
import com.concours.deliberation.service.DeliberationContext;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Component("ruleEngine")
@RequiredArgsConstructor
public class RuleBasedEngine implements IDeliberationEngine {
    private static final Logger logger = LoggerFactory.getLogger(RuleBasedEngine.class);

    private final EtudiantRepository etudiantRepository;
    private final NoteRepository noteRepository;
    private final CritereRepository critereRepository;
    private final CritereMatiereRepository critereMatiereRepository;

    @Override
    public DeliberationRunResult run(DeliberationContext context) {
        LocalDateTime started = LocalDateTime.now();
        String concoursId = context.getConcoursId();

        Critere critereGlobal = critereRepository.findByActifTrue().orElse(null);
        List<CritereMatiere> regles = critereMatiereRepository.findAll();
        List<Etudiant> etudiants = etudiantRepository.findByConcoursId(concoursId);

        List<ScoreEntry> entries = new ArrayList<>();

        for (Etudiant e : etudiants) {
            List<Note> notes = noteRepository.findByEtudiant(e);

            Map<String, Double> notesParMatiere = notes.stream()
                    .filter(n -> n.getMatiere() != null)
                    .collect(Collectors.toMap(n -> n.getMatiere().getNom(), Note::getValeur, (a,b)->a));

            List<String> raisons = new ArrayList<>();

            boolean eliminated = false;
            for (CritereMatiere cm : regles) {
                Optional<Note> opt = notes.stream()
                        .filter(n -> n.getMatiere().getCodeMat().equals(cm.getMatiere().getCodeMat()))
                        .findFirst();
                if (opt.isPresent()) {
                    double val = opt.get().getValeur();
                    if (val <= cm.getNoteEliminatoire()) {
                        raisons.add("Elimine: note <= " + cm.getNoteEliminatoire() + " en " + cm.getMatiere().getNom());
                        eliminated = true;
                        break;
                    }
                    if (val < cm.getSeuilMinimum()) {

                        eliminated = true;
                        break;
                    }
                } else {
                    raisons.add("Note manquante en " + cm.getMatiere().getNom());
                    eliminated = true;
                    break;
                }
            }
            if (eliminated) {
                entries.add(ScoreEntry.builder()
                        .matricule(e.getMatricule())
                        .nom(e.getNom()+" "+e.getPrenom())
                        .scoreRule(0.0)
                        .scoreMl(null)
                        .scoreFinal(0.0)
                        .admis(false)
                        .raisons(raisons)
                        .notesParMatiere(notesParMatiere)
                        .build());
                continue;
            }

            double total=0.0, totalCoef=0.0;
            for (Note n: notes) {
                double coef = n.getMatiere() != null ? n.getMatiere().getCoefficient() : 1.0;
                total += n.getValeur()*coef;
                totalCoef += coef;
            }
            double moyenne = totalCoef==0?0:total/totalCoef;

            if (critereGlobal != null && moyenne < critereGlobal.getSeuilGlobal()) {
                raisons.add("Moyenne globale insuffisante: "+moyenne+" < "+critereGlobal.getSeuilGlobal());
                entries.add(ScoreEntry.builder()
                        .matricule(e.getMatricule())
                        .nom(e.getNom()+" "+e.getPrenom())
                        .scoreRule(moyenne)
                        .scoreMl(null)
                        .scoreFinal(moyenne)
                        .admis(false)
                        .raisons(raisons)
                        .notesParMatiere(notesParMatiere)
                        .build());
                continue;
            }

            entries.add(ScoreEntry.builder()
                    .matricule(e.getMatricule())
                    .nom(e.getNom()+" "+e.getPrenom())
                    .scoreRule(moyenne)
                    .scoreMl(null)
                    .scoreFinal(moyenne)
                    .admis(true)
                    .raisons(Collections.singletonList("Admis par règles"))
                    .notesParMatiere(notesParMatiere)
                    .build());
        }

        entries.sort(Comparator.comparingDouble(ScoreEntry::getScoreFinal).reversed());

        DeliberationRunResult result = DeliberationRunResult.builder()
                .runId(null)
                .concoursId(concoursId)
                .modelVersionId(null)
                .mode(context.isSimulation() ? "SIMULATION" : "PRODUCTION")
                .startedAt(started)
                .completedAt(LocalDateTime.now())
                .scores(entries)
                .build();

        logger.info("RuleBasedEngine pour concoursId={} entries={}", concoursId, entries.size());
        return result;
    }
}
