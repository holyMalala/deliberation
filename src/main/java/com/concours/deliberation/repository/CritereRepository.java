package com.concours.deliberation.repository;

import com.concours.deliberation.model.Critere;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CritereRepository extends JpaRepository<Critere, String> {

    Optional<Critere> findByActifTrue();
}
