package com.torrevarsovia.api.domain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "variacoes_estoque")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VariacaoEstoque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produto_id", nullable = false)
    @JsonIgnore
    private Produto produto;

    @Column(nullable = false, length = 20)
    private String tamanho; // Ex: "P", "M", "G", "GG", "UNICO"

    @Column(nullable = false)
    private Integer quantidadeEstoque = 0;

    /**
     * Versão para controle de concorrência otimista (evita race conditions)
     */
    @Version
    private Long versao;

    public VariacaoEstoque(Produto produto, String tamanho, Integer quantidadeEstoque) {
        this.produto = produto;
        this.tamanho = tamanho;
        this.quantidadeEstoque = quantidadeEstoque;
    }
}
