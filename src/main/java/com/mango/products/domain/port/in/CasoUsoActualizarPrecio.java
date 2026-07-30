package com.mango.products.domain.port.in;

import com.mango.products.domain.model.Precio;
import java.math.BigDecimal;
import java.time.LocalDate;

public interface CasoUsoActualizarPrecio {
    Precio actualizarPrecio(Long productoId, Long precioId, BigDecimal valor, LocalDate fechaInicio, LocalDate fechaFin);
}
