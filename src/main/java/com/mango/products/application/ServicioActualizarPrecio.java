package com.mango.products.application;

import com.mango.products.domain.exception.ExcepcionFechaPrecioInvalida;
import com.mango.products.domain.exception.ExcepcionPrecioNoEncontrado;
import com.mango.products.domain.exception.ExcepcionPrecioSolapado;
import com.mango.products.domain.exception.ExcepcionProductoNoEncontrado;
import com.mango.products.domain.model.Precio;
import com.mango.products.domain.port.in.CasoUsoActualizarPrecio;
import com.mango.products.domain.port.out.PuertoRepositorioPrecio;
import com.mango.products.domain.port.out.PuertoRepositorioProducto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class ServicioActualizarPrecio implements CasoUsoActualizarPrecio {

    private final PuertoRepositorioProducto puertoRepositorioProducto;
    private final PuertoRepositorioPrecio puertoRepositorioPrecio;

    public ServicioActualizarPrecio(PuertoRepositorioProducto puertoRepositorioProducto, PuertoRepositorioPrecio puertoRepositorioPrecio) {
        this.puertoRepositorioProducto = puertoRepositorioProducto;
        this.puertoRepositorioPrecio = puertoRepositorioPrecio;
    }

    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Precio actualizarPrecio(Long productoId, Long precioId, BigDecimal valor, LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaFin != null && !fechaInicio.isBefore(fechaFin)) {
            throw new ExcepcionFechaPrecioInvalida();
        }

        if (!puertoRepositorioProducto.existeProductoPorId(productoId)) {
            throw new ExcepcionProductoNoEncontrado(productoId);
        }

        puertoRepositorioPrecio.buscarPrecioPorIdYProductoId(precioId, productoId)
                .orElseThrow(() -> new ExcepcionPrecioNoEncontrado(precioId));

        if (puertoRepositorioPrecio.existeSolapamientoExcluyendo(productoId, fechaInicio, fechaFin, precioId)) {
            throw new ExcepcionPrecioSolapado();
        }

        Precio precioModificado = new Precio(precioId, productoId, valor, fechaInicio, fechaFin);
        return puertoRepositorioPrecio.guardarPrecio(precioModificado);
    }
}
