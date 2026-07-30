package com.mango.products.application;

import com.mango.products.domain.model.Producto;
import com.mango.products.domain.port.in.CasoUsoCrearProducto;
import com.mango.products.domain.port.out.PuertoRepositorioProducto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicioCrearProducto implements CasoUsoCrearProducto {

    private final PuertoRepositorioProducto puertoRepositorioProducto;

    public ServicioCrearProducto(PuertoRepositorioProducto puertoRepositorioProducto) {
        this.puertoRepositorioProducto = puertoRepositorioProducto;
    }

    @Override
    @Transactional
    public Producto crearProducto(String nombre, String descripcion) {
        Producto nuevoProducto = new Producto(nombre, descripcion);
        return puertoRepositorioProducto.guardarProducto(nuevoProducto);
    }
}
