package com.maksio.cli;

import com.maksio.domain.DiscountCode;
import com.maksio.domain.OrderStatus;
import com.maksio.domain.ProductType;
import com.maksio.domain.configuration.ComputerConfiguration;
import com.maksio.domain.configuration.ProductConfiguration;
import com.maksio.domain.configuration.SmartphoneConfiguration;
import com.maksio.domain.option.Accessory;
import com.maksio.domain.option.Battery;
import com.maksio.domain.option.Color;
import com.maksio.domain.option.Cpu;
import com.maksio.domain.option.Ram;
import com.maksio.dto.AddToCartRequest;
import com.maksio.dto.CartDto;
import com.maksio.dto.CartItemDto;
import com.maksio.dto.CustomerDto;
import com.maksio.dto.OrderDto;
import com.maksio.dto.ProductDto;
import com.maksio.exception.ProductNotFoundException;
import com.maksio.facade.ShopFacade;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShopCliTest {
    private static final Long CUSTOMER_ID = 20L;
    private static final String SECOND_CUSTOMER = "2";
    private static final String SHOW_PRODUCTS = "1";
    private static final String ADD_TO_CART = "2";
    private static final String SHOW_CART = "3";
    private static final String REMOVE_FROM_CART = "4";
    private static final String PLACE_ORDER = "5";
    private static final String EXIT = "0";
    private static final String PRODUCT_NUMBER = "1";
    private static final String UNKNOWN_PRODUCT_NUMBER = "99";
    private static final String ONE_PIECE = "1";
    private static final String FOUR_PIECES = "4";
    private static final String OPTION_ZERO = "0";
    private static final String FIRST_OPTION = "1";
    private static final String SECOND_OPTION = "2";
    private static final String THIRD_OPTION = "3";
    private static final String SECOND_ITEM = "2";
    private static final String YES = "1";
    private static final String NO = "0";
    private static final BigDecimal PRICE = new BigDecimal("100.00");

    private final PrintStream originalOut = System.out;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    @Mock
    private ShopFacade shopFacade;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(output));
        when(shopFacade.getAllCustomers())
            .thenReturn(List.of(new CustomerDto(10L, "Jaro"), new CustomerDto(CUSTOMER_ID, "Waldemar")));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    @Test
    void shouldShowProductsWithPriceAndStock() {
        when(shopFacade.getAllProducts()).thenReturn(List.of(
            new ProductDto(3L, ProductType.ELECTRONICS, "Charger", PRICE, 5, Map.of())));

        runShop(SHOW_PRODUCTS, EXIT);

        assertThat(output.toString()).contains("3. Charger, price: 100.00, available: 5");
    }

    @Test
    void shouldShowCartOfChosenCustomer() {
        when(shopFacade.getCart(CUSTOMER_ID)).thenReturn(createCartWithTwoItems());

        runShop(SHOW_CART, EXIT);

        assertThat(output.toString()).containsSubsequence(
            "1. Jaro",
            "2. Waldemar",
            "1. Charger, configuration: none, quantity: 2, price: 100.00, total price: 200.00",
            "2. Cable, configuration: none, quantity: 1, price: 100.00, total price: 100.00",
            "Total: 300.00",
            "Goodbye!");
    }

    @Test
    void shouldAddComputerWithOptionsChosenByNumber() {
        givenProduct(ProductType.COMPUTER,
            Map.of("RAM", List.of("GB_8", "GB_16"), "CPU", List.of("I3", "I5", "I7")));

        runShop(ADD_TO_CART, PRODUCT_NUMBER, FOUR_PIECES, SECOND_OPTION, THIRD_OPTION, EXIT);

        verify(shopFacade).addToCart(
            CUSTOMER_ID, new AddToCartRequest(1L, new ComputerConfiguration(Ram.GB_16, Cpu.I7), 4));
        assertThat(output.toString()).contains("Item added.");
    }

    @Test
    void shouldAskAgainWhenOptionNumberIsZero() {
        givenProduct(ProductType.COMPUTER, Map.of("RAM", List.of("GB_8", "GB_16"), "CPU", List.of("I3", "I5")));

        runShop(ADD_TO_CART, PRODUCT_NUMBER, ONE_PIECE, OPTION_ZERO, FIRST_OPTION, FIRST_OPTION, EXIT);

        assertThat(output.toString()).containsSubsequence("RAM: ", "Number out of range.", "CPU: ");
        verify(shopFacade).addToCart(
            CUSTOMER_ID, new AddToCartRequest(1L, new ComputerConfiguration(Ram.GB_8, Cpu.I3), 1));
    }

    @Test
    void shouldAddSmartphoneOnlyWithConfirmedAccessories() {
        givenProduct(ProductType.SMARTPHONE, Map.of(
            "Color", List.of("BLACK", "WHITE"),
            "Battery", List.of("MAH_3000", "MAH_4000"),
            "Accessory", List.of("CHARGER", "CASE", "CAR_HOLDER")));

        runShop(ADD_TO_CART, PRODUCT_NUMBER, ONE_PIECE, SECOND_OPTION, FIRST_OPTION, YES, NO, YES, EXIT);

        verify(shopFacade).addToCart(CUSTOMER_ID, new AddToCartRequest(1L, new SmartphoneConfiguration(
            Color.WHITE, Battery.MAH_3000, Set.of(Accessory.CHARGER, Accessory.CAR_HOLDER)), 1));
    }

    @Test
    void shouldRemoveItemWithNumberShownOnScreen() {
        when(shopFacade.getCart(CUSTOMER_ID)).thenReturn(createCartWithTwoItems());

        runShop(REMOVE_FROM_CART, SECOND_ITEM, EXIT);

        verify(shopFacade).removeFromCart(CUSTOMER_ID, 1);
        assertThat(output.toString()).contains("Item removed.");
    }

    @Test
    void shouldReturnToMenuWhenShopReportsError() {
        when(shopFacade.getProduct(99L)).thenThrow(new ProductNotFoundException(99L));

        runShop(ADD_TO_CART, UNKNOWN_PRODUCT_NUMBER, EXIT);

        assertThat(output.toString())
            .containsSubsequence("Product with id 99 not found.", "1. Show products", "Goodbye!")
            .doesNotContain("Item added.");
    }

    @Test
    void shouldPlaceOrderWithTypedDiscountCodeAndPrintInvoice() {
        when(shopFacade.placeOrder(CUSTOMER_ID, DiscountCode.XMAS10)).thenReturn(createOrder(7L));
        when(shopFacade.processOrder(7L)).thenReturn("INVOICE FV/2026/7");

        runShop(PLACE_ORDER, "xmas10", EXIT);

        assertThat(output.toString()).contains("INVOICE FV/2026/7");
    }

    @Test
    void shouldNotPlaceOrderWhenDiscountCodeIsUnknown() {
        runShop(PLACE_ORDER, "XMAS99", EXIT);

        assertThat(output.toString()).containsSubsequence("Discount code XMAS99 is invalid.", "Goodbye!");
        verify(shopFacade, never()).placeOrder(any(), any());
    }

    private void runShop(String... inputs) {
        String input = SECOND_CUSTOMER + "\n" + String.join("\n", inputs) + "\n";
        new ShopCli(shopFacade, new ConsoleReader(new Scanner(input))).run();
    }

    private void givenProduct(ProductType type, Map<String, List<String>> options) {
        when(shopFacade.getProduct(1L)).thenReturn(new ProductDto(1L, type, "Product", PRICE, 5, options));
    }

    private static CartDto createCartWithTwoItems() {
        return new CartDto(CUSTOMER_ID, List.of(
            new CartItemDto(1L, "Charger", ProductConfiguration.NONE, 2, PRICE, new BigDecimal("200.00")),
            new CartItemDto(2L, "Cable", ProductConfiguration.NONE, 1, PRICE, PRICE)), new BigDecimal("300.00"));
    }

    private static OrderDto createOrder(Long orderId) {
        return new OrderDto(orderId, CUSTOMER_ID, "Waldemar", "waldo@shop.com", List.of(), PRICE,
            DiscountCode.XMAS10, new BigDecimal("90.00"), LocalDateTime.of(2026, 12, 22, 11, 0), OrderStatus.NEW);
    }
}
