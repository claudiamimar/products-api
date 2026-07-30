package com.mango.products.domain.port.out;

import com.mango.products.domain.model.Precio;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PuertoRepositorioPrecio {
    Precio guardarPrecio(Precio precio);
    void eliminarPrecio(Precio precio);
    Optional<Precio> buscarPrecioPorIdYProductoId(Long id, Long productoId);
    Optional<Precio> buscarPrecioVigenteEnFecha(Long productoId, LocalDate fecha);
    List<Precio> buscarPorProductoIdOrdenadoPorFechaInicioAsc(Long productoId);
    boolean existeSolapamiento(Long productoId, LocalDate fechaInicio, LocalDate fechaFin);
    boolean existeSolapamientoExcluyendo(Long productoId, LocalDate fechaInicio, LocalDate fechaFin, Long precioExcluidoId);
}
