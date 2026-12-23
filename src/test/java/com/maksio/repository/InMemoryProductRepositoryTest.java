package com.maksio.repository;

import com.maksio.domain.Computer;
import com.maksio.domain.Electronics;
import com.maksio.domain.Product;
import com.maksio.domain.Smartphone;
import com.maksio.domain.option.Battery;
import com.maksio.domain.option.Color;
import com.maksio.domain.option.Cpu;
import com.maksio.domain.option.Ram;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryProductRepositoryTest {
    private static final BigDecimal PRICE = new BigDecimal("100");

    private final ProductRepository productRepository = new InMemoryProductRepository();
    private final Product charger = new Electronics("Charger", PRICE, 3);
    private final Product phone = new Smartphone(
        "Iphone 14", PRICE, 3, Set.of(Color.BLACK), Set.of(Battery.MAH_3000), Set.of());
    private final Product computer = new Computer("Office PC", PRICE, 3, Set.of(Ram.GB_8), Set.of(Cpu.I3));

    @BeforeEach
    void setUp() {
        productRepository.save(charger);
        productRepository.save(phone);
        productRepository.save(computer);
    }

    @Test
    void shouldListAllProductTypesInOrderOfSharedIds() {
        List<Product> products = productRepository.findAll();

        assertThat(products).containsExactly(charger, phone, computer);
        assertThat(products).extracting(Product::getId).containsExactly(1L, 2L, 3L);
    }

    @Test
    void shouldDeleteOnlyProductWithGivenId() {
        productRepository.deleteById(2L);

        assertThat(productRepository.findAll()).containsExactly(charger, computer);
        assertThat(productRepository.findById(2L)).isEmpty();
    }

    @Test
    void shouldNotReuseIdOfDeletedProduct() {
        productRepository.deleteById(3L);

        Product cable = productRepository.save(new Electronics("Cable", PRICE, 3));

        assertThat(cable.getId()).isEqualTo(4L);
    }

    @Test
    void shouldNotStoreSameProductTwice() {
        assertThatThrownBy(() -> productRepository.save(charger))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Id already assigned.");
        assertThat(productRepository.findAll()).hasSize(3);
    }
}
