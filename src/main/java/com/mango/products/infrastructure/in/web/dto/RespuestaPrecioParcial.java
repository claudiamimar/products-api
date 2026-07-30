package com.mango.products.infrastructure.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mango.products.domain.model.Precio;
import java.math.BigDecimal;
import java.time.LocalDate;

public record RespuestaPrecioParcial(
        @JsonProperty("value") BigDecimal valor,
        @JsonProperty("initDate") LocalDate fechaInicio,
        @JsonProperty("endDate") LocalDate fechaFin
) {
    public static RespuestaPrecioParcial desdeDominio(Precio precio) {
        return new RespuestaPrecioParcial(precio.getValor(), precio.getFechaInicio(), precio.getFechaFin());
    }
}
