package com.torrevarsovia.api.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.torrevarsovia.api.domain.entity.ChaveIdempotencia;
import com.torrevarsovia.api.repository.ChaveIdempotenciaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IdempotenciaService {

    private final ChaveIdempotenciaRepository idempotenciaRepository;
    private final ObjectMapper objectMapper;

    public <T> Optional<T> buscarResposta(String chave, Class<T> classeRetorno) {
        if (chave == null || chave.isBlank()) {
            return Optional.empty();
        }

        return idempotenciaRepository.findByChave(chave).flatMap(registro -> {
            try {
                T resposta = objectMapper.readValue(registro.getCorpoResposta(), classeRetorno);
                return Optional.of(resposta);
            } catch (Exception e) {
                return Optional.empty();
            }
        });
    }

    @Transactional
    public void salvarResposta(String chave, Object resposta, int statusHttp) {
        if (chave == null || chave.isBlank()) {
            return;
        }

        try {
            String json = objectMapper.writeValueAsString(resposta);
            ChaveIdempotencia registro = new ChaveIdempotencia(chave, json, statusHttp);
            idempotenciaRepository.save(registro);
        } catch (Exception ignored) {
            // Log do erro se necessário
        }
    }
}
