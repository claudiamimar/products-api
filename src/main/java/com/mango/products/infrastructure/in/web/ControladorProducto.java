package com.mango.products.infrastructure.in.web;

import com.mango.products.domain.model.Producto;
import com.mango.products.domain.port.in.CasoUsoCrearProducto;
import com.mango.products.infrastructure.in.web.dto.RespuestaProducto;
import com.mango.products.infrastructure.in.web.dto.SolicitudCrearProducto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
@Tag(name = "Products", description = "Product management endpoints")
public class ControladorProducto {

    private final CasoUsoCrearProducto casoUsoCrearProducto;

    public ControladorProducto(CasoUsoCrearProducto casoUsoCrearProducto) {
        this.casoUsoCrearProducto = casoUsoCrearProducto;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Creación de un nuevo producto",
               responses = {
                   @ApiResponse(responseCode = "201", description = "Producto creado exitosamente"),
                   @ApiResponse(responseCode = "400", description = "Datos de solicitud no validos"),
               })
    public RespuestaProducto crearProducto(@Valid @RequestBody SolicitudCrearProducto solicitud) {
        Producto productoCreado = casoUsoCrearProducto.crearProducto(solicitud.nombre(), solicitud.descripcion());
        return RespuestaProducto.desdeDominio(productoCreado);
    }
}
