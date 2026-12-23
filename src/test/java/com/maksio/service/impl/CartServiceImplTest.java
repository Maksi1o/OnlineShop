package com.maksio.service.impl;

import com.maksio.domain.Cart;
import com.maksio.domain.Computer;
import com.maksio.domain.Product;
import com.maksio.domain.configuration.ComputerConfiguration;
import com.maksio.domain.option.Cpu;
import com.maksio.domain.option.Ram;
import com.maksio.dto.AddToCartRequest;
import com.maksio.dto.CartDto;
import com.maksio.dto.CartItemDto;
import com.maksio.exception.ProductNotFoundException;
import com.maksio.repository.CartRepository;
import com.maksio.repository.ProductRepository;
import com.maksio.service.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {
    private static final Long CUSTOMER_ID = 5L;
    private static final Long PRODUCT_ID = 1L;
    private static final ComputerConfiguration BASIC = new ComputerConfiguration(Ram.GB_8, Cpu.I3);
    private static final ComputerConfiguration UPGRADED = new ComputerConfiguration(Ram.GB_16, Cpu.I3);

    @Mock
    private CartRepository cartRepository;
    @Mock
    private ProductRepository productRepository;

    private CartService cartService;
    private Product computer;

    @BeforeEach
    void setUp() {
        cartService = new CartServiceImpl(cartRepository, productRepository);
        computer = new Computer(
            "Office PC", new BigDecimal("2500"), 3, Set.of(Ram.GB_8, Ram.GB_16), Set.of(Cpu.I3));
        computer.assignId(PRODUCT_ID);
    }

    @Test
    void shouldCreateCartWhenCustomerAddsFirstProduct() {
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(computer));
        when(cartRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        CartDto cart = cartService.addToCart(CUSTOMER_ID, new AddToCartRequest(PRODUCT_ID, UPGRADED, 2));

        assertThat(cart.customerId()).isEqualTo(CUSTOMER_ID);
        assertThat(cart.items()).containsExactly(new CartItemDto(
            PRODUCT_ID, "Office PC", UPGRADED, 2, new BigDecimal("2700.00"), new BigDecimal("5400.00")));
        assertThat(cart.totalPrice()).isEqualByComparingTo("5400.00");
    }

    @Test
    void shouldKeepOldItemsWhenProductIsAddedToExistingCart() {
        Cart cart = givenCartWithBasicComputer();
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(computer));
        when(cartRepository.save(cart)).thenReturn(cart);

        CartDto updatedCart = cartService.addToCart(CUSTOMER_ID, new AddToCartRequest(PRODUCT_ID, UPGRADED, 1));

        assertThat(updatedCart.items())
            .extracting(CartItemDto::configuration)
            .containsExactly(BASIC, UPGRADED);
    }

    @Test
    void shouldNotSaveCartWhenProductDoesNotExist() {
        AddToCartRequest request = new AddToCartRequest(99L, BASIC, 1);

        assertThatThrownBy(() -> cartService.addToCart(CUSTOMER_ID, request))
            .isInstanceOf(ProductNotFoundException.class)
            .hasMessage("Product with id 99 not found.");
        verify(cartRepository, never()).save(any());
    }

    @Test
    void shouldRemoveItemAndSaveCart() {
        Cart cart = givenCartWithBasicComputer();
        cart.addItem(computer, UPGRADED, 1);
        when(cartRepository.save(cart)).thenReturn(cart);

        CartDto updatedCart = cartService.removeFromCart(CUSTOMER_ID, 0);

        assertThat(updatedCart.items())
            .extracting(CartItemDto::configuration)
            .containsExactly(UPGRADED);
    }

    @Test
    void shouldShowEmptyCartWithoutSavingItWhenCustomerIsNew() {
        CartDto cart = cartService.getCart(CUSTOMER_ID);

        assertThat(cart.customerId()).isEqualTo(CUSTOMER_ID);
        assertThat(cart.items()).isEmpty();
        verify(cartRepository, never()).save(any());
    }

    private Cart givenCartWithBasicComputer() {
        Cart cart = new Cart(CUSTOMER_ID);
        cart.addItem(computer, BASIC, 1);
        when(cartRepository.findByCustomerId(CUSTOMER_ID)).thenReturn(Optional.of(cart));
        return cart;
    }
}
