package com.mango.products.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Precio {
    private Long id;
    private Long productoId;
    private BigDecimal valor;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    public Precio(Long id, Long productoId, BigDecimal valor, LocalDate fechaInicio, LocalDate fechaFin) {
        this.id = id;
        this.productoId = productoId;
        this.valor = valor;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public Precio(Long productoId, BigDecimal valor, LocalDate fechaInicio, LocalDate fechaFin) {
        this(null, productoId, valor, fechaInicio, fechaFin);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }
}
