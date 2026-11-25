package com.torrevarsovia.api.service;

import com.mercadopago.client.common.IdentificationRequest;
import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.client.payment.PaymentCreateRequest;
import com.mercadopago.client.payment.PaymentPayerRequest;
import com.mercadopago.resources.payment.Payment;
import com.torrevarsovia.api.dto.PaymentDTOs.PaymentDTO;
import com.torrevarsovia.api.exception.NegocioException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PaymentService {

    public Payment processPayment(PaymentDTO dto) {
        try {
            PaymentClient client = new PaymentClient();

            String firstName = (dto.firstName() != null && !dto.firstName().isBlank()) ? dto.firstName() : "Comprador";
            String lastName = (dto.lastName() != null && !dto.lastName().isBlank()) ? dto.lastName() : "Teste";
            String cpf = (dto.cpf() != null && !dto.cpf().isBlank()) ? dto.cpf().replaceAll("\\D", "") : "19119119100";

            PaymentCreateRequest request = PaymentCreateRequest.builder()
                .transactionAmount(dto.transactionAmount())
                .description(dto.description())
                .paymentMethodId("pix")
                .payer(PaymentPayerRequest.builder()
                    .email(dto.email())
                    .firstName(firstName)
                    .lastName(lastName)
                    .identification(IdentificationRequest.builder()
                        .type("CPF")
                        .number(cpf)
                        .build())
                    .build())
                .build();

            return client.create(request);

        } catch (com.mercadopago.exceptions.MPApiException apiEx) {
            String details = apiEx.getApiResponse() != null ? apiEx.getApiResponse().getContent() : apiEx.getMessage();
            log.error("Erro API Mercado Pago: {}", details, apiEx);
            throw new NegocioException("Falha ao processar Pix no Mercado Pago: " + details);
        } catch (Exception e) {
            log.error("Erro ao gerar pagamento Pix no Mercado Pago: {}", e.getMessage(), e);
            throw new NegocioException("Falha ao processar pagamento Pix: " + e.getMessage());
        }
    }
}