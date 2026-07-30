package com.mango.products.application;

import com.mango.products.domain.model.Producto;
import com.mango.products.domain.port.out.PuertoRepositorioProducto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - ServicioCrearProducto")
class TestServicioCrearProducto {

    @Mock
    private PuertoRepositorioProducto puertoRepositorioProducto;

    @InjectMocks
    private ServicioCrearProducto servicioCrearProducto;

    @Test
    @DisplayName("Debe crear un producto exitosamente cuando el nombre no existe")
    void crearProducto_exito() {
        Producto simulado = new Producto(1L, "Zapatos", "Zapatos de cuero", null);
        given(puertoRepositorioProducto.guardarProducto(any(Producto.class))).willReturn(simulado);

        Producto resultado = servicioCrearProducto.crearProducto("Zapatos", "Zapatos de cuero");

        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getNombre()).isEqualTo("Zapatos");
        then(puertoRepositorioProducto).should().guardarProducto(any(Producto.class));
    }

}
