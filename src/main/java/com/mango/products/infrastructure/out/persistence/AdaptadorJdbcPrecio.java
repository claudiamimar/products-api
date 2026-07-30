package com.mango.products.infrastructure.out.persistence;

import com.mango.products.domain.model.Precio;
import com.mango.products.domain.port.out.PuertoRepositorioPrecio;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class AdaptadorJdbcPrecio implements PuertoRepositorioPrecio {

    private final JdbcClient jdbcClient;

    public AdaptadorJdbcPrecio(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public Precio guardarPrecio(Precio precio) {
        if (precio.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcClient.sql("INSERT INTO product_prices (product_id, value, init_date, end_date) VALUES (?, ?, ?, ?)")
                    .param(precio.getProductoId())
                    .param(precio.getValor())
                    .param(precio.getFechaInicio())
                    .param(precio.getFechaFin())
                    .update(keyHolder, "id");
            Optional.ofNullable(keyHolder.getKey())
                    .map(Number::longValue)
                    .ifPresent(precio::setId);
            return precio;
        } else {
            jdbcClient.sql("UPDATE product_prices SET product_id = ?, value = ?, init_date = ?, end_date = ? WHERE id = ?")
                    .param(precio.getProductoId())
                    .param(precio.getValor())
                    .param(precio.getFechaInicio())
                    .param(precio.getFechaFin())
                    .param(precio.getId())
                    .update();
            return precio;
        }
    }

    @Override
    public void eliminarPrecio(Precio precio) {
        jdbcClient.sql("DELETE FROM product_prices WHERE id = ? AND product_id = ?")
                .param(precio.getId())
                .param(precio.getProductoId())
                .update();
    }

    @Override
    public Optional<Precio> buscarPrecioPorIdYProductoId(Long id, Long productoId) {
        return jdbcClient.sql("SELECT id, product_id, value, init_date, end_date FROM product_prices WHERE id = ? AND product_id = ?")
                .param(id)
                .param(productoId)
                .query(this::mapearPrecio)
                .optional();
    }

    @Override
    public Optional<Precio> buscarPrecioVigenteEnFecha(Long productoId, LocalDate fecha) {
        return jdbcClient.sql("SELECT id, product_id, value, init_date, end_date FROM product_prices WHERE product_id = ? AND init_date <= ? AND (end_date IS NULL OR end_date > ?) ORDER BY init_date DESC LIMIT 1")
                .param(productoId)
                .param(fecha)
                .param(fecha)
                .query(this::mapearPrecio)
                .optional();
    }

    @Override
    public List<Precio> buscarPorProductoIdOrdenadoPorFechaInicioAsc(Long productoId) {
        return jdbcClient.sql("SELECT id, product_id, value, init_date, end_date FROM product_prices WHERE product_id = ? ORDER BY init_date ASC")
                .param(productoId)
                .query(this::mapearPrecio)
                .list();
    }

    @Override
    public boolean existeSolapamiento(Long productoId, LocalDate fechaInicio, LocalDate fechaFin) {
        String sql = (fechaFin == null)
                ? "SELECT COUNT(1) FROM product_prices WHERE product_id = ? AND (end_date IS NULL OR end_date > ?)"
                : "SELECT COUNT(1) FROM product_prices WHERE product_id = ? AND init_date < ? AND (end_date IS NULL OR end_date > ?)";

        var client = jdbcClient.sql(sql).param(productoId);
        if (fechaFin != null) {
            client.param(fechaFin);
        }
        client.param(fechaInicio);

        return client.query(Long.class).single() > 0;
    }

    @Override
    public boolean existeSolapamientoExcluyendo(Long productoId, LocalDate fechaInicio, LocalDate fechaFin, Long precioExcluidoId) {
        String sql = (fechaFin == null)
                ? "SELECT COUNT(1) FROM product_prices WHERE product_id = ? AND id != ? AND (end_date IS NULL OR end_date > ?)"
                : "SELECT COUNT(1) FROM product_prices WHERE product_id = ? AND id != ? AND init_date < ? AND (end_date IS NULL OR end_date > ?)";

        var client = jdbcClient.sql(sql)
                .param(productoId)
                .param(precioExcluidoId);
        if (fechaFin != null) {
            client.param(fechaFin);
        }
        client.param(fechaInicio);

        return client.query(Long.class).single() > 0;
    }

    private Precio mapearPrecio(ResultSet rs, int rowNum) throws SQLException {
        var sqlInitDate = rs.getDate("init_date");
        var sqlEndDate = rs.getDate("end_date");

        LocalDate fechaInicio = (sqlInitDate != null) ? sqlInitDate.toLocalDate() : null;
        LocalDate fechaFin = (sqlEndDate != null) ? sqlEndDate.toLocalDate() : null;

        return new Precio(
                rs.getLong("id"),
                rs.getLong("product_id"),
                rs.getBigDecimal("value"),
                fechaInicio,
                fechaFin
        );
    }
}