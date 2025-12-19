package com.concours.deliberation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScoreEntry {
    private String matricule;
    private String nom;
    private double scoreRule;
    private Double scoreMl;
    private double scoreFinal;
    private boolean admis;
    private List<String> raisons;
    private Map<String, Double> notesParMatiere;
}
