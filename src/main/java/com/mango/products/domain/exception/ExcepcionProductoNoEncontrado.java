package com.mango.products.domain.exception;

public class ExcepcionProductoNoEncontrado extends RuntimeException {
    public ExcepcionProductoNoEncontrado(Long id) {
        super("Producto no encontrado con el identificador: " + id);
    }
}
