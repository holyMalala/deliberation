package com.concours.deliberation.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "critere")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Critere {

    @Id
    @Column(name = "idCritere")
    private String idCritere;

    private boolean actif;
    @Column(name = "seuilGlobal")
    private double seuilGlobal;
    private double ponderation;

    @OneToMany(mappedBy = "critere", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CritereMatiere> reglesMatieres;
}
