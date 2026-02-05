package com.taunay.controller;

import com.taunay.dto.request.AlbumRequest;
import com.taunay.dto.response.AlbumResponse;
import com.taunay.dto.response.ImagemResponse;
import com.taunay.service.AlbumService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@Tag(name = "Álbuns", description = "Gerenciamento de álbuns")
public class AlbumController {

    private final AlbumService albumService;

    @GetMapping("/api/v1/artistas/{artistaId}/albuns")
    @Operation(summary = "Listar álbuns do artista", description = "Retorna lista paginada de álbuns de um artista")
    public ResponseEntity<Page<AlbumResponse>> listarPorArtista(
            @PathVariable Long artistaId,
            @PageableDefault(size = 10, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(albumService.listarPorArtista(artistaId, pageable));
    }

    @GetMapping("/api/v1/albuns/{id}")
    @Operation(summary = "Buscar álbum", description = "Retorna álbum pelo ID")
    public ResponseEntity<AlbumResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(albumService.buscarPorId(id));
    }

    @PostMapping("/api/v1/artistas/{artistaId}/albuns")
    @Operation(summary = "Criar álbum", description = "Cria um novo álbum para um artista")
    public ResponseEntity<AlbumResponse> criar(@PathVariable Long artistaId, @Valid @RequestBody AlbumRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(albumService.criar(artistaId, request));
    }

    @PutMapping("/api/v1/albuns/{id}")
    @Operation(summary = "Atualizar álbum", description = "Atualiza um álbum existente")
    public ResponseEntity<AlbumResponse> atualizar(@PathVariable Long id, @Valid @RequestBody AlbumRequest request) {
        return ResponseEntity.ok(albumService.atualizar(id, request));
    }

    @DeleteMapping("/api/v1/albuns/{id}")
    @Operation(summary = "Remover álbum", description = "Remove um álbum pelo ID")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        albumService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/api/v1/albuns/{albumId}/imagens", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload de imagem", description = "Faz upload de uma imagem de capa para o álbum")
    public ResponseEntity<ImagemResponse> uploadImagem(@PathVariable Long albumId, @RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(albumService.uploadImagem(albumId, file));
    }

    @DeleteMapping("/api/v1/albuns/{albumId}/imagens/{imagemId}")
    @Operation(summary = "Remover imagem", description = "Remove uma imagem de capa do álbum")
    public ResponseEntity<Void> deletarImagem(@PathVariable Long albumId, @PathVariable Long imagemId) {
        albumService.deletarImagem(albumId, imagemId);
        return ResponseEntity.noContent().build();
    }
}
