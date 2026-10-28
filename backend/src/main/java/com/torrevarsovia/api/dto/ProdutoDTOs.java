package com.torrevarsovia.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public class ProdutoDTOs {

    public record VariacaoResponse(
            Long id,
            String tamanho,
            Integer quantidadeEstoque
    ) {}

    public record ProdutoResponse(
            Long id,
            String nome,
            String descricao,
            BigDecimal preco,
            String imagemUrl,
            boolean emEstoque,
            List<VariacaoResponse> variacoes
    ) {}

    public record CriarVariacaoRequest(
            @NotBlank(message = "O tamanho é obrigatório")
            String tamanho,

            @NotNull(message = "A quantidade inicial de estoque é obrigatória")
            Integer quantidadeEstoque
    ) {}

    public record CriarProdutoRequest(
            @NotBlank(message = "O nome do produto é obrigatório")
            String nome,

            String descricao,

            @NotNull(message = "O preço é obrigatório")
            @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
            BigDecimal preco,

            String imagemUrl,

            List<CriarVariacaoRequest> variacoes
    ) {}

    public record AtualizarEstoqueRequest(
            @NotNull(message = "A quantidade é obrigatória")
            Integer quantidade
    ) {}
}

