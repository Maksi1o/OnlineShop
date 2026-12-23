package com.maksio.service.impl;

import com.maksio.domain.Cart;
import com.maksio.domain.Computer;
import com.maksio.domain.Customer;
import com.maksio.domain.DiscountCode;
import com.maksio.domain.Electronics;
import com.maksio.domain.Order;
import com.maksio.domain.OrderItem;
import com.maksio.domain.OrderStatus;
import com.maksio.domain.Product;
import com.maksio.domain.configuration.ComputerConfiguration;
import com.maksio.domain.configuration.ProductConfiguration;
import com.maksio.domain.option.Cpu;
import com.maksio.domain.option.Ram;
import com.maksio.dto.OrderDto;
import com.maksio.dto.OrderItemDto;
import com.maksio.exception.CustomerNotFoundException;
import com.maksio.exception.EmptyCartException;
import com.maksio.exception.InsufficientStockException;
import com.maksio.exception.OrderNotFoundException;
import com.maksio.exception.ProductNotFoundException;
import com.maksio.exception.ValidationException;
import com.maksio.repository.CartRepository;
import com.maksio.repository.CustomerRepository;
import com.maksio.repository.OrderRepository;
import com.maksio.repository.ProductRepository;
import com.maksio.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {
    private static final Long CUSTOMER_ID = 1L;
    private static final Long PRODUCT_ID = 1L;
    private static final Long UNKNOWN_ID = 99L;
    private static final Customer CUSTOMER = new Customer(CUSTOMER_ID, "Jaro", "jaro@shop.com");
    private static final BigDecimal PRICE = new BigDecimal("100");
    private static final Clock WARSAW_CLOCK =
        Clock.fixed(Instant.parse("2026-12-22T11:00:00Z"), ZoneId.of("Europe/Warsaw"));

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CartRepository cartRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private CustomerRepository customerRepository;

    private OrderService orderService;
    private Product charger;
    private Cart cart;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl(
            orderRepository, cartRepository, productRepository, customerRepository, WARSAW_CLOCK);
        charger = new Electronics("Charger", PRICE, 3);
        charger.assignId(PRODUCT_ID);
        cart = new Cart(CUSTOMER_ID);
    }

    @Test
    void shouldPlaceOrderAndDecreaseStockAndClearCart() {
        givenCustomerWithCart();
        Product computer = createComputer(3);
        cart.addItem(charger, ProductConfiguration.NONE, 2);
        cart.addItem(computer, new ComputerConfiguration(Ram.GB_8, Cpu.I3), 1);
        givenProductsInCatalog(charger, computer);
        when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        OrderDto order = orderService.placeOrder(CUSTOMER_ID, DiscountCode.XMAS10);

        assertThat(order.totalPrice()).isEqualByComparingTo("270.00");
        assertThat(order.createdAt()).isEqualTo(LocalDateTime.of(2026, 12, 22, 11, 0));
        assertThat(charger.getAvailableQuantity()).isEqualTo(1);
        assertThat(computer.getAvailableQuantity()).isEqualTo(2);
        assertThat(cart.isEmpty()).isTrue();
        verify(cartRepository).save(cart);
    }

    @Test
    void shouldChangeNothingWhenStockIsTooLow() {
        givenCustomerWithCart();
        cart.addItem(charger, ProductConfiguration.NONE, 2);
        charger.update(PRICE, 1);
        givenProductsInCatalog(charger);

        assertThatThrownBy(() -> orderService.placeOrder(CUSTOMER_ID, DiscountCode.NONE))
            .isInstanceOf(InsufficientStockException.class)
            .hasMessage("Not enough stock for product Charger: requested 2, available 1.");
        assertThat(charger.getAvailableQuantity()).isEqualTo(1);
        assertThat(cart.getItems()).hasSize(1);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenCartIsEmpty() {
        givenCustomerWithCart();

        assertThatThrownBy(() -> orderService.placeOrder(CUSTOMER_ID, DiscountCode.NONE))
            .isInstanceOf(EmptyCartException.class)
            .hasMessage("Cart is empty.");
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenCustomerHasNoCartYet() {
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(CUSTOMER));

        assertThatThrownBy(() -> orderService.placeOrder(CUSTOMER_ID, DiscountCode.NONE))
            .isInstanceOf(EmptyCartException.class)
            .hasMessage("Cart is empty.");
    }

    @Test
    void shouldThrowWhenCustomerDoesNotExist() {
        assertThatThrownBy(() -> orderService.placeOrder(UNKNOWN_ID, DiscountCode.NONE))
            .isInstanceOf(CustomerNotFoundException.class)
            .hasMessage("Customer with id 99 not found.");
    }

    @Test
    void shouldKeepCartWhenProductWasRemovedFromCatalog() {
        givenCustomerWithCart();
        cart.addItem(charger, ProductConfiguration.NONE, 2);

        assertThatThrownBy(() -> orderService.placeOrder(CUSTOMER_ID, DiscountCode.NONE))
            .isInstanceOf(ProductNotFoundException.class)
            .hasMessage("Product with id 1 not found.");
        assertThat(cart.getItems()).hasSize(1);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldChangeNothingWhenDiscountCodeIsNull() {
        givenCustomerWithCart();
        cart.addItem(charger, ProductConfiguration.NONE, 2);
        givenProductsInCatalog(charger);

        assertThatThrownBy(() -> orderService.placeOrder(CUSTOMER_ID, null))
            .isInstanceOf(ValidationException.class)
            .hasMessage("Discount code cannot be null.");
        assertThat(charger.getAvailableQuantity()).isEqualTo(3);
        assertThat(cart.getItems()).hasSize(1);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenConfigurationsTogetherExceedStock() {
        givenCustomerWithCart();
        Product computer = createComputer(3);
        cart.addItem(computer, new ComputerConfiguration(Ram.GB_8, Cpu.I3), 1);
        cart.addItem(computer, new ComputerConfiguration(Ram.GB_16, Cpu.I3), 2);
        computer.update(PRICE, 2);
        givenProductsInCatalog(computer);

        assertThatThrownBy(() -> orderService.placeOrder(CUSTOMER_ID, DiscountCode.NONE))
            .isInstanceOf(InsufficientStockException.class)
            .hasMessage("Not enough stock for product Office PC: requested 3, available 2.");
    }

    @Test
    void shouldKeepStockOfAllProductsWhenOneIsMissing() {
        givenCustomerWithCart();
        Product computer = createComputer(1);
        cart.addItem(charger, ProductConfiguration.NONE, 2);
        cart.addItem(computer, new ComputerConfiguration(Ram.GB_8, Cpu.I3), 1);
        computer.update(PRICE, 0);
        givenProductsInCatalog(charger, computer);

        assertThatThrownBy(() -> orderService.placeOrder(CUSTOMER_ID, DiscountCode.NONE))
            .isInstanceOf(InsufficientStockException.class)
            .hasMessage("Not enough stock for product Office PC: requested 1, available 0.");
        assertThat(charger.getAvailableQuantity()).isEqualTo(3);
    }

    @Test
    void shouldReturnAllDataOfPlacedOrder() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 22, 11, 0);
        OrderItem item = new OrderItem(PRODUCT_ID, "Charger", ProductConfiguration.NONE, PRICE, 2);
        Order order = new Order(CUSTOMER, List.of(item), createdAt, DiscountCode.XMAS10);
        order.assignId(7L);
        when(orderRepository.findById(7L)).thenReturn(Optional.of(order));

        OrderDto foundOrder = orderService.getOrderById(7L);

        assertThat(foundOrder).isEqualTo(new OrderDto(
            7L, CUSTOMER_ID, "Jaro", "jaro@shop.com",
            List.of(new OrderItemDto(PRODUCT_ID, "Charger", ProductConfiguration.NONE, 2,
                new BigDecimal("100.00"), new BigDecimal("200.00"))),
            new BigDecimal("200.00"), DiscountCode.XMAS10, new BigDecimal("180.00"), createdAt, OrderStatus.NEW));
    }

    @Test
    void shouldThrowWhenOrderDoesNotExist() {
        assertThatThrownBy(() -> orderService.getOrderById(UNKNOWN_ID))
            .isInstanceOf(OrderNotFoundException.class)
            .hasMessage("Order with id 99 not found.");
    }

    private void givenCustomerWithCart() {
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(CUSTOMER));
        when(cartRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.of(cart));
    }

    private void givenProductsInCatalog(Product... products) {
        Arrays.stream(products)
            .forEach(product -> doReturn(Optional.of(product)).when(productRepository).findById(product.getId()));
    }

    private static Product createComputer(int stock) {
        Product computer = new Computer("Office PC", PRICE, stock, Set.of(Ram.GB_8, Ram.GB_16), Set.of(Cpu.I3));
        computer.assignId(2L);
        return computer;
    }
}
