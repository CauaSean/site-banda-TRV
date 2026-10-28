package com.torrevarsovia.api.repository;

import com.torrevarsovia.api.domain.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    Optional<Pedido> findByCodigoReferencia(String codigoReferencia);
    Optional<Pedido> findByChaveIdempotencia(String chaveIdempotencia);
    Optional<Pedido> findByMpPreferenceId(String mpPreferenceId);
}

