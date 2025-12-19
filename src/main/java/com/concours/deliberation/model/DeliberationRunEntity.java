package com.concours.deliberation.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "deliberation_run")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliberationRunEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String concoursId;
    private Long modelVersionId;
    private String mode;

    @Column(columnDefinition = "text")
    private String criteriaSnapshot;

    @Column(columnDefinition = "text")
    private String resultJson;

    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private Long triggeredBy;
    private String status;
    private String error;
}