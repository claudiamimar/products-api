package com.mango.products.infrastructure.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mango.products.domain.model.Precio;
import java.math.BigDecimal;
import java.time.LocalDate;

public record RespuestaPrecio(
        @JsonProperty("id") Long id,
        @JsonProperty("value") BigDecimal valor,
        @JsonProperty("initDate") LocalDate fechaInicio,
        @JsonProperty("endDate") LocalDate fechaFin
) {
    public static RespuestaPrecio desdeDominio(Precio precio) {
        return new RespuestaPrecio(precio.getId(), precio.getValor(), precio.getFechaInicio(), precio.getFechaFin());
    }
}
