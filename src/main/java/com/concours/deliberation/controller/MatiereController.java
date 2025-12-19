package com.concours.deliberation.controller;

import com.concours.deliberation.model.Matiere;
import com.concours.deliberation.service.MatiereService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/matiere")
@CrossOrigin(origins = "*")
public class MatiereController {
    @Autowired
    MatiereService matiereService;

    @GetMapping("/all")
    public ResponseEntity<List<Matiere>> getAllMatiere() {
        return new ResponseEntity<List<Matiere>>(matiereService.getAll(), HttpStatus.OK);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<Optional<Matiere>> getByIdCritere(@PathVariable String id) {
        return new ResponseEntity<Optional<Matiere>>(matiereService.getById(id), HttpStatus.OK);
    }

    @PostMapping("/post")
    public ResponseEntity<String> postMatiere(@RequestBody Matiere matiere) {
        return new ResponseEntity<String>(matiereService.create(matiere), HttpStatus.OK);
    }

    @PutMapping("/put")
    public ResponseEntity<String> putMatiere(@RequestBody Matiere matiere) {
        return new ResponseEntity<String>(matiereService.update(matiere), HttpStatus.OK);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteMatiere(@PathVariable String id) {
        return new ResponseEntity<String>(matiereService.delete(id), HttpStatus.OK);
    }

}
