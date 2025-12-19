package com.concours.deliberation.controller;

import com.concours.deliberation.model.Etudiant;
import com.concours.deliberation.service.EtudiantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/etudiant")
@CrossOrigin(origins = "*")
public class EtudiantController {
    @Autowired
    EtudiantService etudiantService;

    @GetMapping("/all")
    public ResponseEntity<List<Etudiant>> getAllEtudiant() {
        return new ResponseEntity<List<Etudiant>>(etudiantService.getAll(), HttpStatus.OK);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<Optional<Etudiant>> getByIdCritere(@PathVariable String id) {
        return new ResponseEntity<Optional<Etudiant>>(etudiantService.getById(id), HttpStatus.OK);
    }

    @PostMapping("/post")
    public ResponseEntity<String> postEtudiant(@RequestBody Etudiant etudiant) {
        return new ResponseEntity<String>(etudiantService.create(etudiant), HttpStatus.OK);
    }

    @PutMapping("/put")
    public ResponseEntity<String> putEtudiant(@RequestBody Etudiant etudiant) {
        return new ResponseEntity<String>(etudiantService.update(etudiant), HttpStatus.OK);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteEtudiant(@PathVariable String id) {
        return new ResponseEntity<String>(etudiantService.delete(id), HttpStatus.OK);
    }

}
