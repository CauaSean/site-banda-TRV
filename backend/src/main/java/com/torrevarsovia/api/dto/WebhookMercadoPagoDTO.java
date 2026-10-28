package com.torrevarsovia.api.dto;

import java.util.Map;

public record WebhookMercadoPagoDTO(
        String id,
        Boolean live_mode,
        String type,
        String date_created,
        String action,
        Map<String, Object> data
) {}

