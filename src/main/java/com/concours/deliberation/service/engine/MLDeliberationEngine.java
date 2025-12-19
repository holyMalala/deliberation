package com.concours.deliberation.service.engine;

import com.concours.deliberation.dto.DeliberationRunResult;
import com.concours.deliberation.dto.ScoreEntry;
import com.concours.deliberation.model.*;
import com.concours.deliberation.repository.*;
import com.concours.deliberation.service.DeliberationContext;
import com.concours.deliberation.service.ml.FeatureExtractorService;
import com.concours.deliberation.service.ml.ONNXInferenceService;
import tools.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Component("mlEngine")
@RequiredArgsConstructor
@Slf4j
public class MLDeliberationEngine implements IDeliberationEngine {

    private final EtudiantRepository etudiantRepository;
    private final NoteRepository noteRepository;
    private final CritereRepository critereRepository;
    private final CritereMatiereRepository critereMatiereRepository;
    private final ModelVersionRepository modelVersionRepository;
    private final DeliberationRunEntityRepository deliberationRunRepository;
    private final FeatureExtractorService featureExtractor;
    private final ONNXInferenceService onnxService;
    private final ObjectMapper objectMapper;

    @Value("${ml.onnx.default-model-dir:./models}")
    private String defaultModelDir;

    @Value("${deliberation.admission-threshold:10.0}")
    private double admissionThreshold;

    @Override
    @Transactional
    public DeliberationRunResult run(DeliberationContext context) throws Exception {
        LocalDateTime started = LocalDateTime.now();
        String concoursId = context.getConcoursId();

        ModelVersion mv = null;
        if (context.getModelVersionId() != null) {
            mv = modelVersionRepository.findById(context.getModelVersionId()).orElse(null);
            if (mv == null) {
                throw new IllegalStateException("ModelVersion id non trouvé=" + context.getModelVersionId());
            }
        } else {
            mv = modelVersionRepository.findAll().stream()
                    .max(Comparator.comparing(ModelVersion::getId))
                    .orElse(null);
        }

        if (mv == null) {
            throw new IllegalStateException("Aucun ModelVersion trouvé pour ML");
        }

        Map<String, Object> params = new HashMap<>();
        List<String> featureOrder = new ArrayList<>();
        Map<String, Map<String, Double>> scaler = new HashMap<>();
        if (mv.getParametres() != null && !mv.getParametres().isBlank()) {
            params = objectMapper.readValue(mv.getParametres(), Map.class);
            Object fo = params.get("feature_order");
            if (fo instanceof List) {
                for (Object o : (List<?>) fo) featureOrder.add(o.toString());
            }
            Object sc = params.get("scaler");
            if (sc instanceof Map) {
                Map<?, ?> scmap = (Map<?, ?>) sc;
                scmap.forEach((k, v) -> {
                    if (v instanceof Map) {
                        Map<?, ?> vv = (Map<?, ?>) v;
                        Map<String, Double> m = new HashMap<>();
                        vv.forEach((kk, vv2) -> {
                            m.put(kk.toString(), Double.valueOf(vv2.toString()));
                        });
                        scaler.put(k.toString(), m);
                    }
                });
            }
        }

        if (featureOrder.isEmpty()) {
            featureOrder = Arrays.asList("moyenne_ponderee", "std_notes", "nb_missing");
        }

        String artefact = mv.getArtefactLocation();
        if (artefact == null || artefact.isBlank()) {
            artefact = defaultModelDir + File.separator + "model.onnx";
        }
        File artefactFile = new File(artefact);
        if (!artefactFile.exists()) {
            artefactFile = new File(defaultModelDir + File.separator + (new File(artefact)).getName());
            if (!artefactFile.exists()) {
                throw new IllegalStateException("ONNX artifact non trouvé: " + artefact + " nor in default dir");
            }
        }
        onnxService.loadModel(artefactFile.getAbsolutePath());

        List<Etudiant> etudiants = etudiantRepository.findByConcoursId(concoursId);
        List<ScoreEntry> entries = new ArrayList<>();

        Critere globalCritere = critereRepository.findByActifTrue().orElse(null);
        List<CritereMatiere> critereMatieres = critereMatiereRepository.findAll();

        for (Etudiant e : etudiants) {
            List<Note> notes = noteRepository.findByEtudiant(e);
            Map<String, Double> notesMap = notes.stream()
                    .filter(n -> n.getMatiere() != null)
                    .collect(Collectors.toMap(n -> n.getMatiere().getNom(), Note::getValeur, (a, b) -> a));
            List<String> raisons = new ArrayList<>();
            boolean eliminated = false;
            for (CritereMatiere cm : critereMatieres) {
                Optional<Note> opt = notes.stream()
                        .filter(n -> n.getMatiere()!=null && n.getMatiere().getCodeMat().equals(cm.getMatiere().getCodeMat()))
                        .findFirst();
                if (!opt.isPresent()) {
                    raisons.add("Note manquante en " + cm.getMatiere().getNom());
                    eliminated = true;
                    break;
                }
                double val = Optional.ofNullable(opt.get().getValeur()).orElse(0.0);
                if (val <= cm.getNoteEliminatoire()) {
                    raisons.add("Éliminé : note <= " + cm.getNoteEliminatoire() + " en " + cm.getMatiere().getNom());
                    eliminated = true;
                    break;
                }
                if (val < cm.getSeuilMinimum()) {
                    raisons.add("Seuil non atteint en " + cm.getMatiere().getNom() + ": " + val + " < " + cm.getSeuilMinimum());
                    eliminated = true;
                    break;
                }
            }
            if (eliminated) {
                entries.add(ScoreEntry.builder()
                        .matricule(e.getMatricule())
                        .nom(e.getNom() + " " + e.getPrenom())
                        .scoreRule(0.0)
                        .scoreMl(null)
                        .scoreFinal(0.0)
                        .admis(false)
                        .raisons(raisons)
                        .notesParMatiere(notesMap)
                        .build());
                continue;
            }

            Map<String, Double> rawFeatures = featureExtractor.extractFeaturesForStudent(e);

            double[] vector = new double[featureOrder.size()];
            for (int i = 0; i < featureOrder.size(); i++) {
                String key = featureOrder.get(i);
                double raw = rawFeatures.getOrDefault(key, 0.0);
                if (scaler.containsKey(key)) {
                    Map<String, Double> s = scaler.get(key);
                    Double mean = s.getOrDefault("mean", 0.0);
                    Double scale = s.getOrDefault("scale", s.getOrDefault("std", 1.0));
                    if (scale == 0) scale = 1.0;
                    vector[i] = (raw - mean) / scale;
                } else {
                    vector[i] = raw;
                }
            }

            float[] inputFloat = new float[vector.length];
            for (int i = 0; i < vector.length; i++) inputFloat[i] = (float) vector[i];

            double mlScore;
            try {
                mlScore = onnxService.predict(inputFloat);
            } catch (Exception ex) {
                log.error("ONNX prediction échouée pour l'étudiant {} : {}", e.getMatricule(), ex.getMessage());
                mlScore = rawFeatures.getOrDefault("moyenne_ponderee", 0.0);
            }

            double ruleScore = rawFeatures.getOrDefault("moyenne_ponderee", 0.0);

            if (globalCritere != null && ruleScore < globalCritere.getSeuilGlobal()) {
                raisons.add("Moyenne globale insuffisante: " + ruleScore + " < " + globalCritere.getSeuilGlobal());
                entries.add(ScoreEntry.builder()
                        .matricule(e.getMatricule())
                        .nom(e.getNom() + " " + e.getPrenom())
                        .scoreRule(ruleScore)
                        .scoreMl(mlScore)
                        .scoreFinal((mlScore * 0.7) + (ruleScore * 0.3))
                        .admis(false)
                        .raisons(raisons)
                        .notesParMatiere(notesMap)
                        .build());
                continue;
            }

            double finalScore = (mlScore * 0.7) + (ruleScore * 0.3);
            boolean admitted = finalScore >= admissionThreshold;

            entries.add(ScoreEntry.builder()
                    .matricule(e.getMatricule())
                    .nom(e.getNom() + " " + e.getPrenom())
                    .scoreRule(ruleScore)
                    .scoreMl(mlScore)
                    .scoreFinal(finalScore)
                    .admis(admitted)
                    .raisons(Collections.singletonList("Fusion ML+Règles"))
                    .notesParMatiere(notesMap)
                    .build());
        }

        entries.sort(Comparator.comparingDouble(ScoreEntry::getScoreFinal).reversed());

        DeliberationRunEntity runEntity = DeliberationRunEntity.builder()
                .concoursId(concoursId)
                .modelVersionId(mv.getId())
                .mode(context.isSimulation() ? "SIMULATION" : "PRODUCTION")
                .criteriaSnapshot(mv.getParametres())
                .startedAt(started)
                .completedAt(LocalDateTime.now())
                .resultJson("result not serialized")
                .status("COMPLETED")
                .build();
        runEntity = deliberationRunRepository.save(runEntity);

        DeliberationRunResult result = DeliberationRunResult.builder()
                .runId(String.valueOf(runEntity.getId()))
                .concoursId(concoursId)
                .modelVersionId(mv.getId())
                .mode(context.isSimulation() ? "SIMULATION" : "PRODUCTION")
                .startedAt(started)
                .completedAt(LocalDateTime.now())
                .scores(entries)
                .build();

        return result;
    }
}
