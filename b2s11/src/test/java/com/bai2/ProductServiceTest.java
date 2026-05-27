package com.bai2;

import com.bai2.entity.Product;
import com.bai2.repository.ProductRepository;
import com.bai2.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ProductServiceTest {

    private ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {

        productRepository =
                mock(ProductRepository.class);

        productService =
                new ProductService(productRepository);
    }

    // Happy Path - thêm tồn kho
    @Test
    void shouldAddStockSuccessfully() {

        Product product =
                new Product("P001", 10);

        when(productRepository.findById("P001"))
                .thenReturn(Optional.of(product));

        int result =
                productService.updateStock("P001", 5);

        assertThat(result).isEqualTo(15);

        verify(productRepository).save(product);
    }

    // Happy Path - trừ tồn kho
    @Test
    void shouldSubtractStockSuccessfully() {

        Product product =
                new Product("P001", 10);

        when(productRepository.findById("P001"))
                .thenReturn(Optional.of(product));

        int result =
                productService.updateStock("P001", -3);

        assertThat(result).isEqualTo(7);

        verify(productRepository).save(product);
    }

    // Unhappy Path - tồn kho âm
    @Test
    void shouldThrowExceptionWhenStockBecomesNegative() {

        Product product =
                new Product("P001", 5);

        when(productRepository.findById("P001"))
                .thenReturn(Optional.of(product));

        assertThatThrownBy(() ->
                productService.updateStock("P001", -10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(
                        "Số lượng tồn kho không được nhỏ hơn 0");

        verify(productRepository, never())
                .save(any());
    }

    // Unhappy Path - sản phẩm không tồn tại
    @Test
    void shouldThrowExceptionWhenProductNotFound() {

        when(productRepository.findById("P999"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                productService.updateStock("P999", 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(
                        "Không tìm thấy sản phẩm với ID: P999");

        verify(productRepository, never())
                .save(any());
    }

    // Kiểm tra save có được gọi
    @Test
    void shouldCallSaveAfterUpdatingStock() {

        Product product =
                new Product("P001", 20);

        when(productRepository.findById("P001"))
                .thenReturn(Optional.of(product));

        productService.updateStock("P001", 10);

        verify(productRepository, times(1))
                .save(product);
    }
}
