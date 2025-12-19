package com.concours.deliberation.service;

import com.concours.deliberation.dto.DeliberationRunResult;
import com.concours.deliberation.dto.ScoreEntry;
import com.concours.deliberation.model.DeliberationResultEtudiant;
import com.concours.deliberation.model.DeliberationRunEntity;
import com.concours.deliberation.model.Etudiant;
import com.concours.deliberation.repository.DeliberationResultEtudiantRepository;
import com.concours.deliberation.repository.DeliberationRunEntityRepository;
import com.concours.deliberation.repository.EtudiantRepository;
import com.concours.deliberation.repository.ModelVersionRepository;
import com.concours.deliberation.service.engine.IDeliberationEngine;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DeliberationOrchestratorService {
    private static final Logger logger = LoggerFactory.getLogger(DeliberationOrchestratorService.class);

    @Autowired
    private IDeliberationEngine ruleEngine;
    @Autowired
    private IDeliberationEngine mlEngine;
    @Autowired
    private DeliberationRunEntityRepository runRepository;
    @Autowired
    private ModelVersionRepository modelVersionRepository;
    @Autowired
    private EtudiantRepository etudiantRepository;
    @Autowired
    private DeliberationResultEtudiantRepository deliberationResultEtudiantRepository;

    @Transactional
    public DeliberationRunResult runDeliberation(DeliberationContext context) {
        DeliberationRunEntity run = DeliberationRunEntity.builder()
                .concoursId(context.getConcoursId())
                .modelVersionId(context.getModelVersionId())
                .mode(context.isSimulation()?"SIMULATION":"PRODUCTION")
                .startedAt(LocalDateTime.now())
                .status("RUNNING")
                .triggeredBy(context.getTriggeredBy())
                .criteriaSnapshot("snapshot-placeholder")
                .build();
        run = runRepository.save(run);

        try {
            IDeliberationEngine engineToUse;
            if (context.getModelVersionId() != null) {
                engineToUse = mlEngine;
            } else {
                engineToUse = ruleEngine;
            }

            DeliberationRunResult result = engineToUse.run(context);

            run.setResultJson("serialized-result");
            run.setCompletedAt(LocalDateTime.now());
            run.setStatus("COMPLETED");
            runRepository.save(run);

            result.setRunId(String.valueOf(run.getId()));
            return result;
        } catch (Exception ex) {
            logger.error("Deliberation run failed", ex);
            run.setStatus("FAILED");
            run.setError(ex.getMessage());
            run.setCompletedAt(LocalDateTime.now());
            runRepository.save(run);
            throw new RuntimeException("Deliberation failed: "+ex.getMessage(), ex);
        }
    }

    @Transactional
    public DeliberationRunEntity executeDeliberation(DeliberationContext ctx) throws Exception {

        DeliberationRunEntity run = new DeliberationRunEntity();
        run.setConcoursId(ctx.getConcoursId());
        run.setModelVersionId(ctx.getModelVersionId());
        run.setStartedAt(LocalDateTime.now());
        run.setMode(ctx.isSimulation() ? "SIMULATION" : "PRODUCTION");

        run = runRepository.save(run);

        DeliberationRunResult result = mlEngine.run(ctx);

        for (ScoreEntry s : result.getScores()) {

            Etudiant etudiant = etudiantRepository
                    .findById(s.getMatricule())
                    .orElseThrow(() ->
                            new RuntimeException("Étudiant introuvable id=" + s.getMatricule()));

            Double scoreRule = s.getScoreRule();
            Double scoreMl   = s.getScoreMl();

            double finalScore;
            if (scoreMl != null) {
                finalScore = scoreMl * 0.7 + (scoreRule != null ? scoreRule : 0.0) * 0.3;
            } else {
                finalScore = scoreRule != null ? scoreRule : 0.0;
            }

            boolean admis = finalScore >= 10;

            DeliberationResultEtudiant dr = new DeliberationResultEtudiant();
            dr.setRun(run);
            dr.setEtudiant(etudiant);
            dr.setScoreRule(scoreRule != null ? scoreRule : 0.0);
            dr.setScoreMl(scoreMl != null ? scoreMl : finalScore);
            dr.setScoreFinal(finalScore);
            dr.setAdmis(admis);
            System.out.println("Etudiant : " + etudiant.getMatricule()
                    + " SAVE -> admis=" + admis + " scoreMl : " + scoreMl + " scoreRule : " + scoreRule);

            deliberationResultEtudiantRepository.save(dr);

            System.out.println(
                    "DELIBERATION OK | " +
                            etudiant.getMatricule() +
                            " | final=" + finalScore +
                            " | admis=" + admis
            );
        }

        run.setCompletedAt(LocalDateTime.now());
        run.setStatus("COMPLETED");
        return runRepository.save(run);
    }


}

