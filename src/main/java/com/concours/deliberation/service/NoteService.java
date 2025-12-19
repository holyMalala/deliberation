package com.concours.deliberation.service;

import com.concours.deliberation.dto.NoteDto;
import com.concours.deliberation.model.CritereMatiere;
import com.concours.deliberation.model.Etudiant;
import com.concours.deliberation.model.Matiere;
import com.concours.deliberation.model.Note;
import com.concours.deliberation.repository.CritereRepository;
import com.concours.deliberation.repository.EtudiantRepository;
import com.concours.deliberation.repository.MatiereRepository;
import com.concours.deliberation.repository.NoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NoteService {
    @Autowired
    private  NoteRepository noteRepository;

    @Autowired
    private EtudiantRepository etudianRepository;

    @Autowired
    private MatiereRepository matiereRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public String create(NoteDto note) {
        Etudiant et = etudianRepository.findById(note.getMatricule()).orElseThrow(() -> new RuntimeException("Etudiant non trouvé"));
        Matiere mat = matiereRepository.findById(note.getCodeMat()).orElseThrow(() -> new RuntimeException("Matiere non trouvée"));

        Note n = new Note();
        n.setEtudiant(et);
        n.setMatiere(mat);
        n.setValeur(note.getValeur());
        noteRepository.save(n);
        return "Note créée";
    }

    public List<Note> getAll() {
        return noteRepository.findAll();
    }

    public Optional<Note> getById(Long id) {
        return noteRepository.findById(id);
    }

    public String update(NoteDto note) {
        noteRepository.findByMatriculeAndCodeMatCustom(note.getMatricule(), note.getCodeMat()).map(e -> {
//            e.setEtudiant(note.getEtudiant());
//            e.setMatiere(note.getMatiere());
            e.setValeur(note.getValeur());
            return noteRepository.save(e);
        }).orElseThrow(() -> new RuntimeException("Note non trouvée"));

        return "Note modifiée";
    }

    public String delete(String matricule, String codeMat) {
        Note note = noteRepository
                .findByMatriculeAndCodeMatCustom(matricule, codeMat)
                .orElseThrow(() -> new RuntimeException("Note non trouvée"));

        noteRepository.delete(note);
        return "Note supprimée";
    }
}
