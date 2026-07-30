package com.mango.products.infrastructure.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record SolicitudCrearProducto(
        @NotBlank(message = "El nombre del producto es obligatorio: ")
        @JsonProperty("name") String nombre,
        @JsonProperty("description") String descripcion
) {
}
