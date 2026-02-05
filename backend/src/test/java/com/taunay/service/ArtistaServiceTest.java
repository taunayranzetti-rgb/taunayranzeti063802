package com.taunay.service;

import com.taunay.dto.request.ArtistaRequest;
import com.taunay.dto.response.ArtistaResponse;
import com.taunay.exception.ResourceNotFoundException;
import com.taunay.model.Artista;
import com.taunay.repository.AlbumRepository;
import com.taunay.repository.ArtistaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArtistaServiceTest {

    @Mock
    private ArtistaRepository artistaRepository;

    @Mock
    private AlbumRepository albumRepository;

    @InjectMocks
    private ArtistaService artistaService;

    private Artista createArtista(Long id, String nome) {
        Artista artista = Artista.builder()
                .id(id)
                .nome(nome)
                .albuns(new ArrayList<>())
                .build();
        artista.setCreatedAt(LocalDateTime.now());
        return artista;
    }

    @Test
    @DisplayName("listar - should return all artists without filter")
    void listar_NoFilter_ReturnsAllArtists() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<Artista> artistas = List.of(
                createArtista(1L, "Beatles"),
                createArtista(2L, "Queen")
        );
        Page<Artista> page = new PageImpl<>(artistas, pageable, artistas.size());

        when(artistaRepository.findAll(pageable)).thenReturn(page);
        when(albumRepository.countByArtistaId(1L)).thenReturn(5L);
        when(albumRepository.countByArtistaId(2L)).thenReturn(3L);

        // Act
        Page<ArtistaResponse> result = artistaService.listar(null, pageable);

        // Assert
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).getNome()).isEqualTo("Beatles");
        assertThat(result.getContent().get(0).getQuantidadeAlbuns()).isEqualTo(5L);
        verify(artistaRepository).findAll(pageable);
    }

    @Test
    @DisplayName("listar - should filter artists by name")
    void listar_WithFilter_ReturnsFilteredArtists() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        String filter = "Beat";
        List<Artista> artistas = List.of(createArtista(1L, "Beatles"));
        Page<Artista> page = new PageImpl<>(artistas, pageable, artistas.size());

        when(artistaRepository.findByNomeContainingIgnoreCase(filter, pageable)).thenReturn(page);
        when(albumRepository.countByArtistaId(1L)).thenReturn(5L);

        // Act
        Page<ArtistaResponse> result = artistaService.listar(filter, pageable);

        // Assert
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getNome()).isEqualTo("Beatles");
        verify(artistaRepository).findByNomeContainingIgnoreCase(filter, pageable);
    }

    @Test
    @DisplayName("buscarPorId - should return artist when found")
    void buscarPorId_Found_ReturnsArtist() {
        // Arrange
        Long id = 1L;
        Artista artista = createArtista(id, "Beatles");

        when(artistaRepository.findByIdWithAlbuns(id)).thenReturn(artista);

        // Act
        ArtistaResponse result = artistaService.buscarPorId(id);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getNome()).isEqualTo("Beatles");
    }

    @Test
    @DisplayName("buscarPorId - should throw exception when not found")
    void buscarPorId_NotFound_ThrowsException() {
        // Arrange
        Long id = 999L;
        when(artistaRepository.findByIdWithAlbuns(id)).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> artistaService.buscarPorId(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Artista não encontrado");
    }

    @Test
    @DisplayName("criar - should create and return new artist")
    void criar_ValidRequest_ReturnsCreatedArtist() {
        // Arrange
        ArtistaRequest request = new ArtistaRequest();
        request.setNome("Pink Floyd");

        Artista saved = createArtista(1L, "Pink Floyd");

        when(artistaRepository.save(any(Artista.class))).thenReturn(saved);

        // Act
        ArtistaResponse result = artistaService.criar(request);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getNome()).isEqualTo("Pink Floyd");
        assertThat(result.getQuantidadeAlbuns()).isEqualTo(0L);
        verify(artistaRepository).save(any(Artista.class));
    }

    @Test
    @DisplayName("atualizar - should update and return artist")
    void atualizar_Found_ReturnsUpdatedArtist() {
        // Arrange
        Long id = 1L;
        ArtistaRequest request = new ArtistaRequest();
        request.setNome("Updated Name");

        Artista existing = createArtista(id, "Old Name");
        Artista updated = createArtista(id, "Updated Name");

        when(artistaRepository.findById(id)).thenReturn(Optional.of(existing));
        when(artistaRepository.save(any(Artista.class))).thenReturn(updated);
        when(albumRepository.countByArtistaId(id)).thenReturn(2L);

        // Act
        ArtistaResponse result = artistaService.atualizar(id, request);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getNome()).isEqualTo("Updated Name");
        assertThat(result.getQuantidadeAlbuns()).isEqualTo(2L);
    }

    @Test
    @DisplayName("atualizar - should throw exception when not found")
    void atualizar_NotFound_ThrowsException() {
        // Arrange
        Long id = 999L;
        ArtistaRequest request = new ArtistaRequest();
        request.setNome("New Name");

        when(artistaRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> artistaService.atualizar(id, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Artista não encontrado");
    }

    @Test
    @DisplayName("deletar - should delete artist when found")
    void deletar_Found_DeletesArtist() {
        // Arrange
        Long id = 1L;
        when(artistaRepository.existsById(id)).thenReturn(true);

        // Act
        artistaService.deletar(id);

        // Assert
        verify(artistaRepository).deleteById(id);
    }

    @Test
    @DisplayName("deletar - should throw exception when not found")
    void deletar_NotFound_ThrowsException() {
        // Arrange
        Long id = 999L;
        when(artistaRepository.existsById(id)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> artistaService.deletar(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Artista não encontrado");
    }
}
