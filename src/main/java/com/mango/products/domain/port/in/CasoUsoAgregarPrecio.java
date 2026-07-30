package com.mango.products.domain.port.in;

import com.mango.products.domain.model.Precio;
import java.math.BigDecimal;
import java.time.LocalDate;

public interface CasoUsoAgregarPrecio {
    Precio agregarPrecio(Long productoId, BigDecimal valor, LocalDate fechaInicio, LocalDate fechaFin);
}
