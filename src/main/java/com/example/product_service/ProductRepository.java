
package com.example.product_service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class ProductRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Product> rowMapper = (rs, rowNum) -> new Product(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getBigDecimal("price"),
            rs.getInt("stock"));

    public ProductRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Product> findAll() {
        return jdbcTemplate.query(
                "SELECT id, name, price, stock FROM product", rowMapper);
    }

    public Optional<Product> findById(long id) {
        return jdbcTemplate.query(
                        "SELECT id, name, price, stock FROM product WHERE id = ?",
                        rowMapper, id)
                .stream()
                .findFirst();
    }

    public Product save(Product product) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO product (name, price, stock) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, product.name());
            ps.setBigDecimal(2, product.price());
            ps.setInt(3, product.stock());
            return ps;
        }, keyHolder);
        long newId = keyHolder.getKey().longValue();
        return new Product(newId, product.name(), product.price(), product.stock());
    }

    public int update(long id, Product product) {
        return jdbcTemplate.update(
                "UPDATE product SET name = ?, price = ?, stock = ? WHERE id = ?",
                product.name(), product.price(), product.stock(), id);
    }

    public int deleteById(long id) {
        return jdbcTemplate.update("DELETE FROM product WHERE id = ?", id);
    }
}