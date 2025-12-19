package com.concours.deliberation.repository;

import com.concours.deliberation.model.CritereMatiere;
import com.concours.deliberation.model.Etudiant;
import com.concours.deliberation.model.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByEtudiant(Etudiant etudiant);
//    List<Note> findByMatricule(String id);
//    List<Note> findByCodeMat(String id);
//    Optional<Note> findFirstByMatriculeAndCodeMat(String matricule, String codeMat);
    @Query("SELECT n FROM Note n WHERE n.etudiant.matricule = :mat AND n.matiere.codeMat = :codeMat")
    Optional<Note> findByMatriculeAndCodeMatCustom(
            @Param("mat") String matricule,
            @Param("codeMat") String codeMat);
}
