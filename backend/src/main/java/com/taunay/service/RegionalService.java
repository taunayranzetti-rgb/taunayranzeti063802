package com.taunay.service;

import com.taunay.dto.response.RegionalResponse;
import com.taunay.model.Regional;
import com.taunay.repository.RegionalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class RegionalService {

    private final RegionalRepository regionalRepository;
    private static final String API_URL = "https://integrador-argus-api.geia.vip/v1/regionais";

    @Transactional(readOnly = true)
    public List<RegionalResponse> listarAtivos() {
        return regionalRepository.findByAtivoTrue().stream()
                .map(RegionalResponse::fromEntity)
                .toList();
    }

    @Transactional
    public void sincronizar() {
        RestTemplate restTemplate = new RestTemplate();

        try {
            RegionalExternoDTO[] externos = restTemplate.getForObject(API_URL, RegionalExternoDTO[].class);

            if (externos == null) {
                log.warn("Resposta vazia da API de regionais");
                return;
            }

            Map<Integer, Regional> locaisMap = new HashMap<>();
            regionalRepository.findAllByAtivoTrue().forEach(r -> locaisMap.put(r.getIdExterno(), r));

            for (RegionalExternoDTO externo : externos) {
                Regional local = locaisMap.remove(externo.getId());

                if (local == null) {
                    Regional novo = Regional.builder()
                            .idExterno(externo.getId())
                            .nome(externo.getNome())
                            .ativo(true)
                            .build();
                    regionalRepository.save(novo);
                    log.info("Regional criado: {}", externo.getNome());
                } else if (!local.getNome().equals(externo.getNome())) {
                    local.setAtivo(false);
                    regionalRepository.save(local);

                    Regional novo = Regional.builder()
                            .idExterno(externo.getId())
                            .nome(externo.getNome())
                            .ativo(true)
                            .build();
                    regionalRepository.save(novo);
                    log.info("Regional atualizado: {} -> {}", local.getNome(), externo.getNome());
                }
            }

            for (Regional restante : locaisMap.values()) {
                restante.setAtivo(false);
                regionalRepository.save(restante);
                log.info("Regional inativado: {}", restante.getNome());
            }

            log.info("Sincronização concluída com sucesso");

        } catch (Exception e) {
            log.error("Erro ao sincronizar regionais: {}", e.getMessage());
            throw new RuntimeException("Falha na sincronização de regionais: " + e.getMessage());
        }
    }

    private static class RegionalExternoDTO {
        private Integer id;
        private String nome;

        public Integer getId() { return id; }
        public void setId(Integer id) { this.id = id; }
        public String getNome() { return nome; }
        public void setNome(String nome) { this.nome = nome; }
    }
}
