package com.torrevarsovia.api.controller;

import com.mercadopago.resources.payment.Payment;
import com.torrevarsovia.api.dto.PaymentDTOs.PaymentDTO;
import com.torrevarsovia.api.dto.PaymentDTOs.PaymentResponseDTO;
import com.torrevarsovia.api.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponseDTO> create(@RequestBody @Valid PaymentDTO dto) {
        Payment payment = paymentService.processPayment(dto);
        return ResponseEntity.ok(PaymentResponseDTO.fromEntity(payment));
    }
}