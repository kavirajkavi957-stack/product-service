package com.example.product_service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductRepositoryTest {

    private ProductRepository repository;

    @BeforeEach
    void setUp() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:testdb;MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

        jdbcTemplate.execute("DROP TABLE IF EXISTS product");
        jdbcTemplate.execute("""
                CREATE TABLE product (
                  id BIGINT AUTO_INCREMENT PRIMARY KEY,
                  name VARCHAR(100) NOT NULL,
                  price DECIMAL(10,2) NOT NULL,
                  stock INT NOT NULL
                )""");

        repository = new ProductRepository(jdbcTemplate);
    }

    private Product saveLaptop() {
        return repository.save(
                new Product(null, "Laptop", new BigDecimal("55000.00"), 10));
    }

    @Test
    void saveAssignsGeneratedId() {
        Product saved = saveLaptop();

        assertNotNull(saved.id());
        assertEquals("Laptop", saved.name());
    }

    @Test
    void findByIdReturnsSavedProduct() {
        Product saved = saveLaptop();

        Optional<Product> found = repository.findById(saved.id());

        assertTrue(found.isPresent());
        assertEquals("Laptop", found.get().name());
        assertEquals(10, found.get().stock());
    }

    @Test
    void findByIdReturnsEmptyWhenMissing() {
        assertTrue(repository.findById(999L).isEmpty());
    }

    @Test
    void findAllReturnsAllProducts() {
        saveLaptop();
        repository.save(new Product(null, "Mouse", new BigDecimal("599.00"), 50));

        List<Product> all = repository.findAll();

        assertEquals(2, all.size());
    }

    @Test
    void updateChangesTheRow() {
        Product saved = saveLaptop();

        int rows = repository.update(saved.id(),
                new Product(null, "Laptop Pro", new BigDecimal("70000.00"), 5));

        assertEquals(1, rows);
        assertEquals("Laptop Pro", repository.findById(saved.id()).get().name());
    }

    @Test
    void updateReturnsZeroWhenMissing() {
        int rows = repository.update(999L,
                new Product(null, "X", new BigDecimal("1.00"), 1));

        assertEquals(0, rows);
    }

    @Test
    void deleteRemovesTheRow() {
        Product saved = saveLaptop();

        assertEquals(1, repository.deleteById(saved.id()));
        assertTrue(repository.findById(saved.id()).isEmpty());
    }

    @Test
    void deleteReturnsZeroWhenMissing() {
        assertEquals(0, repository.deleteById(999L));
    }
}