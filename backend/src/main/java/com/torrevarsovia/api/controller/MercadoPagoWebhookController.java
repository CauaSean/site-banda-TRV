package com.torrevarsovia.api.controller;

import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.resources.payment.Payment;
import com.torrevarsovia.api.domain.enums.StatusPedido;
import com.torrevarsovia.api.dto.WebhookMercadoPagoDTO;
import com.torrevarsovia.api.service.PedidoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class MercadoPagoWebhookController {

    private final PedidoService pedidoService;

    /**
     * Webhook chamado de forma assíncrona pelo Mercado Pago para notificar aprovação de pagamentos.
     */
    @PostMapping("/mercadopago")
    public ResponseEntity<Void> receberNotificacao(
            @RequestParam(value = "topic", required = false) String topic,
            @RequestParam(value = "id", required = false) String id,
            @RequestBody(required = false) WebhookMercadoPagoDTO body) {

        String paymentId = id;
        if (paymentId == null && body != null && body.data() != null) {
            Object dataId = body.data().get("id");
            if (dataId != null) {
                paymentId = dataId.toString();
            }
        }

        log.info("Webhook Mercado Pago recebido. Topic/Type: {}, Payment ID: {}", topic != null ? topic : (body != null ? body.type() : null), paymentId);

        if (paymentId != null) {
            try {
                PaymentClient paymentClient = new PaymentClient();
                Payment payment = paymentClient.get(Long.valueOf(paymentId));

                String externalReference = payment.getExternalReference();
                String mpStatus = payment.getStatus(); // "approved", "rejected", "cancelled", "pending"

                log.info("Status no Mercado Pago para ref {}: {}", externalReference, mpStatus);

                if (externalReference != null) {
                    StatusPedido statusPedido = switch (mpStatus) {
                        case "approved" -> StatusPedido.PAGO;
                        case "rejected" -> StatusPedido.FALHA;
                        case "cancelled" -> StatusPedido.CANCELADO;
                        default -> StatusPedido.AGUARDANDO_PAGAMENTO;
                    };

                    pedidoService.atualizarStatusPagamento(externalReference, statusPedido, paymentId);
                }
            } catch (Exception e) {
                log.error("Erro ao consultar pagamento no Mercado Pago: {}", e.getMessage());
            }
        }

        return ResponseEntity.ok().build();
    }
}
