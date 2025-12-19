package com.concours.deliberation.controller;

import com.concours.deliberation.model.Critere;
import com.concours.deliberation.service.CritereService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/critere")
@CrossOrigin(origins = "*")
public class CritereController {
    @Autowired
    CritereService critereService;

    @GetMapping("/all")
    public ResponseEntity<List<Critere>> getAllCritere() {
        return new ResponseEntity<List<Critere>>(critereService.getAll(), HttpStatus.OK);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<Optional<Critere>> getByIdCritere(@PathVariable String id) {
        return new ResponseEntity<Optional<Critere>>(critereService.getById(id), HttpStatus.OK);
    }

    @PostMapping("/post")
    public ResponseEntity<String> postCritere(@RequestBody Critere critere) {
        return new ResponseEntity<String>(critereService.create(critere), HttpStatus.OK);
    }

    @PutMapping("/put")
    public ResponseEntity<String> putCritere(@RequestBody Critere critere) {
        return new ResponseEntity<String>(critereService.update(critere), HttpStatus.OK);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteCritere(@PathVariable String id) {
        return new ResponseEntity<String>(critereService.delete(id), HttpStatus.OK);
    }

}
