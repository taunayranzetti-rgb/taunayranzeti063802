package com.taunay.controller;

import com.taunay.dto.request.ArtistaRequest;
import com.taunay.dto.response.ArtistaResponse;
import com.taunay.service.ArtistaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/artistas")
@RequiredArgsConstructor
@Tag(name = "Artistas", description = "Gerenciamento de artistas")
public class ArtistaController {

    private final ArtistaService artistaService;

    @GetMapping
    @Operation(summary = "Listar artistas", description = "Retorna lista paginada de artistas")
    public ResponseEntity<Page<ArtistaResponse>> listar(
            @RequestParam(required = false) String nome,
            @PageableDefault(size = 10, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(artistaService.listar(nome, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar artista", description = "Retorna artista pelo ID")
    public ResponseEntity<ArtistaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(artistaService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Criar artista", description = "Cria um novo artista")
    public ResponseEntity<ArtistaResponse> criar(@Valid @RequestBody ArtistaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(artistaService.criar(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar artista", description = "Atualiza um artista existente")
    public ResponseEntity<ArtistaResponse> atualizar(@PathVariable Long id, @Valid @RequestBody ArtistaRequest request) {
        return ResponseEntity.ok(artistaService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover artista", description = "Remove um artista pelo ID")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        artistaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
