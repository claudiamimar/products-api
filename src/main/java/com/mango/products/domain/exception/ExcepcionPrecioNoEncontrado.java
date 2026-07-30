package com.mango.products.domain.exception;

public class ExcepcionPrecioNoEncontrado extends RuntimeException {
    public ExcepcionPrecioNoEncontrado(Long id) {
        super("Precio no encontrado o no corresponde al producto, identificador: " + id);
    }
}
