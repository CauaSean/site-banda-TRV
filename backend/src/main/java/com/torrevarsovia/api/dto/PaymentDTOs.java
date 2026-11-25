package com.torrevarsovia.api.dto;

import com.mercadopago.resources.payment.Payment;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class PaymentDTOs {

    public record PaymentDTO(
        @NotNull(message = "O valor é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor mínimo é 0.01")
        BigDecimal transactionAmount,

        @NotBlank(message = "A descrição é obrigatória")
        String description,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "E-mail inválido")
        String email,

        String firstName,
        String lastName,
        String cpf
    ) {}

    public record PaymentResponseDTO(
        Long id,
        String status,
        String statusDetail,
        String qrCode,
        String qrCodeBase64
    ) {
        public static PaymentResponseDTO fromEntity(Payment payment) {
            String qrCode = null;
            String qrCodeBase64 = null;

            if (payment.getPointOfInteraction() != null &&
                payment.getPointOfInteraction().getTransactionData() != null) {
                qrCode = payment.getPointOfInteraction().getTransactionData().getQrCode();
                qrCodeBase64 = payment.getPointOfInteraction().getTransactionData().getQrCodeBase64();
            }

            return new PaymentResponseDTO(
                payment.getId(),
                payment.getStatus(),
                payment.getStatusDetail(),
                qrCode,
                qrCodeBase64
            );
        }
    }
}