package com.maksio.service.impl;

import com.maksio.domain.Customer;
import com.maksio.domain.DiscountCode;
import com.maksio.domain.Order;
import com.maksio.domain.OrderItem;
import com.maksio.domain.OrderStatus;
import com.maksio.domain.configuration.ComputerConfiguration;
import com.maksio.domain.configuration.ProductConfiguration;
import com.maksio.domain.option.Cpu;
import com.maksio.domain.option.Ram;
import com.maksio.exception.OrderNotFoundException;
import com.maksio.exception.OrderProcessingException;
import com.maksio.exception.ValidationException;
import com.maksio.repository.OrderRepository;
import com.maksio.service.OrderProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
class OrderProcessorImplTest {
    private static final Long UNKNOWN_ID = 99L;
    private static final Customer CUSTOMER = new Customer(1L, "Jaro", "jaro@shop.com");
    private static final OrderItem CHARGERS =
        new OrderItem(1L, "Charger", ProductConfiguration.NONE, new BigDecimal("100"), 2);
    private static final LocalDateTime NEW_YEARS_EVE_UTC = LocalDateTime.of(2026, 12, 31, 23, 30);

    @Mock
    private OrderRepository orderRepository;

    private OrderProcessor orderProcessor;

    @BeforeEach
    void setUp() {
        orderProcessor = new OrderProcessorImpl(orderRepository);
    }

    @Test
    void shouldBuildInvoiceWithWarsawTimeAndMarkOrderAsProcessed() {
        Order order = givenOrder(1L);

        String invoice = orderProcessor.processOrder(1L);

        assertThat(invoice).contains(
            "INVOICE FV/2027/1",
            "Date: 2027-01-01 00:30",
            "Customer: Jaro | jaro@shop.com",
            "1. Charger (none) x2 = 200.00",
            "TOTAL: 180.00");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PROCESSED);
    }

    @Test
    void shouldThrowWhenOrderIsAlreadyProcessed() {
        givenOrder(1L).markProcessed();

        assertThatThrownBy(() -> orderProcessor.processOrder(1L))
            .isInstanceOf(OrderProcessingException.class)
            .hasMessage("Order with id 1 is already processed.");
    }

    @Test
    void shouldReturnInvoicesInOrderOfGivenIds() {
        givenOrder(1L);
        givenOrder(2L);
        givenOrder(3L);

        List<String> invoices = orderProcessor.processOrders(List.of(3L, 1L, 2L));

        assertThat(invoices).hasSize(3);
        assertThat(invoices.get(0)).contains("FV/2027/3");
        assertThat(invoices.get(1)).contains("FV/2027/1");
        assertThat(invoices.get(2)).contains("FV/2027/2");
    }

    @Test
    void shouldListEveryItemAndZeroDiscountOnInvoice() {
        OrderItem computer = new OrderItem(
            2L, "Office PC", new ComputerConfiguration(Ram.GB_16, Cpu.I5), new BigDecimal("3000"), 1);
        givenOrder(7L, List.of(CHARGERS, computer), LocalDateTime.of(2026, 12, 28, 11, 5), DiscountCode.NONE);

        String invoice = orderProcessor.processOrder(7L);

        assertThat(invoice).isEqualTo("""
            INVOICE FV/2026/7
            Date: 2026-12-28 12:05
            Customer: Jaro | jaro@shop.com
            1. Charger (none) x2 = 200.00
            2. Office PC (GB_16 / I5) x1 = 3000.00
            Subtotal: 3200.00
            Discount: NONE (-0%)
            TOTAL: 3200.00""");
    }

    @Test
    void shouldShowSummerTimeWhenOrderIsPlacedInSummer() {
        givenOrder(1L, List.of(CHARGERS), LocalDateTime.of(2026, 7, 1, 10, 0), DiscountCode.NONE);

        String invoice = orderProcessor.processOrder(1L);

        assertThat(invoice).contains("Date: 2026-07-01 12:00");
    }

    @Test
    void shouldThrowOriginalExceptionAndKeepProcessedOrdersWhenOneOrderDoesNotExist() {
        Order order = givenOrder(1L);
        givenNoOrder();

        assertThatThrownBy(() -> orderProcessor.processOrders(List.of(1L, UNKNOWN_ID)))
            .isInstanceOf(OrderNotFoundException.class)
            .hasMessage("Order with id 99 not found.");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PROCESSED);
    }

    @Test
    void shouldNotIssueTwoInvoicesWhenOrderIdIsRepeated() {
        givenOrder(1L);

        assertThatThrownBy(() -> orderProcessor.processOrders(List.of(1L, 1L)))
            .isInstanceOf(OrderProcessingException.class)
            .hasMessage("Order with id 1 is already processed.");
    }

    @Test
    void shouldThrowWhenOneOfOrderIdsIsNull() {
        List<Long> orderIds = Collections.singletonList(null);

        assertThatThrownBy(() -> orderProcessor.processOrders(orderIds))
            .isInstanceOf(ValidationException.class)
            .hasMessage("Order id cannot be null.");
    }

    @Test
    void shouldThrowWhenListOfOrderIdsIsNull() {
        assertThatThrownBy(() -> orderProcessor.processOrders(null))
            .isInstanceOf(ValidationException.class)
            .hasMessage("Order ids cannot be null.");
    }

    @Test
    void shouldDeliverInvoiceInFuture() {
        Order order = givenOrder(1L);

        String invoice = orderProcessor.processOrderAsync(1L).join();

        assertThat(invoice).startsWith("INVOICE FV/2027/1");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PROCESSED);
    }

    @Test
    void shouldCompleteFutureWithOriginalExceptionWhenOrderDoesNotExist() {
        givenNoOrder();

        CompletableFuture<String> invoice = orderProcessor.processOrderAsync(UNKNOWN_ID);

        assertThatThrownBy(invoice::join)
            .isInstanceOf(CompletionException.class)
            .hasCauseInstanceOf(OrderNotFoundException.class)
            .hasMessageContaining("Order with id 99 not found.");
    }

    private void givenNoOrder() {
        doReturn(Optional.empty()).when(orderRepository).findById(UNKNOWN_ID);
    }

    private Order givenOrder(Long orderId) {
        return givenOrder(orderId, List.of(CHARGERS), NEW_YEARS_EVE_UTC, DiscountCode.XMAS10);
    }

    private Order givenOrder(Long orderId, List<OrderItem> items, LocalDateTime createdAt, DiscountCode code) {
        Order order = new Order(CUSTOMER, items, createdAt, code);
        order.assignId(orderId);
        doReturn(Optional.of(order)).when(orderRepository).findById(orderId);
        return order;
    }
}
