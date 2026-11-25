package com.torrevarsovia.api.config;

import com.mercadopago.MercadoPagoConfig;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class MercadoPagoConfigInitializer {

    @Value("${app.mercadopago.access-token:${mercadopago.access-token:}}")
    private String accessToken;

    @PostConstruct
    public void init() {
        if (accessToken != null && !accessToken.isBlank() && !accessToken.contains("YOUR-MERCADO-PAGO")) {
            MercadoPagoConfig.setAccessToken(accessToken);
            log.info(">>> Mercado Pago configurado com sucesso! Token: {}...", accessToken.substring(0, Math.min(18, accessToken.length())));
        } else {
            log.warn(">>> Mercado Pago sem Access Token configurado. Usando modo simulado.");
        }
    }
}

