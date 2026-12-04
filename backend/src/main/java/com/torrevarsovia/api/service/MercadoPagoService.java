package com.torrevarsovia.api.service;

import com.mercadopago.client.preference.*;
import com.mercadopago.resources.preference.Preference;
import com.torrevarsovia.api.domain.entity.Pedido;
import com.torrevarsovia.api.exception.NegocioException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class MercadoPagoService {

    @Value("${mercadopago.access-token:${app.mercadopago.access-token:}}")
    private String accessToken;

    @Value("${app.mercadopago.notification-url}")
    private String notificationUrl;

    @Value("${app.mercadopago.back-urls.success}")
    private String backUrlSuccess;

    @Value("${app.mercadopago.back-urls.pending}")
    private String backUrlPending;

    @Value("${app.mercadopago.back-urls.failure}")
    private String backUrlFailure;

    public record PreferenciaResultado(String preferenceId, String initPoint) {}

    /**
     * Cria a preferência de pagamento no Mercado Pago.
     * Caso o token ainda seja o de exemplo, retorna um mock seguro para testes locais.
     */
    public PreferenciaResultado criarPreferencia(Pedido pedido) {
        if (accessToken == null || accessToken.isBlank() || accessToken.contains("YOUR-MERCADO-PAGO")) {
            log.warn("Mercado Pago Access Token de teste padrão detectado. Gerando checkout simulado.");
            String mockId = "MOCK-PREF-" + UUID.randomUUID();
            String mockUrl = "https://sandbox.mercadopago.com.br/checkout/v1/redirect?pref_id=" + mockId;
            return new PreferenciaResultado(mockId, mockUrl);
        }

        try {
            PreferenceClient client = new PreferenceClient();

            List<PreferenceItemRequest> items = new ArrayList<>();
            pedido.getItens().forEach(item -> {
                PreferenceItemRequest itemRequest = PreferenceItemRequest.builder()
                        .id(item.getProduto().getId().toString())
                        .title(item.getProduto().getNome() + " (" + item.getVariacao().getTamanho() + ")")
                        .quantity(item.getQuantidade())
                        .unitPrice(item.getPrecoUnitario())
                        .currencyId("BRL")
                        .build();
                items.add(itemRequest);
            });

            PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
                    .success(backUrlSuccess)
                    .pending(backUrlPending)
                    .failure(backUrlFailure)
                    .build();

            PreferencePayerRequest payer = PreferencePayerRequest.builder()
                    .name(pedido.getClienteNome())
                    .email(pedido.getClienteEmail())
                    .build();

            // O Mercado Pago recusa auto_return quando a URL de sucesso é localhost/http.
            boolean urlPublica = backUrlSuccess != null && backUrlSuccess.startsWith("https://")
                    && !backUrlSuccess.contains("localhost") && !backUrlSuccess.contains("127.0.0.1");

            PreferenceRequest preferenceRequest = PreferenceRequest.builder()
                    .externalReference(pedido.getCodigoReferencia())
                    .items(items)
                    .payer(payer)
                    .backUrls(backUrls)
                    .notificationUrl(notificationUrl)
                    .autoReturn(urlPublica ? "approved" : null)
                    .build();

            Preference preference = client.create(preferenceRequest);
            return new PreferenciaResultado(preference.getId(), preference.getInitPoint());

        } catch (com.mercadopago.exceptions.MPApiException e) {
            String detalhe = e.getApiResponse() != null ? e.getApiResponse().getContent() : e.getMessage();
            log.error("Mercado Pago recusou a preferência (HTTP {}): {}", e.getStatusCode(), detalhe);
            throw new NegocioException("Erro ao gerar link de pagamento no Mercado Pago: " + detalhe);
        } catch (Exception e) {
            log.error("Erro ao comunicar com Mercado Pago: {}", e.getMessage(), e);
            throw new NegocioException("Erro ao gerar link de pagamento no Mercado Pago: " + e.getMessage());
        }
    }
}
