package com.taunay.dto.response;

import com.taunay.model.Artista;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
public class ArtistaResponse {
    private Long id;
    private String nome;
    private Long quantidadeAlbuns;
    private LocalDateTime createdAt;

    public static ArtistaResponse fromEntity(Artista artista, Long quantidadeAlbuns) {
        return ArtistaResponse.builder()
                .id(artista.getId())
                .nome(artista.getNome())
                .quantidadeAlbuns(quantidadeAlbuns)
                .createdAt(artista.getCreatedAt())
                .build();
    }

    public static ArtistaResponse fromEntity(Artista artista) {
        return ArtistaResponse.builder()
                .id(artista.getId())
                .nome(artista.getNome())
                .quantidadeAlbuns((long) artista.getAlbuns().size())
                .createdAt(artista.getCreatedAt())
                .build();
    }
}
