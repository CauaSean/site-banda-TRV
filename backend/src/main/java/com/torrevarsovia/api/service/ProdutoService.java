package com.torrevarsovia.api.service;

import com.torrevarsovia.api.domain.entity.Produto;
import com.torrevarsovia.api.domain.entity.VariacaoEstoque;
import com.torrevarsovia.api.dto.ProdutoDTOs.*;
import com.torrevarsovia.api.exception.RecursoNaoEncontradoException;
import com.torrevarsovia.api.repository.ProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    public List<ProdutoResponse> listarAtivos() {
        return produtoRepository.findByAtivoTrue().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public ProdutoResponse buscarPorId(Long id) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado: " + id));
        return toResponseDTO(produto);
    }

    @Transactional
    public ProdutoResponse criarProduto(CriarProdutoRequest request) {
        Produto produto = new Produto(
                request.nome(),
                request.descricao(),
                request.preco(),
                request.imagemUrl()
        );

        if (request.variacoes() != null) {
            for (CriarVariacaoRequest varReq : request.variacoes()) {
                VariacaoEstoque variacao = new VariacaoEstoque(produto, varReq.tamanho(), varReq.quantidadeEstoque());
                produto.adicionarVariacao(variacao);
            }
        }

        Produto salvo = produtoRepository.save(produto);
        return toResponseDTO(salvo);
    }

    private ProdutoResponse toResponseDTO(Produto p) {
        List<VariacaoResponse> variacoesDTO = p.getVariacoes().stream()
                .map(v -> new VariacaoResponse(v.getId(), v.getTamanho(), v.getQuantidadeEstoque()))
                .toList();

        boolean emEstoque = p.getVariacoes().stream()
                .anyMatch(v -> v.getQuantidadeEstoque() != null && v.getQuantidadeEstoque() > 0);

        return new ProdutoResponse(
                p.getId(),
                p.getNome(),
                p.getDescricao(),
                p.getPreco(),
                p.getImagemUrl(),
                emEstoque,
                variacoesDTO
        );
    }
}
