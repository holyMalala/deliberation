package com.concours.deliberation.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CritereMatiereDto {
    private String idCritere;
    private String codeMat;
    private Double seuilMinimum;
    private Double noteEliminatoire;
}
