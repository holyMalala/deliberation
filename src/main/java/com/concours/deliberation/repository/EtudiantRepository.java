package com.concours.deliberation.repository;

import com.concours.deliberation.model.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EtudiantRepository extends JpaRepository<Etudiant, String> {
    List<Etudiant> findByConcoursId(String concoursId);
}
