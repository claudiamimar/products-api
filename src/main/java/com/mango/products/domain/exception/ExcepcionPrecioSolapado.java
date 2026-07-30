package com.mango.products.domain.exception;

public class ExcepcionPrecioSolapado extends RuntimeException {
    public ExcepcionPrecioSolapado() {
        super("El nuevo precio de este producto se solapa con un precio ya existente en ese periodo de tiempo.");
    }
}
