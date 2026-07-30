package com.mango.products.domain.port.out;

import com.mango.products.domain.model.Producto;
import java.util.Optional;

public interface PuertoRepositorioProducto {
    Producto guardarProducto (Producto producto);
    Optional<Producto> buscarProductoPorId(Long id);
    boolean existeProductoPorId(Long id);
}
