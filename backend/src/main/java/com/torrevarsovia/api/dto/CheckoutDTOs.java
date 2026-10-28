package com.torrevarsovia.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public class CheckoutDTOs {

    public record ItemCheckoutRequest(
            @NotNull(message = "ID do produto é obrigatório")
            Long produtoId,

            @NotNull(message = "ID da variação de tamanho é obrigatório")
            Long variacaoId,

            @NotNull(message = "Quantidade é obrigatória")
            @Min(value = 1, message = "A quantidade mínima é 1")
            Integer quantidade
    ) {}

    public record CheckoutRequest(
            @NotBlank(message = "Nome do cliente é obrigatório")
            String clienteNome,

            @NotBlank(message = "E-mail do cliente é obrigatório")
            @Email(message = "E-mail do cliente inválido")
            String clienteEmail,

            String clienteTelefone,
            String clienteEndereco,

            @NotEmpty(message = "O carrinho não pode estar vazio")
            @Valid
            List<ItemCheckoutRequest> itens
    ) {}

    public record CheckoutResponse(
            Long pedidoId,
            String codigoReferencia,
            BigDecimal valorTotal,
            String preferenceId,
            String initPoint,
            String status
    ) {}
}

