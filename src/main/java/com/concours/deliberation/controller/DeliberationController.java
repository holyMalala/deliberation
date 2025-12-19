package com.concours.deliberation.controller;

import com.concours.deliberation.dto.DeliberationRunResult;
import com.concours.deliberation.model.Etudiant;
import com.concours.deliberation.service.DeliberationContext;
import com.concours.deliberation.service.DeliberationOrchestratorService;
import com.concours.deliberation.service.DeliberationResultEtudiantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/deliberation")
@CrossOrigin(origins = "*")
public class DeliberationController {
    @Autowired
    private DeliberationOrchestratorService orchestrator;
    @Autowired
    private DeliberationResultEtudiantService deliberationResultEtudiantService;

    public DeliberationController(DeliberationOrchestratorService orchestrator) {
        this.orchestrator = orchestrator;
    }

    @PostMapping("/run")
    public ResponseEntity<DeliberationRunResult> run(@RequestParam String concoursId,
                                                     @RequestParam(required = false) Long modelVersionId,
                                                     @RequestParam(defaultValue = "false") boolean simulation,
                                                     @RequestParam(required = false) Long triggeredBy) throws Exception {
        DeliberationContext ctx = DeliberationContext.builder()
                .concoursId(concoursId)
                .modelVersionId(modelVersionId)
                .simulation(simulation)
                .triggeredBy(triggeredBy)
                .startedAt(java.time.LocalDateTime.now())
                .build();
        DeliberationRunResult res = orchestrator.runDeliberation(ctx);
        orchestrator.executeDeliberation(ctx);
//        return ResponseEntity.ok(res);
        return new ResponseEntity<DeliberationRunResult>(res, HttpStatus.OK);
    }

    @GetMapping("/admis")
    public ResponseEntity<List<Etudiant>> getEtudiantsAdmis() {
        return new ResponseEntity<List<Etudiant>>(deliberationResultEtudiantService.getEtudiantsAdmis(), HttpStatus.OK);
    }

    @GetMapping("/admis/{concoursId}")
    public ResponseEntity<List<Etudiant>> getAdmis(@PathVariable String concoursId) {
        return new ResponseEntity<List<Etudiant>>(deliberationResultEtudiantService.getEtudiantsAdmis(concoursId), HttpStatus.OK);    }
}
