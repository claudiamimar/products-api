package com.mango.products.domain.model;

import java.time.LocalDateTime;

public class Producto {
    private Long id;
    private String nombre;
    private String descripcion;
    private LocalDateTime fechaCreacion;

    public Producto(Long id, String nombre, String descripcion, LocalDateTime fechaCreacion) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.fechaCreacion = fechaCreacion;
    }

    public Producto(String nombre, String descripcion) {
        this(null, nombre, descripcion, null);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}
