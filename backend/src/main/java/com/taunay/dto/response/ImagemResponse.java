package com.taunay.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
public class ImagemResponse {
    private Long id;
    private String url;
    private String nomeOriginal;
    private LocalDateTime createdAt;
}
