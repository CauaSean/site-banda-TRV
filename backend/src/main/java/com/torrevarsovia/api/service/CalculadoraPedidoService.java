package com.torrevarsovia.api.service;

import com.torrevarsovia.api.domain.entity.ItemPedido;
import com.torrevarsovia.api.domain.entity.Produto;
import com.torrevarsovia.api.domain.entity.VariacaoEstoque;
import com.torrevarsovia.api.dto.CheckoutDTOs.ItemCheckoutRequest;
import com.torrevarsovia.api.exception.NegocioException;
import com.torrevarsovia.api.exception.RecursoNaoEncontradoException;
import com.torrevarsovia.api.repository.ProdutoRepository;
import com.torrevarsovia.api.repository.VariacaoEstoqueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CalculadoraPedidoService {

    private final ProdutoRepository produtoRepository;
    private final VariacaoEstoqueRepository variacaoRepository;

    public record CalculoResultado(List<ItemPedido> itensValidados, BigDecimal valorTotal) {}

    /**
     * Calcula o valor total e valida cada item buscando o preço diretamente no banco.
     * O frontend NÃO tem autoridade sobre preços.
     */
    public CalculoResultado calcularEValidarItens(List<ItemCheckoutRequest> itensRequest) {
        List<ItemPedido> itens = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (ItemCheckoutRequest req : itensRequest) {
            Produto produto = produtoRepository.findById(req.produtoId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado: " + req.produtoId()));

            if (!produto.isAtivo()) {
                throw new NegocioException("O produto '" + produto.getNome() + "' não está ativo para venda");
            }

            VariacaoEstoque variacao = variacaoRepository.findById(req.variacaoId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Variação de tamanho não encontrada: " + req.variacaoId()));

            if (!variacao.getProduto().getId().equals(produto.getId())) {
                throw new NegocioException("A variação informada não pertence ao produto selecionado");
            }

            BigDecimal precoUnitario = produto.getPreco();
            ItemPedido item = new ItemPedido(produto, variacao, req.quantidade(), precoUnitario);
            itens.add(item);

            total = total.add(item.getSubtotal());
        }

        return new CalculoResultado(itens, total);
    }
}
