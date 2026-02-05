package com.taunay.dto.response;

import com.taunay.model.Regional;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class RegionalResponse {
    private Long id;
    private Integer idExterno;
    private String nome;
    private Boolean ativo;

    public static RegionalResponse fromEntity(Regional regional) {
        return RegionalResponse.builder()
                .id(regional.getId())
                .idExterno(regional.getIdExterno())
                .nome(regional.getNome())
                .ativo(regional.getAtivo())
                .build();
    }
}
