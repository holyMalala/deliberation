package com.concours.deliberation.controller;

import com.concours.deliberation.dto.NoteDto;
import com.concours.deliberation.model.Note;
import com.concours.deliberation.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/note")
@CrossOrigin(origins = "*")
public class NoteController {
    @Autowired
    NoteService noteService;

    @GetMapping("/all")
    public ResponseEntity<List<Note>> getAllNote() {
        return new ResponseEntity<List<Note>>(noteService.getAll(), HttpStatus.OK);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<Optional<Note>> getByIdCritere(@PathVariable Long id) {
        return new ResponseEntity<Optional<Note>>(noteService.getById(id), HttpStatus.OK);
    }

    @PostMapping("/post")
    public ResponseEntity<String> postNote(@RequestBody NoteDto note) {
        return new ResponseEntity<String>(noteService.create(note), HttpStatus.OK);
    }

    @PutMapping("/put")
    public ResponseEntity<String> putNote(@RequestBody NoteDto note) {
        return new ResponseEntity<String>(noteService.update(note), HttpStatus.OK);
    }

    @DeleteMapping("/delete/{matricule}/{codeMat}")
    public ResponseEntity<String> deleteNote(@PathVariable(value = "matricule") String matricule, @PathVariable(value = "codeMat") String codeMat) {
        return new ResponseEntity<String>(noteService.delete(matricule, codeMat), HttpStatus.OK);
    }

}
