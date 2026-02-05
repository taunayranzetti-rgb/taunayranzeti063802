package com.taunay.service;

import com.taunay.dto.request.AlbumRequest;
import com.taunay.dto.response.AlbumResponse;
import com.taunay.exception.ResourceNotFoundException;
import com.taunay.model.Album;
import com.taunay.model.AlbumImagem;
import com.taunay.model.Artista;
import com.taunay.repository.AlbumImagemRepository;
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
class AlbumServiceTest {

    @Mock
    private AlbumRepository albumRepository;

    @Mock
    private ArtistaRepository artistaRepository;

    @Mock
    private AlbumImagemRepository albumImagemRepository;

    @Mock
    private MinioService minioService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private AlbumService albumService;

    private Artista createArtista(Long id, String nome) {
        Artista artista = Artista.builder()
                .id(id)
                .nome(nome)
                .albuns(new ArrayList<>())
                .build();
        artista.setCreatedAt(LocalDateTime.now());
        return artista;
    }

    private Album createAlbum(Long id, String nome, Artista artista) {
        Album album = Album.builder()
                .id(id)
                .nome(nome)
                .artista(artista)
                .anoLancamento(2020)
                .imagens(new ArrayList<>())
                .build();
        album.setCreatedAt(LocalDateTime.now());
        return album;
    }

    @Test
    @DisplayName("listarPorArtista - should return albums for existing artist")
    void listarPorArtista_ArtistExists_ReturnsAlbums() {
        // Arrange
        Long artistaId = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        Artista artista = createArtista(artistaId, "Beatles");
        List<Album> albums = List.of(
                createAlbum(1L, "Abbey Road", artista),
                createAlbum(2L, "Let It Be", artista)
        );
        Page<Album> page = new PageImpl<>(albums, pageable, albums.size());

        when(artistaRepository.existsById(artistaId)).thenReturn(true);
        when(albumRepository.findByArtistaId(artistaId, pageable)).thenReturn(page);

        // Act
        Page<AlbumResponse> result = albumService.listarPorArtista(artistaId, pageable);

        // Assert
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).getNome()).isEqualTo("Abbey Road");
    }

    @Test
    @DisplayName("listarPorArtista - should throw exception when artist not found")
    void listarPorArtista_ArtistNotFound_ThrowsException() {
        // Arrange
        Long artistaId = 999L;
        Pageable pageable = PageRequest.of(0, 10);

        when(artistaRepository.existsById(artistaId)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> albumService.listarPorArtista(artistaId, pageable))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Artista não encontrado");
    }

    @Test
    @DisplayName("buscarPorId - should return album when found")
    void buscarPorId_Found_ReturnsAlbum() {
        // Arrange
        Long id = 1L;
        Artista artista = createArtista(1L, "Beatles");
        Album album = createAlbum(id, "Abbey Road", artista);

        when(albumRepository.findByIdWithImagens(id)).thenReturn(Optional.of(album));

        // Act
        AlbumResponse result = albumService.buscarPorId(id);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getNome()).isEqualTo("Abbey Road");
    }

    @Test
    @DisplayName("buscarPorId - should throw exception when not found")
    void buscarPorId_NotFound_ThrowsException() {
        // Arrange
        Long id = 999L;
        when(albumRepository.findByIdWithImagens(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> albumService.buscarPorId(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Álbum não encontrado");
    }

    @Test
    @DisplayName("criar - should create album and send notification")
    void criar_ValidRequest_CreatesAlbumAndNotifies() {
        // Arrange
        Long artistaId = 1L;
        Artista artista = createArtista(artistaId, "Beatles");
        AlbumRequest request = new AlbumRequest();
        request.setNome("New Album");
        request.setAnoLancamento(2024);

        Album saved = createAlbum(1L, "New Album", artista);

        when(artistaRepository.findById(artistaId)).thenReturn(Optional.of(artista));
        when(albumRepository.save(any(Album.class))).thenReturn(saved);

        // Act
        AlbumResponse result = albumService.criar(artistaId, request);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getNome()).isEqualTo("New Album");
        verify(notificationService).notifyNewAlbum(saved.getId(), "New Album", "Beatles");
    }

    @Test
    @DisplayName("criar - should throw exception when artist not found")
    void criar_ArtistNotFound_ThrowsException() {
        // Arrange
        Long artistaId = 999L;
        AlbumRequest request = new AlbumRequest();
        request.setNome("New Album");

        when(artistaRepository.findById(artistaId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> albumService.criar(artistaId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Artista não encontrado");
    }

    @Test
    @DisplayName("atualizar - should update album")
    void atualizar_Found_ReturnsUpdatedAlbum() {
        // Arrange
        Long id = 1L;
        Artista artista = createArtista(1L, "Beatles");
        Album existing = createAlbum(id, "Old Name", artista);
        Album updated = createAlbum(id, "Updated Name", artista);

        AlbumRequest request = new AlbumRequest();
        request.setNome("Updated Name");
        request.setAnoLancamento(2024);

        when(albumRepository.findById(id)).thenReturn(Optional.of(existing));
        when(albumRepository.save(any(Album.class))).thenReturn(updated);

        // Act
        AlbumResponse result = albumService.atualizar(id, request);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getNome()).isEqualTo("Updated Name");
    }

    @Test
    @DisplayName("atualizar - should throw exception when not found")
    void atualizar_NotFound_ThrowsException() {
        // Arrange
        Long id = 999L;
        AlbumRequest request = new AlbumRequest();
        request.setNome("New Name");

        when(albumRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> albumService.atualizar(id, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Álbum não encontrado");
    }

    @Test
    @DisplayName("deletar - should delete album and its images from MinIO")
    void deletar_Found_DeletesAlbumAndImages() {
        // Arrange
        Long id = 1L;
        Artista artista = createArtista(1L, "Beatles");
        Album album = createAlbum(id, "Abbey Road", artista);

        AlbumImagem imagem1 = AlbumImagem.builder()
                .id(1L)
                .album(album)
                .objectKey("1/img1.jpg")
                .build();
        AlbumImagem imagem2 = AlbumImagem.builder()
                .id(2L)
                .album(album)
                .objectKey("1/img2.jpg")
                .build();
        album.getImagens().addAll(List.of(imagem1, imagem2));

        when(albumRepository.findByIdWithImagens(id)).thenReturn(Optional.of(album));

        // Act
        albumService.deletar(id);

        // Assert
        verify(minioService).delete("1/img1.jpg");
        verify(minioService).delete("1/img2.jpg");
        verify(albumRepository).delete(album);
    }

    @Test
    @DisplayName("deletar - should throw exception when not found")
    void deletar_NotFound_ThrowsException() {
        // Arrange
        Long id = 999L;
        when(albumRepository.findByIdWithImagens(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> albumService.deletar(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Álbum não encontrado");
    }
}
