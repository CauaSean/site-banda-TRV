package com.torrevarsovia.api.controller;

import com.torrevarsovia.api.domain.entity.Pedido;
import com.torrevarsovia.api.dto.CheckoutDTOs.CheckoutRequest;
import com.torrevarsovia.api.dto.CheckoutDTOs.CheckoutResponse;
import com.torrevarsovia.api.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final PedidoService pedidoService;

    /**
     * Processa a criação do pedido e gera a URL de checkout do Mercado Pago.
     * Suporta cabeçalho 'X-Idempotency-Key' para evitar cobranças em duplicidade.
     */
    @PostMapping
    public ResponseEntity<CheckoutResponse> criarPedido(
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody CheckoutRequest request) {

        CheckoutResponse response = pedidoService.processarCheckout(request, idempotencyKey);
        return ResponseEntity.ok(response);
    }

    /**
     * Permite ao frontend consultar o status do pedido (polling ou confirmação após retorno do MP)
     */
    @GetMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> consultarStatus(@PathVariable Long id) {
        Pedido pedido = pedidoService.buscarPorId(id);
        return ResponseEntity.ok(Map.of(
                "pedidoId", pedido.getId(),
                "codigoReferencia", pedido.getCodigoReferencia(),
                "status", pedido.getStatus().name(),
                "valorTotal", pedido.getValorTotal()
        ));
    }
}
