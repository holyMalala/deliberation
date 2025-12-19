package com.concours.deliberation.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NoteDto {
    private String matricule;
    private String codeMat;
    private Double valeur;
}
