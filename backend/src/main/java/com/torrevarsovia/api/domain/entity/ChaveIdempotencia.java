package com.torrevarsovia.api.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "chaves_idempotencia")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChaveIdempotencia {

    @Id
    @Column(length = 100, nullable = false)
    private String chave;

    @Column(name = "corpo_resposta", columnDefinition = "TEXT")
    private String corpoResposta;

    @Column(name = "status_http", nullable = false)
    private Integer statusHttp;

    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao = LocalDateTime.now();

    public ChaveIdempotencia(String chave, String corpoResposta, Integer statusHttp) {
        this.chave = chave;
        this.corpoResposta = corpoResposta;
        this.statusHttp = statusHttp;
        this.dataCriacao = LocalDateTime.now();
    }
}
