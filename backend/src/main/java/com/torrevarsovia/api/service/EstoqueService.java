package com.torrevarsovia.api.service;

import com.torrevarsovia.api.domain.entity.VariacaoEstoque;
import com.torrevarsovia.api.exception.EstoqueInsuficienteException;
import com.torrevarsovia.api.exception.RecursoNaoEncontradoException;
import com.torrevarsovia.api.repository.VariacaoEstoqueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EstoqueService {

    private final VariacaoEstoqueRepository variacaoRepository;

    /**
     * Decrementa o estoque de forma atômica com lock no banco para evitar race conditions.
     */
    @Transactional
    public VariacaoEstoque decrementarEstoqueComLock(Long variacaoId, Integer quantidade) {
        VariacaoEstoque variacao = variacaoRepository.findByIdWithLock(variacaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Variação de estoque não encontrada: " + variacaoId));

        if (variacao.getQuantidadeEstoque() < quantidade) {
            throw new EstoqueInsuficienteException(
                    "Estoque insuficiente para o tamanho '" + variacao.getTamanho() +
                    "'. Disponível: " + variacao.getQuantidadeEstoque() + ", Solicitado: " + quantidade
            );
        }

        variacao.setQuantidadeEstoque(variacao.getQuantidadeEstoque() - quantidade);
        return variacaoRepository.save(variacao);
    }

    /**
     * Devolve o estoque caso o pagamento expire ou seja cancelado.
     */
    @Transactional
    public void estornarEstoque(Long variacaoId, Integer quantidade) {
        VariacaoEstoque variacao = variacaoRepository.findById(variacaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Variação de estoque não encontrada: " + variacaoId));

        variacao.setQuantidadeEstoque(variacao.getQuantidadeEstoque() + quantidade);
        variacaoRepository.save(variacao);
    }

    /**
     * Atualização manual pelo Admin.
     */
    @Transactional
    public VariacaoEstoque atualizarEstoque(Long variacaoId, Integer novaQuantidade) {
        VariacaoEstoque variacao = variacaoRepository.findById(variacaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Variação de estoque não encontrada: " + variacaoId));

        variacao.setQuantidadeEstoque(novaQuantidade);
        return variacaoRepository.save(variacao);
    }
}
