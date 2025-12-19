package com.concours.deliberation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliberationRunResult {
    private String runId;
    private String concoursId;
    private Long modelVersionId;
    private String mode;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private List<ScoreEntry> scores;
}
