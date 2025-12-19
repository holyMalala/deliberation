package com.concours.deliberation.repository;

import com.concours.deliberation.model.Critere;
import com.concours.deliberation.model.CritereMatiere;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CritereMatiereRepository extends JpaRepository<CritereMatiere, Long> {
//    List<CritereMatiere> findByCritere(Critere critere);
//    List<CritereMatiere> findByIdCritere(String id);
//    List<CritereMatiere> findByCodeMat(String id);
//    Optional<CritereMatiere> findFirstByIdCritereAndCodeMat(String idCritere, String codeMat);
    @Query("SELECT cm FROM CritereMatiere cm WHERE cm.critere.idCritere = :critereId AND cm.matiere.codeMat = :codeMat")
    Optional<CritereMatiere> findByCritereIdAndMatiereCodeCustom(
            @Param("critereId") String critereId,
            @Param("codeMat") String codeMat);
}
