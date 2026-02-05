package com.taunay.dto.response;

import com.taunay.model.Album;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class AlbumResponse {
    private Long id;
    private String nome;
    private Integer anoLancamento;
    private Long artistaId;
    private String artistaNome;
    private List<ImagemResponse> imagens;
    private LocalDateTime createdAt;

    public static AlbumResponse fromEntity(Album album, List<ImagemResponse> imagens) {
        return AlbumResponse.builder()
                .id(album.getId())
                .nome(album.getNome())
                .anoLancamento(album.getAnoLancamento())
                .artistaId(album.getArtista().getId())
                .artistaNome(album.getArtista().getNome())
                .imagens(imagens)
                .createdAt(album.getCreatedAt())
                .build();
    }
}
