package com.mango.products.infrastructure.in.web;

import com.mango.products.domain.exception.ExcepcionProductoNoEncontrado;
import com.mango.products.domain.model.Precio;
import com.mango.products.domain.model.Producto;
import com.mango.products.domain.port.in.CasoUsoActualizarPrecio;
import com.mango.products.domain.port.in.CasoUsoAgregarPrecio;
import com.mango.products.domain.port.in.CasoUsoEliminarPrecio;
import com.mango.products.domain.port.in.CasoUsoObtenerPrecios;
import com.mango.products.domain.port.out.PuertoRepositorioProducto;
import com.mango.products.infrastructure.in.web.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/products/{id}/prices")
@Tag(name = "Prices", description = "Price history management for products")
public class ControladorPrecio {

    private final CasoUsoAgregarPrecio casoUsoAgregarPrecio;
    private final CasoUsoObtenerPrecios casoUsoObtenerPrecios;
    private final CasoUsoActualizarPrecio casoUsoActualizarPrecio;
    private final CasoUsoEliminarPrecio casoUsoEliminarPrecio;
    private final PuertoRepositorioProducto puertoRepositorioProducto;

    public ControladorPrecio(CasoUsoAgregarPrecio casoUsoAgregarPrecio,
                             CasoUsoObtenerPrecios casoUsoObtenerPrecios,
                             CasoUsoActualizarPrecio casoUsoActualizarPrecio,
                             CasoUsoEliminarPrecio casoUsoEliminarPrecio,
                             PuertoRepositorioProducto puertoRepositorioProducto) {
        this.casoUsoAgregarPrecio = casoUsoAgregarPrecio;
        this.casoUsoObtenerPrecios = casoUsoObtenerPrecios;
        this.casoUsoActualizarPrecio = casoUsoActualizarPrecio;
        this.casoUsoEliminarPrecio = casoUsoEliminarPrecio;
        this.puertoRepositorioProducto = puertoRepositorioProducto;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a new price to a product",
               responses = {
                   @ApiResponse(responseCode = "201", description = "Precio agregado exitosamente"),
                   @ApiResponse(responseCode = "400", description = "Datos de solicitud no validos"),
                   @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
                   @ApiResponse(responseCode = "409", description = "Price period overlaps"),
                   @ApiResponse(responseCode = "422", description = "Invalid date range")
               })
    public RespuestaPrecio agregarPrecio(@PathVariable("id") Long productoId,
                                         @Valid @RequestBody SolicitudGuardarPrecio solicitud) {
        Precio precioAnadido = casoUsoAgregarPrecio.agregarPrecio(
                productoId, solicitud.valor(), solicitud.fechaInicio(), solicitud.fechaFin());
        return RespuestaPrecio.desdeDominio(precioAnadido);
    }

    @GetMapping
    @Operation(summary = "Get active price on a specific date or full history",
               description = "If ?date=YYYY-MM-DD is provided, returns the active price for that date. Otherwise, returns the full history.")
    public Object obtenerPrecios(@PathVariable("id") Long productoId,
                                 @RequestParam(name = "date", required = false) LocalDate fecha) {
        if (fecha != null) {
            Precio precioVigente = casoUsoObtenerPrecios.obtenerPrecioVigente(productoId, fecha);
            return RespuestaPrecioVigente.desdeDominio(precioVigente);
        } else {
            Producto producto = puertoRepositorioProducto.buscarProductoPorId(productoId)
                    .orElseThrow(() -> new ExcepcionProductoNoEncontrado(productoId));
            List<Precio> precios = casoUsoObtenerPrecios.obtenerHistorialPrecios(productoId);
            return RespuestaProductoConPrecios.desdeDominio(producto, precios);
        }
    }

    @PatchMapping("/{priceId}")
    @Operation(summary = "Update an existing price")
    public RespuestaPrecio actualizarPrecio(@PathVariable("id") Long productoId,
                                            @PathVariable("priceId") Long precioId,
                                            @Valid @RequestBody SolicitudGuardarPrecio solicitud) {
        Precio modificado = casoUsoActualizarPrecio.actualizarPrecio(
                productoId, precioId, solicitud.valor(), solicitud.fechaInicio(), solicitud.fechaFin());
        return RespuestaPrecio.desdeDominio(modificado);
    }

    @DeleteMapping("/{priceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an existing price")
    public void eliminarPrecio(@PathVariable("id") Long productoId,
                               @PathVariable("priceId") Long precioId) {
        casoUsoEliminarPrecio.eliminarPrecio(productoId, precioId);
    }
}
