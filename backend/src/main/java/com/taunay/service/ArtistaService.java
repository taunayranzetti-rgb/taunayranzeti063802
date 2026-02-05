package com.taunay.service;

import com.taunay.dto.request.ArtistaRequest;
import com.taunay.dto.response.ArtistaResponse;
import com.taunay.exception.ResourceNotFoundException;
import com.taunay.model.Artista;
import com.taunay.repository.AlbumRepository;
import com.taunay.repository.ArtistaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ArtistaService {

    private final ArtistaRepository artistaRepository;
    private final AlbumRepository albumRepository;

    @Transactional(readOnly = true)
    public Page<ArtistaResponse> listar(String nome, Pageable pageable) {
        Page<Artista> artistas;

        if (nome != null && !nome.isBlank()) {
            artistas = artistaRepository.findByNomeContainingIgnoreCase(nome, pageable);
        } else {
            artistas = artistaRepository.findAll(pageable);
        }

        return artistas.map(artista -> {
            Long qtdAlbuns = albumRepository.countByArtistaId(artista.getId());
            return ArtistaResponse.fromEntity(artista, qtdAlbuns);
        });
    }

    @Transactional(readOnly = true)
    public ArtistaResponse buscarPorId(Long id) {
        Artista artista = artistaRepository.findByIdWithAlbuns(id);
        if (artista == null) {
            throw new ResourceNotFoundException("Artista não encontrado");
        }
        return ArtistaResponse.fromEntity(artista);
    }

    @Transactional
    public ArtistaResponse criar(ArtistaRequest request) {
        Artista artista = Artista.builder()
                .nome(request.getNome())
                .build();

        artista = artistaRepository.save(artista);
        return ArtistaResponse.fromEntity(artista, 0L);
    }

    @Transactional
    public ArtistaResponse atualizar(Long id, ArtistaRequest request) {
        Artista artista = artistaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Artista não encontrado"));

        artista.setNome(request.getNome());
        artista = artistaRepository.save(artista);

        Long qtdAlbuns = albumRepository.countByArtistaId(artista.getId());
        return ArtistaResponse.fromEntity(artista, qtdAlbuns);
    }

    @Transactional
    public void deletar(Long id) {
        if (!artistaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Artista não encontrado");
        }
        artistaRepository.deleteById(id);
    }
}
