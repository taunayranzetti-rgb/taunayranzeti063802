package com.taunay.controller;

import com.taunay.dto.response.RegionalResponse;
import com.taunay.service.RegionalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/regionais")
@RequiredArgsConstructor
@Tag(name = "Regionais", description = "Sincronização de regionais")
public class RegionalController {

    private final RegionalService regionalService;

    @GetMapping
    @Operation(summary = "Listar regionais ativos", description = "Retorna lista de regionais ativos")
    public ResponseEntity<List<RegionalResponse>> listar() {
        return ResponseEntity.ok(regionalService.listarAtivos());
    }

    @PostMapping("/sync")
    @Operation(summary = "Sincronizar regionais", description = "Sincroniza regionais com API externa")
    public ResponseEntity<Map<String, String>> sincronizar() {
        regionalService.sincronizar();
        return ResponseEntity.ok(Map.of("message", "Sincronização concluída com sucesso"));
    }
}
