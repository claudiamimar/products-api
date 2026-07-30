package com.mango.products.application;

import com.mango.products.domain.exception.ExcepcionPrecioVigenteNoEncontrado;
import com.mango.products.domain.exception.ExcepcionProductoNoEncontrado;
import com.mango.products.domain.model.Precio;
import com.mango.products.domain.port.in.CasoUsoObtenerPrecios;
import com.mango.products.domain.port.out.PuertoRepositorioPrecio;
import com.mango.products.domain.port.out.PuertoRepositorioProducto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ServicioObtenerPrecios implements CasoUsoObtenerPrecios {

    private final PuertoRepositorioProducto puertoRepositorioProducto;
    private final PuertoRepositorioPrecio puertoRepositorioPrecio;

    public ServicioObtenerPrecios(PuertoRepositorioProducto puertoRepositorioProducto, PuertoRepositorioPrecio puertoRepositorioPrecio) {
        this.puertoRepositorioProducto = puertoRepositorioProducto;
        this.puertoRepositorioPrecio = puertoRepositorioPrecio;
    }

    @Override
    @Transactional(readOnly = true)
    public Precio obtenerPrecioVigente(Long productoId, LocalDate fecha) {
        if (!puertoRepositorioProducto.existeProductoPorId(productoId)) {
            throw new ExcepcionProductoNoEncontrado(productoId);
        }
        return puertoRepositorioPrecio.buscarPrecioVigenteEnFecha(productoId, fecha)
                .orElseThrow(() -> new ExcepcionPrecioVigenteNoEncontrado(productoId, fecha));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Precio> obtenerHistorialPrecios(Long productoId) {
        if (!puertoRepositorioProducto.existeProductoPorId(productoId)) {
            throw new ExcepcionProductoNoEncontrado(productoId);
        }
        return puertoRepositorioPrecio.buscarPorProductoIdOrdenadoPorFechaInicioAsc(productoId);
    }
}
