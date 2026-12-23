package com.maksio.service.impl;

import com.maksio.domain.Electronics;
import com.maksio.domain.Product;
import com.maksio.domain.ProductType;
import com.maksio.domain.option.Accessory;
import com.maksio.domain.option.Battery;
import com.maksio.domain.option.Color;
import com.maksio.domain.option.Cpu;
import com.maksio.domain.option.Ram;
import com.maksio.dto.CreateComputerRequest;
import com.maksio.dto.CreateElectronicsRequest;
import com.maksio.dto.CreateProductRequest;
import com.maksio.dto.CreateSmartphoneRequest;
import com.maksio.dto.ProductDto;
import com.maksio.dto.UpdateProductRequest;
import com.maksio.exception.ProductNotFoundException;
import com.maksio.exception.ValidationException;
import com.maksio.repository.ProductRepository;
import com.maksio.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {
    private static final Long PRODUCT_ID = 1L;
    private static final Long UNKNOWN_ID = 99L;
    private static final BigDecimal PRICE = new BigDecimal("100.00");
    private static final UpdateProductRequest UPDATE = new UpdateProductRequest(new BigDecimal("79.99"), 8);

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;
    private Product charger;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(productRepository);
        charger = new Electronics("Charger", PRICE, 3);
        charger.assignId(PRODUCT_ID);
    }

    @ParameterizedTest
    @MethodSource("requestsOfEachProductType")
    void shouldAddProductOfRequestedType(CreateProductRequest request, ProductDto expectedProduct) {
        when(productRepository.save(any())).thenAnswer(invocation -> {
            Product product = invocation.getArgument(0);
            product.assignId(PRODUCT_ID);
            return product;
        });

        ProductDto product = productService.addProduct(request);

        assertThat(product).isEqualTo(expectedProduct);
    }

    @Test
    void shouldThrowWhenRequestedProductDoesNotExist() {
        assertThatThrownBy(() -> productService.getProductById(UNKNOWN_ID))
            .isInstanceOf(ProductNotFoundException.class)
            .hasMessage("Product with id 99 not found.");
    }

    @Test
    void shouldThrowWhenProductIdIsNull() {
        assertThatThrownBy(() -> productService.getProductById(null))
            .isInstanceOf(ValidationException.class)
            .hasMessage("Product id cannot be null.");
    }

    @Test
    void shouldUpdateStoredProduct() {
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(charger));

        ProductDto product = productService.updateProduct(PRODUCT_ID, UPDATE);

        assertThat(product.price()).isEqualByComparingTo("79.99");
        assertThat(product.availableQuantity()).isEqualTo(8);
        assertThat(charger.getPrice()).isEqualByComparingTo("79.99");
        assertThat(charger.getAvailableQuantity()).isEqualTo(8);
    }

    @Test
    void shouldRemoveExistingProduct() {
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(charger));

        productService.removeProduct(PRODUCT_ID);

        verify(productRepository).deleteById(PRODUCT_ID);
    }

    @Test
    void shouldThrowWhenRemovedProductDoesNotExist() {
        assertThatThrownBy(() -> productService.removeProduct(UNKNOWN_ID))
            .isInstanceOf(ProductNotFoundException.class)
            .hasMessage("Product with id 99 not found.");
        verify(productRepository, never()).deleteById(any());
    }

    private static Stream<Arguments> requestsOfEachProductType() {
        return Stream.of(
            arguments(
                new CreateComputerRequest("Office PC", PRICE, 5, Set.of(Ram.GB_8), Set.of(Cpu.I3)),
                new ProductDto(PRODUCT_ID, ProductType.COMPUTER, "Office PC", PRICE, 5,
                    Map.of("RAM", List.of("GB_8"), "CPU", List.of("I3")))),
            arguments(
                new CreateSmartphoneRequest("Iphone 14", PRICE, 5,
                    Set.of(Color.BLUE), Set.of(Battery.MAH_3000), Set.of(Accessory.CASE)),
                new ProductDto(PRODUCT_ID, ProductType.SMARTPHONE, "Iphone 14", PRICE, 5,
                    Map.of("Color", List.of("BLUE"), "Battery", List.of("MAH_3000"),
                        "Accessory", List.of("CASE")))),
            arguments(
                new CreateElectronicsRequest("Charger", PRICE, 5),
                new ProductDto(PRODUCT_ID, ProductType.ELECTRONICS, "Charger", PRICE, 5, Map.of())));
    }
}
