package com.concours.deliberation.repository;

import com.concours.deliberation.model.DeliberationResultEtudiant;
import com.concours.deliberation.model.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DeliberationResultEtudiantRepository extends JpaRepository<DeliberationResultEtudiant, Long> {

    @Query("""
                SELECT dr.etudiant
                FROM DeliberationResultEtudiant dr
                WHERE dr.admis = true
            """)
    List<Etudiant> findEtudiantsAdmis();


    @Query("""
                SELECT dre
                FROM DeliberationResultEtudiant dre
                WHERE dre.etudiant.concoursId = :concoursId
                AND dre.admis = true
            """)
    List<DeliberationResultEtudiant> findAdmisByConcours(@Param("concoursId") String concoursId);

}
