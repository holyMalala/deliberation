package com.concours.deliberation.repository;

import com.concours.deliberation.model.DeliberationRunEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeliberationRunEntityRepository extends JpaRepository<DeliberationRunEntity, Long> {
    List<DeliberationRunEntity> findByConcoursIdOrderByStartedAtDesc(Long concoursId);
}