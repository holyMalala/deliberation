package com.concours.deliberation.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "note")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idNote;

    @ManyToOne
    @JoinColumn(name = "matricule")
    private Etudiant etudiant;

    @ManyToOne
    @JoinColumn(name = "codeMat")
    private Matiere matiere;

    private Double valeur;
}
