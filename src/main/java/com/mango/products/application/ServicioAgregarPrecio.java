package com.mango.products.application;

import com.mango.products.domain.exception.ExcepcionFechaPrecioInvalida;
import com.mango.products.domain.exception.ExcepcionPrecioSolapado;
import com.mango.products.domain.exception.ExcepcionProductoNoEncontrado;
import com.mango.products.domain.model.Precio;
import com.mango.products.domain.port.in.CasoUsoAgregarPrecio;
import com.mango.products.domain.port.out.PuertoRepositorioPrecio;
import com.mango.products.domain.port.out.PuertoRepositorioProducto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class ServicioAgregarPrecio implements CasoUsoAgregarPrecio {

    private final PuertoRepositorioProducto puertoRepositorioProducto;
    private final PuertoRepositorioPrecio puertoRepositorioPrecio;

    public ServicioAgregarPrecio(PuertoRepositorioProducto puertoRepositorioProducto, PuertoRepositorioPrecio puertoRepositorioPrecio) {
        this.puertoRepositorioProducto = puertoRepositorioProducto;
        this.puertoRepositorioPrecio = puertoRepositorioPrecio;
    }

    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Precio agregarPrecio(Long productoId, BigDecimal valor, LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaFin != null && !fechaInicio.isBefore(fechaFin)) {
            throw new ExcepcionFechaPrecioInvalida();
        }
        
        if (!puertoRepositorioProducto.existeProductoPorId(productoId)) {
            throw new ExcepcionProductoNoEncontrado(productoId);
        }

        if (puertoRepositorioPrecio.existeSolapamiento(productoId, fechaInicio, fechaFin)) {
            throw new ExcepcionPrecioSolapado();
        }

        Precio nuevoPrecio = new Precio(productoId, valor, fechaInicio, fechaFin);
        return puertoRepositorioPrecio.guardarPrecio(nuevoPrecio);
    }
}
