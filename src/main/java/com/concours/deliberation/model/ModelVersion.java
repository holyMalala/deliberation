package com.concours.deliberation.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "model_version")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ModelVersion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String typeModele;
    private String version;
    @Column(columnDefinition = "text")
    private String parametres;
    private String artefactLocation;
    private Double precision;
    private String status;
    private LocalDateTime dateCreated;
}
