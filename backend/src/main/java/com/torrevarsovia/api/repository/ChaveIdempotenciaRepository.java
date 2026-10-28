package com.torrevarsovia.api.repository;

import com.torrevarsovia.api.domain.entity.ChaveIdempotencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ChaveIdempotenciaRepository extends JpaRepository<ChaveIdempotencia, String> {
    Optional<ChaveIdempotencia> findByChave(String chave);
}

