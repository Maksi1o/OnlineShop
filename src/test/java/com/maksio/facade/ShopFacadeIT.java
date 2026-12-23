package com.maksio.facade;

import com.maksio.cli.ConsoleReader;
import com.maksio.cli.ShopCli;
import com.maksio.domain.Cart;
import com.maksio.domain.Computer;
import com.maksio.domain.Customer;
import com.maksio.domain.DiscountCode;
import com.maksio.domain.Electronics;
import com.maksio.domain.OrderStatus;
import com.maksio.domain.Product;
import com.maksio.domain.configuration.ComputerConfiguration;
import com.maksio.domain.configuration.ProductConfiguration;
import com.maksio.domain.option.Cpu;
import com.maksio.domain.option.Ram;
import com.maksio.dto.AddToCartRequest;
import com.maksio.dto.OrderDto;
import com.maksio.dto.OrderItemDto;
import com.maksio.dto.ProductDto;
import com.maksio.dto.UpdateProductRequest;
import com.maksio.exception.InsufficientStockException;
import com.maksio.repository.CartRepository;
import com.maksio.repository.CustomerRepository;
import com.maksio.repository.InMemoryCartRepository;
import com.maksio.repository.InMemoryCustomerRepository;
import com.maksio.repository.InMemoryOrderRepository;
import com.maksio.repository.InMemoryProductRepository;
import com.maksio.repository.OrderRepository;
import com.maksio.repository.ProductRepository;
import com.maksio.service.impl.CartServiceImpl;
import com.maksio.service.impl.CustomerServiceImpl;
import com.maksio.service.impl.OrderProcessorImpl;
import com.maksio.service.impl.OrderServiceImpl;
import com.maksio.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShopFacadeIT {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-22T11:00:00Z"), ZoneOffset.UTC);

    private final CustomerRepository customerRepository = new InMemoryCustomerRepository();
    private final ProductRepository productRepository = new InMemoryProductRepository();
    private final CartRepository cartRepository = new InMemoryCartRepository();
    private final OrderRepository orderRepository = new InMemoryOrderRepository();

    private final PrintStream originalOut = System.out;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    private ShopFacade shopFacade;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(output));
        shopFacade = new ShopFacade(
            new ProductServiceImpl(productRepository),
            new CartServiceImpl(cartRepository, productRepository),
            new OrderServiceImpl(orderRepository, cartRepository, productRepository, customerRepository, CLOCK),
            new OrderProcessorImpl(orderRepository),
            new CustomerServiceImpl(customerRepository));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    @Test
    void shouldTurnCartIntoInvoice() {
        Long customerId = customerRepository.save(new Customer(null, "Jaro", "jaro@shop.com")).id();
        Product computer = productRepository.save(new Computer(
            "Gaming PC", new BigDecimal("3000"), 5, Set.of(Ram.GB_8, Ram.GB_32), Set.of(Cpu.I3, Cpu.I7)));
        Cart cart = new Cart(customerId);
        cart.addItem(computer, new ComputerConfiguration(Ram.GB_32, Cpu.I7), 1);
        cartRepository.save(cart);

        String invoice = shopFacade.processOrder(shopFacade.placeOrder(customerId, DiscountCode.XMAS10).id());

        assertThat(invoice).isEqualTo("""
            INVOICE FV/2026/1
            Date: 2026-12-22 12:00
            Customer: Jaro | jaro@shop.com
            1. Gaming PC (GB_32 / I7) x1 = 4300.00
            Subtotal: 4300.00
            Discount: XMAS10 (-10%)
            TOTAL: 3870.00""");
        assertThat(computer.getAvailableQuantity()).isEqualTo(4);
        assertThat(shopFacade.getCart(customerId).items()).isEmpty();
    }

    @Test
    void shouldLetCustomerBuyProductThroughConsole() {
        givenCustomer("Jaro");
        givenCustomer("Waldemar");
        Long chargerId = givenCharger(3);
        String input = String.join("\n", "2", "2", chargerId.toString(), "2", "5", "xmas10", "0");
        ShopCli shopCli = new ShopCli(shopFacade, new ConsoleReader(new Scanner(input)));

        shopCli.run();

        assertThat(output.toString()).containsSubsequence(
            "1. Charger, price: 100.00, available: 3",
            "Item added.",
            "Customer: Waldemar",
            "1. Charger (none) x2 = 200.00",
            "TOTAL: 180.00",
            "Goodbye!");
        assertThat(shopFacade.getProduct(chargerId).availableQuantity()).isEqualTo(1);
    }

    @Test
    void shouldRejectOrderWhenAnotherCustomerBoughtLastItems() {
        Long jaroId = givenCustomer("Jaro");
        Long waldemarId = givenCustomer("Waldemar");
        Long chargerId = givenCharger(3);
        shopFacade.addToCart(jaroId, new AddToCartRequest(chargerId, ProductConfiguration.NONE, 2));
        shopFacade.addToCart(waldemarId, new AddToCartRequest(chargerId, ProductConfiguration.NONE, 2));
        shopFacade.placeOrder(jaroId, DiscountCode.NONE);

        assertThatThrownBy(() -> shopFacade.placeOrder(waldemarId, DiscountCode.NONE))
            .isInstanceOf(InsufficientStockException.class)
            .hasMessage("Not enough stock for product Charger: requested 2, available 1.");
        assertThat(shopFacade.getCart(waldemarId).items()).hasSize(1);
        assertThat(shopFacade.getProduct(chargerId).availableQuantity()).isEqualTo(1);
    }

    @Test
    void shouldOrderRemainingItemsAfterDiscontinuedProductIsTakenOutOfCart() {
        Long customerId = givenCustomer("Jaro");
        Long discontinuedId = givenCharger(3);
        Long chargerId = givenCharger(3);
        shopFacade.addToCart(customerId, new AddToCartRequest(discontinuedId, ProductConfiguration.NONE, 1));
        shopFacade.addToCart(customerId, new AddToCartRequest(chargerId, ProductConfiguration.NONE, 2));
        shopFacade.removeProduct(discontinuedId);
        shopFacade.removeFromCart(customerId, 0);

        OrderDto order = shopFacade.placeOrder(customerId, DiscountCode.NONE);

        assertThat(order.items()).extracting(OrderItemDto::productId).containsExactly(chargerId);
        assertThat(shopFacade.getAllProducts()).extracting(ProductDto::id).containsExactly(chargerId);
        assertThat(order.totalPrice()).isEqualByComparingTo("200.00");
    }

    @Test
    void shouldProcessOrdersWithPricesFromMomentOfOrdering() {
        Long customerId = givenCustomer("Jaro");
        Long chargerId = givenCharger(3);
        Long firstOrderId = givenOrder(customerId, chargerId);
        shopFacade.updateProduct(chargerId, new UpdateProductRequest(new BigDecimal("150"), 1));
        Long secondOrderId = givenOrder(customerId, chargerId);

        List<String> invoices = shopFacade.processOrders(List.of(secondOrderId, firstOrderId));

        assertThat(invoices).hasSize(2);
        assertThat(invoices.get(0)).contains("INVOICE FV/2026/2", "TOTAL: 150.00");
        assertThat(invoices.get(1)).contains("INVOICE FV/2026/1", "TOTAL: 100.00");
        assertThat(shopFacade.getOrder(firstOrderId).status()).isEqualTo(OrderStatus.PROCESSED);
    }

    private Long givenCustomer(String name) {
        return customerRepository.save(new Customer(null, name, "customer@shop.com")).id();
    }

    private Long givenCharger(int stock) {
        return productRepository.save(new Electronics("Charger", new BigDecimal("100"), stock)).getId();
    }

    private Long givenOrder(Long customerId, Long productId) {
        shopFacade.addToCart(customerId, new AddToCartRequest(productId, ProductConfiguration.NONE, 1));
        return shopFacade.placeOrder(customerId, DiscountCode.NONE).id();
    }
}
