package com.concours.deliberation.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "deliberation_result_etudiant")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeliberationResultEtudiant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matricule", nullable = false)
    private Etudiant etudiant;

    @ManyToOne(optional = false)
//    @JoinColumn(name = "modelVersionId")
    private DeliberationRunEntity run;

    private double scoreRule;
    private double scoreMl;
    private double scoreFinal;

    @Column(nullable = false)
    private Boolean admis;

    private LocalDateTime dateDeliberation;
}

