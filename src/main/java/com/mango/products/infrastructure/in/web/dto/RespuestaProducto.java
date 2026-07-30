package com.mango.products.infrastructure.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mango.products.domain.model.Producto;

public record RespuestaProducto(
        @JsonProperty("id") Long id,
        @JsonProperty("name") String nombre,
        @JsonProperty("description") String descripcion
) {
    public static RespuestaProducto desdeDominio(Producto producto) {
        return new RespuestaProducto(producto.getId(), producto.getNombre(), producto.getDescripcion());
    }
}
