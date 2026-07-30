package com.mango.products.infrastructure.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mango.products.domain.model.Producto;
import com.mango.products.domain.model.Precio;
import java.util.List;

public record RespuestaProductoConPrecios(
        @JsonProperty("name") String nombre,
        @JsonProperty("description") String descripcion,
        @JsonProperty("prices") List<RespuestaPrecioParcial> precios
) {
    public static RespuestaProductoConPrecios desdeDominio(Producto producto, List<Precio> preciosHistorial) {
        List<RespuestaPrecioParcial> precios = preciosHistorial.stream()
                .map(RespuestaPrecioParcial::desdeDominio)
                .toList();
        return new RespuestaProductoConPrecios(producto.getNombre(), producto.getDescripcion(), precios);
    }
}
