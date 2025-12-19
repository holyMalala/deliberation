package com.concours.deliberation.controller;

import com.concours.deliberation.dto.CritereMatiereDto;
import com.concours.deliberation.model.CritereMatiere;
import com.concours.deliberation.service.CritereMatiereService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/critereMatiere")
@CrossOrigin(origins = "*")
public class CritereMatiereController {
    @Autowired
    CritereMatiereService critereMatiereService;

    @GetMapping("/all")
    public ResponseEntity<List<CritereMatiere>> getAllCritereMatiere() {
        return new ResponseEntity<List<CritereMatiere>>(critereMatiereService.getAll(), HttpStatus.OK);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<Optional<CritereMatiere>> getByIdCritere(@PathVariable Long id) {
        return new ResponseEntity<Optional<CritereMatiere>>(critereMatiereService.getById(id), HttpStatus.OK);
    }

    @PostMapping("/post")
    public ResponseEntity<String> postCritereMatiere(@RequestBody CritereMatiereDto critereMatiere) {
        return new ResponseEntity<String>(critereMatiereService.create(critereMatiere), HttpStatus.OK);
    }

    @PutMapping("/put")
    public ResponseEntity<String> putCritereMatiere(@RequestBody CritereMatiereDto critereMatiere) {
        return new ResponseEntity<String>(critereMatiereService.update(critereMatiere), HttpStatus.OK);
    }

    @DeleteMapping("/delete/{idCritere}/{codeMat}")
    public ResponseEntity<String> deleteCritereMatiere(@PathVariable(value = "idCritere") String idCritere, @PathVariable(value = "codeMat") String codeMat) {
        return new ResponseEntity<String>(critereMatiereService.delete(idCritere, codeMat), HttpStatus.OK);
    }

}
