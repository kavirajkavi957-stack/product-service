package com.example.product_service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductController controller;

    private final Product laptop =
            new Product(1L, "Laptop", new BigDecimal("55000.00"), 10);

    @Test
    void getAllReturnsProductsFromRepository() {
        when(repository.findAll()).thenReturn(List.of(laptop));

        List<Product> result = controller.getAll();

        assertEquals(1, result.size());
        assertEquals("Laptop", result.get(0).name());
    }

    @Test
    void getByIdReturns200WhenFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(laptop));

        ResponseEntity<Product> response = controller.getById(1L);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(laptop, response.getBody());
    }

    @Test
    void getByIdReturns404WhenMissing() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        ResponseEntity<Product> response = controller.getById(999L);

        assertEquals(404, response.getStatusCode().value());
        assertNull(response.getBody());
    }

    @Test
    void createReturns201WithLocationHeader() {
        when(repository.save(any(Product.class))).thenReturn(laptop);

        ResponseEntity<Product> response = controller.create(
                new Product(null, "Laptop", new BigDecimal("55000.00"), 10));

        assertEquals(201, response.getStatusCode().value());
        assertEquals("/api/v1/products/1",
                response.getHeaders().getLocation().toString());
        assertEquals(laptop, response.getBody());
    }

    @Test
    void updateReturns200WhenProductExists() {
        Product changes = new Product(null, "Laptop Pro", new BigDecimal("70000.00"), 5);
        when(repository.update(1L, changes)).thenReturn(1);

        ResponseEntity<Product> response = controller.update(1L, changes);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Laptop Pro", response.getBody().name());
        assertEquals(1L, response.getBody().id());
    }

    @Test
    void updateReturns404WhenProductMissing() {
        Product changes = new Product(null, "X", new BigDecimal("1.00"), 1);
        when(repository.update(999L, changes)).thenReturn(0);

        ResponseEntity<Product> response = controller.update(999L, changes);

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void deleteReturns204WhenProductExists() {
        when(repository.deleteById(1L)).thenReturn(1);

        ResponseEntity<Void> response = controller.delete(1L);

        assertEquals(204, response.getStatusCode().value());
        verify(repository).deleteById(1L);
    }

    @Test
    void deleteReturns404WhenProductMissing() {
        when(repository.deleteById(999L)).thenReturn(0);

        ResponseEntity<Void> response = controller.delete(999L);

        assertEquals(404, response.getStatusCode().value());
    }
}