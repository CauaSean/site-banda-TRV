package com.torrevarsovia.api.repository;

import com.torrevarsovia.api.domain.entity.VariacaoEstoque;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface VariacaoEstoqueRepository extends JpaRepository<VariacaoEstoque, Long> {

    /**
     * Lock pessimista para garantir que duas requisições simultâneas não
     * comprem o mesmo estoque ao mesmo milissegundo (evita estoque negativo).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM VariacaoEstoque v WHERE v.id = :id")
    Optional<VariacaoEstoque> findByIdWithLock(@Param("id") Long id);
}

