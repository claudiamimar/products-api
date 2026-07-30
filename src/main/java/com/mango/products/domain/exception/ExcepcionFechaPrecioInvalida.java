package com.mango.products.domain.exception;

public class ExcepcionFechaPrecioInvalida extends RuntimeException {
    public ExcepcionFechaPrecioInvalida() {
        super("La fecha de inicio debe ser anterior a la fecha de fin.");
    }
}
