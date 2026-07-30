package com.mango.products.infrastructure.in.web.dto;

import java.time.LocalDateTime;
import java.util.List;

public record RespuestaError(
        int status,
        String error,
        String message,
        List<String> details,
        LocalDateTime timestamp
) {
}
