package com.mango.products.infrastructure.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mango.products.domain.model.Precio;
import java.math.BigDecimal;

public record RespuestaPrecioVigente(
        @JsonProperty("value") BigDecimal valor
) {
    public static RespuestaPrecioVigente desdeDominio(Precio precio) {
        return new RespuestaPrecioVigente(precio.getValor());
    }
}
