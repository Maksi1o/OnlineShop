package com.maksio.domain;

import com.maksio.domain.configuration.ProductConfiguration;
import com.maksio.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {
    private static final Customer CUSTOMER = new Customer(1L, "Jaro", "jaro@shop.com");
    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 22, 11, 0);

    @ParameterizedTest
    @CsvSource({
        "0.04, 0.04",
        "0.05, 0.04"
    })
    void shouldApplyDiscountRoundedToTwoDecimalPlaces(BigDecimal price, BigDecimal expectedTotal) {
        List<OrderItem> items = List.of(createSticker(price));

        Order order = createOrder(items, DiscountCode.XMAS10);

        assertThat(order.getSubtotalPrice()).isEqualByComparingTo(price);
        assertThat(order.getTotalPrice()).isEqualByComparingTo(expectedTotal);
    }

    @Test
    void shouldRoundDiscountOnceWhenOrderHasManyItems() {
        List<OrderItem> items =
            List.of(createSticker(new BigDecimal("0.04")), createSticker(new BigDecimal("0.04")));

        Order order = createOrder(items, DiscountCode.XMAS10);

        assertThat(order.getSubtotalPrice()).isEqualByComparingTo("0.08");
        assertThat(order.getTotalPrice()).isEqualByComparingTo("0.07");
    }

    @Test
    void shouldThrowWhenOrderHasNoItems() {
        assertThatThrownBy(() -> createOrder(List.of(), DiscountCode.NONE))
            .isInstanceOf(ValidationException.class)
            .hasMessage("Order items cannot be empty.");
    }

    @Test
    void shouldKeepItemsWhenGivenListChangesLater() {
        OrderItem sticker = createSticker(new BigDecimal("5"));
        List<OrderItem> items = new ArrayList<>(List.of(sticker));
        Order order = createOrder(items, DiscountCode.NONE);

        items.clear();

        assertThat(order.getItems()).containsExactly(sticker);
    }

    @Test
    void shouldKeepFirstIdWhenIdIsAssignedAgain() {
        Order order = createOrder(List.of(createSticker(new BigDecimal("5"))), DiscountCode.NONE);
        order.assignId(1L);

        assertThatThrownBy(() -> order.assignId(2L))
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("Id already assigned.");
        assertThat(order.getId()).isEqualTo(1L);
    }

    private static OrderItem createSticker(BigDecimal price) {
        return new OrderItem(1L, "Sticker", ProductConfiguration.NONE, price, 1);
    }

    private static Order createOrder(List<OrderItem> items, DiscountCode discountCode) {
        return new Order(CUSTOMER, items, CREATED_AT, discountCode);
    }
}
