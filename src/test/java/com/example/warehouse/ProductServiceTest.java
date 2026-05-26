package com.example.warehouse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductService.ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private ProductService.Product product;

    @BeforeEach
    void setUp() {
        product = new ProductService.Product("P001", 10);
    }

    @Test
    @DisplayName("Thêm số lượng hợp lệ vào sản phẩm hiện có")
    void updateStock_AddValidQuantity_ShouldIncreaseStock() {

        when(productRepository.findById("P001")).thenReturn(Optional.of(product));

        int newStock = productService.updateStock("P001", 5);

        assertThat(newStock).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);

        verify(productRepository).save(product);
    }

    @Test
    @DisplayName("Trừ số lượng hợp lệ từ sản phẩm hiện có")
    void updateStock_SubtractValidQuantity_ShouldDecreaseStock() {

        when(productRepository.findById("P001")).thenReturn(Optional.of(product));

        int newStock = productService.updateStock("P001", -5);

        assertThat(newStock).isEqualTo(5);
        assertThat(product.getStockQuantity()).isEqualTo(5);

        verify(productRepository).save(product);
    }

    @Test
    @DisplayName("Cố gắng trừ số lượng lớn hơn tồn kho hiện có")
    void updateStock_SubtractMoreThanAvailable_ShouldThrowException() {

        when(productRepository.findById("P001")).thenReturn(Optional.of(product));

        assertThatThrownBy(() ->
                productService.updateStock("P001", -15))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("negative");

        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("Cập nhật tồn kho cho sản phẩm không tồn tại")
    void updateStock_ProductNotFound_ShouldThrowException() {

        when(productRepository.findById("P999")).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                productService.updateStock("P999", 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not found");

        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("Kiểm tra phương thức save được gọi sau khi cập nhật")
    void updateStock_ValidUpdate_ShouldCallSave() {

        when(productRepository.findById("P001")).thenReturn(Optional.of(product));

        productService.updateStock("P001", 20);

        verify(productRepository, times(1)).save(product);
    }
}