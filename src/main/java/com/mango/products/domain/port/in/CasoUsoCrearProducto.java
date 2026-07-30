package com.mango.products.domain.port.in;

import com.mango.products.domain.model.Producto;

public interface CasoUsoCrearProducto {
    Producto crearProducto(String nombre, String descripcion);
}
