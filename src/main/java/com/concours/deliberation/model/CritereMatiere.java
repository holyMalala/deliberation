package com.concours.deliberation.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "critereMatiere")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CritereMatiere {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idCritMat")
    private Long idCritMat;

    @ManyToOne
    @JoinColumn(name = "idCritere")
    private Critere critere;

    @ManyToOne
    @JoinColumn(name = "codeMat")
    private Matiere matiere;

    @Column(name = "seuilMinimum")
    private double seuilMinimum;

    @Column(name = "noteEliminatoire")
    private double noteEliminatoire;
}
