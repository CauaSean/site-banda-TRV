package com.torrevarsovia.api.controller;

import com.torrevarsovia.api.domain.entity.VariacaoEstoque;
import com.torrevarsovia.api.dto.ProdutoDTOs.*;
import com.torrevarsovia.api.service.EstoqueService;
import com.torrevarsovia.api.service.ProdutoService;
import com.torrevarsovia.api.service.UploadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ProdutoService produtoService;
    private final EstoqueService estoqueService;
    private final UploadService uploadService;

    /**
     * Cadastro de novos produtos e variações de tamanho para a banda.
     */
    @PostMapping("/produtos")
    public ResponseEntity<ProdutoResponse> criarProduto(@Valid @RequestBody CriarProdutoRequest request) {
        ProdutoResponse criado = produtoService.criarProduto(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    /**
     * Atualização direta de estoque de uma variação (P, M, G, etc).
     */
    @PatchMapping("/estoque/{variacaoId}")
    public ResponseEntity<Map<String, Object>> atualizarEstoque(
            @PathVariable Long variacaoId,
            @Valid @RequestBody AtualizarEstoqueRequest request) {

        VariacaoEstoque atualizada = estoqueService.atualizarEstoque(variacaoId, request.quantidade());
        return ResponseEntity.ok(Map.of(
                "variacaoId", atualizada.getId(),
                "tamanho", atualizada.getTamanho(),
                "novaQuantidade", atualizada.getQuantidadeEstoque()
        ));
    }

    /**
     * Upload de fotos de merchandising.
     * Recebe multipart/form-data e devolve a URL pública para ser salva com o produto.
     */
    @PostMapping(value = "/upload-imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> uploadImagem(@RequestParam("arquivo") MultipartFile arquivo) {
        String urlImagem = uploadService.salvarImagem(arquivo);
        return ResponseEntity.ok(Map.of("url", urlImagem));
    }
}
