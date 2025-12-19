package com.concours.deliberation.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "etudiant")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Etudiant {
    @Id
    private String matricule;

    private String nom;
    private String prenom;
    private String email;
    @Column(name = "concours_id", nullable = false)
    private String concoursId;

}
