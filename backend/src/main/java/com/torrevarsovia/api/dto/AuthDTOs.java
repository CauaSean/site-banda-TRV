package com.torrevarsovia.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class AuthDTOs {

    public record LoginRequest(
            @NotBlank(message = "O e-mail é obrigatório")
            @Email(message = "E-mail inválido")
            String email,

            @NotBlank(message = "A senha é obrigatória")
            String senha
    ) {}

    public record LoginResponse(
            String token,
            String tipo,
            String email,
            String role
    ) {}
}

