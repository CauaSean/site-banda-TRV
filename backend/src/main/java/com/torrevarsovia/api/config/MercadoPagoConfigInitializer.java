package com.torrevarsovia.api.config;

import com.mercadopago.MercadoPagoConfig;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MercadoPagoConfigInitializer {

    @Value("${app.mercadopago.access-token}")
    private String accessToken;

    @PostConstruct
    public void init() {
        if (accessToken != null && !accessToken.isBlank() && !accessToken.contains("YOUR-MERCADO-PAGO")) {
            MercadoPagoConfig.setAccessToken(accessToken);
        }
    }
}

