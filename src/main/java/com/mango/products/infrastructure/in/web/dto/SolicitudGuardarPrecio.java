package com.mango.products.infrastructure.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public record SolicitudGuardarPrecio(
        @NotNull(message = "Se requiere un valor")
        @Positive(message = "Debe ser un valor positivo")
        @JsonProperty("value") BigDecimal valor,
        @NotNull(message = "Se requiere una fecha de inicio")
        @JsonProperty("initDate") LocalDate fechaInicio,
        @JsonProperty("endDate") LocalDate fechaFin
) {
}
