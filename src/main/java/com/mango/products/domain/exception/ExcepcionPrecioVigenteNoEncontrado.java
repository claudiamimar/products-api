package com.mango.products.domain.exception;

import java.time.LocalDate;

public class ExcepcionPrecioVigenteNoEncontrado extends RuntimeException {
    public ExcepcionPrecioVigenteNoEncontrado(Long productoId, LocalDate fecha) {
        super("No se encontró ningún precio vigente para el producto " + productoId + " en la fecha " + fecha);
    }
}
