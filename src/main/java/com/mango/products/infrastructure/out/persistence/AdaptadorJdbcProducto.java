package com.mango.products.infrastructure.out.persistence;

import com.mango.products.domain.model.Producto;
import com.mango.products.domain.port.out.PuertoRepositorioProducto;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public class AdaptadorJdbcProducto implements PuertoRepositorioProducto {

    private final JdbcClient jdbcClient;

    public AdaptadorJdbcProducto(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public Producto guardarProducto(Producto producto) {
        if (producto.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcClient.sql("INSERT INTO products (name, description, created_at) VALUES (?, ?, NOW())")
                    .param(producto.getNombre())
                    .param(producto.getDescripcion())
                    .update(keyHolder, "id");
            Optional.ofNullable(keyHolder.getKey())
                    .map(Number::longValue)
                    .ifPresent(producto::setId);
        } else {
            jdbcClient.sql("UPDATE products SET name = ?, description = ? WHERE id = ?")
                    .param(producto.getNombre())
                    .param(producto.getDescripcion())
                    .param(producto.getId())
                    .update();
        }
        return buscarProductoPorId(producto.getId()).orElse(producto);
    }

    @Override
    public Optional<Producto> buscarProductoPorId(Long id) {
        return jdbcClient.sql("SELECT id, name, description, created_at FROM products WHERE id = ?")
                .param(id)
                .query(this::mapearProducto)
                .optional();
    }

    @Override
    public boolean existeProductoPorId(Long id) {
        Long count = jdbcClient.sql("SELECT COUNT(1) FROM products WHERE id = ?")
                .param(id)
                .query(Long.class)
                .single();
        return count > 0;
    }

    private Producto mapearProducto(ResultSet rs, int rowNum) throws SQLException {
        var timestamp = rs.getTimestamp("created_at");
        LocalDateTime fecha = (timestamp != null) ? timestamp.toLocalDateTime() : null;

        return new Producto(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("description"),
                fecha
        );
    }
}