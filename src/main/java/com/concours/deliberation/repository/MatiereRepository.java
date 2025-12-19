package com.concours.deliberation.repository;

import com.concours.deliberation.model.Matiere;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatiereRepository extends JpaRepository<Matiere, String> {
}
