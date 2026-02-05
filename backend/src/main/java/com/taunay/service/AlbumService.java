package com.taunay.service;

import com.taunay.dto.request.AlbumRequest;
import com.taunay.dto.response.AlbumResponse;
import com.taunay.dto.response.ImagemResponse;
import com.taunay.exception.ResourceNotFoundException;
import com.taunay.model.Album;
import com.taunay.model.AlbumImagem;
import com.taunay.model.Artista;
import com.taunay.repository.AlbumImagemRepository;
import com.taunay.repository.AlbumRepository;
import com.taunay.repository.ArtistaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlbumService {

    private final AlbumRepository albumRepository;
    private final ArtistaRepository artistaRepository;
    private final AlbumImagemRepository albumImagemRepository;
    private final MinioService minioService;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public Page<AlbumResponse> listarPorArtista(Long artistaId, Pageable pageable) {
        if (!artistaRepository.existsById(artistaId)) {
            throw new ResourceNotFoundException("Artista não encontrado");
        }

        return albumRepository.findByArtistaId(artistaId, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public AlbumResponse buscarPorId(Long id) {
        Album album = albumRepository.findByIdWithImagens(id)
                .orElseThrow(() -> new ResourceNotFoundException("Álbum não encontrado"));
        return toResponse(album);
    }

    @Transactional
    public AlbumResponse criar(Long artistaId, AlbumRequest request) {
        Artista artista = artistaRepository.findById(artistaId)
                .orElseThrow(() -> new ResourceNotFoundException("Artista não encontrado"));

        Album album = Album.builder()
                .nome(request.getNome())
                .anoLancamento(request.getAnoLancamento())
                .artista(artista)
                .build();

        album = albumRepository.save(album);

        notificationService.notifyNewAlbum(album.getId(), album.getNome(), artista.getNome());

        return toResponse(album);
    }

    @Transactional
    public AlbumResponse atualizar(Long id, AlbumRequest request) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Álbum não encontrado"));

        album.setNome(request.getNome());
        album.setAnoLancamento(request.getAnoLancamento());

        album = albumRepository.save(album);
        return toResponse(album);
    }

    @Transactional
    public void deletar(Long id) {
        Album album = albumRepository.findByIdWithImagens(id)
                .orElseThrow(() -> new ResourceNotFoundException("Álbum não encontrado"));

        for (AlbumImagem imagem : album.getImagens()) {
            minioService.delete(imagem.getObjectKey());
        }

        albumRepository.delete(album);
    }

    @Transactional
    public ImagemResponse uploadImagem(Long albumId, MultipartFile file) {
        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new ResourceNotFoundException("Álbum não encontrado"));

        String objectKey = minioService.upload(file, albumId);

        AlbumImagem imagem = AlbumImagem.builder()
                .album(album)
                .objectKey(objectKey)
                .nomeOriginal(file.getOriginalFilename())
                .contentType(file.getContentType())
                .build();

        imagem = albumImagemRepository.save(imagem);

        return ImagemResponse.builder()
                .id(imagem.getId())
                .url(minioService.getPresignedUrl(objectKey))
                .nomeOriginal(imagem.getNomeOriginal())
                .createdAt(imagem.getCreatedAt())
                .build();
    }

    @Transactional
    public void deletarImagem(Long albumId, Long imagemId) {
        AlbumImagem imagem = albumImagemRepository.findById(imagemId)
                .orElseThrow(() -> new ResourceNotFoundException("Imagem não encontrada"));

        if (!imagem.getAlbum().getId().equals(albumId)) {
            throw new ResourceNotFoundException("Imagem não pertence ao álbum");
        }

        minioService.delete(imagem.getObjectKey());
        albumImagemRepository.delete(imagem);
    }

    private AlbumResponse toResponse(Album album) {
        List<ImagemResponse> imagens = album.getImagens().stream()
                .map(img -> ImagemResponse.builder()
                        .id(img.getId())
                        .url(minioService.getPresignedUrl(img.getObjectKey()))
                        .nomeOriginal(img.getNomeOriginal())
                        .createdAt(img.getCreatedAt())
                        .build())
                .toList();

        return AlbumResponse.fromEntity(album, imagens);
    }
}
