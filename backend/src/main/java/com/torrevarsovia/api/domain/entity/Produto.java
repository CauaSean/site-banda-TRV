package com.torrevarsovia.api.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "produtos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    /**
     * Armazenamos a URL da imagem (ou caminho relativo /uploads/xyz.jpg),
     * e NUNCA o arquivo binário direto no PostgreSQL.
     */
    @Column(name = "imagem_url")
    private String imagemUrl;

    @Column(nullable = false)
    private boolean ativo = true;

    @OneToMany(mappedBy = "produto", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VariacaoEstoque> variacoes = new ArrayList<>();

    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao = LocalDateTime.now();

    public Produto(String nome, String descricao, BigDecimal preco, String imagemUrl) {
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.imagemUrl = imagemUrl;
        this.ativo = true;
        this.dataCriacao = LocalDateTime.now();
    }

    public void adicionarVariacao(VariacaoEstoque variacao) {
        variacoes.add(variacao);
        variacao.setProduto(this);
    }
}
