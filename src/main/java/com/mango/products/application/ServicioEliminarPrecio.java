package com.mango.products.application;

import com.mango.products.domain.exception.ExcepcionPrecioNoEncontrado;
import com.mango.products.domain.exception.ExcepcionProductoNoEncontrado;
import com.mango.products.domain.model.Precio;
import com.mango.products.domain.port.in.CasoUsoEliminarPrecio;
import com.mango.products.domain.port.out.PuertoRepositorioPrecio;
import com.mango.products.domain.port.out.PuertoRepositorioProducto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicioEliminarPrecio implements CasoUsoEliminarPrecio {

    private final PuertoRepositorioProducto puertoRepositorioProducto;
    private final PuertoRepositorioPrecio puertoRepositorioPrecio;

    public ServicioEliminarPrecio(PuertoRepositorioProducto puertoRepositorioProducto, PuertoRepositorioPrecio puertoRepositorioPrecio) {
        this.puertoRepositorioProducto = puertoRepositorioProducto;
        this.puertoRepositorioPrecio = puertoRepositorioPrecio;
    }

    @Override
    @Transactional
    public void eliminarPrecio(Long productoId, Long precioId) {
        if (!puertoRepositorioProducto.existeProductoPorId(productoId)) {
            throw new ExcepcionProductoNoEncontrado(productoId);
        }
        Precio precio = puertoRepositorioPrecio.buscarPrecioPorIdYProductoId(precioId, productoId)
                .orElseThrow(() -> new ExcepcionPrecioNoEncontrado(precioId));
        puertoRepositorioPrecio.eliminarPrecio(precio);
    }
}
