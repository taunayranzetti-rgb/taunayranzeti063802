package com.taunay.service;

import com.taunay.dto.response.RegionalResponse;
import com.taunay.model.Regional;
import com.taunay.repository.RegionalRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegionalServiceTest {

    @Mock
    private RegionalRepository regionalRepository;

    @InjectMocks
    private RegionalService regionalService;

    private Regional createRegional(Long id, Integer idExterno, String nome, boolean ativo) {
        Regional regional = Regional.builder()
                .id(id)
                .idExterno(idExterno)
                .nome(nome)
                .ativo(ativo)
                .build();
        regional.setCreatedAt(LocalDateTime.now());
        return regional;
    }

    @Test
    @DisplayName("listarAtivos - should return only active regionais")
    void listarAtivos_ReturnsActiveRegionais() {
        // Arrange
        List<Regional> activeRegionais = List.of(
                createRegional(1L, 100, "Regional Norte", true),
                createRegional(2L, 200, "Regional Sul", true)
        );

        when(regionalRepository.findByAtivoTrue()).thenReturn(activeRegionais);

        // Act
        List<RegionalResponse> result = regionalService.listarAtivos();

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getNome()).isEqualTo("Regional Norte");
        assertThat(result.get(1).getNome()).isEqualTo("Regional Sul");
    }

    @Test
    @DisplayName("listarAtivos - should return empty list when no active regionais")
    void listarAtivos_NoActiveRegionais_ReturnsEmptyList() {
        // Arrange
        when(regionalRepository.findByAtivoTrue()).thenReturn(List.of());

        // Act
        List<RegionalResponse> result = regionalService.listarAtivos();

        // Assert
        assertThat(result).isEmpty();
    }
}
