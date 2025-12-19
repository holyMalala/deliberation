package com.concours.deliberation.service;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliberationContext {
    private String concoursId;
    private Long modelVersionId;
    private boolean simulation;
    private Long triggeredBy;
    private LocalDateTime startedAt;
}