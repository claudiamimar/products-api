package com.mango.products.domain.port.in;

import com.mango.products.domain.model.Precio;
import java.time.LocalDate;
import java.util.List;

public interface CasoUsoObtenerPrecios {
    Precio obtenerPrecioVigente(Long productoId, LocalDate fecha);
    List<Precio> obtenerHistorialPrecios(Long productoId);
}
