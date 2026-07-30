package com.mango.products.application;

import com.mango.products.domain.exception.ExcepcionFechaPrecioInvalida;
import com.mango.products.domain.exception.ExcepcionPrecioSolapado;
import com.mango.products.domain.model.Precio;
import com.mango.products.domain.port.out.PuertoRepositorioPrecio;
import com.mango.products.domain.port.out.PuertoRepositorioProducto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - ServicioAgregarPrecio")
class TestServicioAgregarPrecio {

    @Mock
    private PuertoRepositorioProducto puertoRepositorioProducto;

    @Mock
    private PuertoRepositorioPrecio puertoRepositorioPrecio;

    @InjectMocks
    private ServicioAgregarPrecio servicioAgregarPrecio;

    @Nested
    @DisplayName("Agregar Precio")
    class AgregarPrecio {

        @Test
        @DisplayName("Debe agregar un precio exitosamente si las fechas son correctas y no hay solapamiento")
        void agregarPrecio_exito() {
            given(puertoRepositorioProducto.existeProductoPorId(1L)).willReturn(true);
            given(puertoRepositorioPrecio.existeSolapamiento(1L, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 6, 30))).willReturn(false);
            
            Precio precioGuardado = new Precio(100L, 1L, new BigDecimal("99.99"), LocalDate.of(2024, 1, 1), LocalDate.of(2024, 6, 30));
            given(puertoRepositorioPrecio.guardarPrecio(any(Precio.class))).willReturn(precioGuardado);

            Precio resultado = servicioAgregarPrecio.agregarPrecio(1L, new BigDecimal("99.99"), LocalDate.of(2024, 1, 1), LocalDate.of(2024, 6, 30));

            assertThat(resultado.getId()).isEqualTo(100L);
        }

        @Test
        @DisplayName("Debe fallar si las fechas son inválidas")
        void agregarPrecio_fechasInvalidas() {
            assertThatThrownBy(() -> servicioAgregarPrecio.agregarPrecio(1L, new BigDecimal("99.99"), LocalDate.of(2024, 6, 30), LocalDate.of(2024, 1, 1)))
                    .isInstanceOf(ExcepcionFechaPrecioInvalida.class);

            then(puertoRepositorioProducto).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("Debe fallar si hay solapamiento de fechas")
        void agregarPrecio_solapamiento() {
            given(puertoRepositorioProducto.existeProductoPorId(1L)).willReturn(true);
            given(puertoRepositorioPrecio.existeSolapamiento(1L, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 6, 30))).willReturn(true);

            assertThatThrownBy(() -> servicioAgregarPrecio.agregarPrecio(1L, new BigDecimal("99.99"), LocalDate.of(2024, 1, 1), LocalDate.of(2024, 6, 30)))
                    .isInstanceOf(ExcepcionPrecioSolapado.class);

            then(puertoRepositorioPrecio).should(never()).guardarPrecio(any());
        }
    }
}
