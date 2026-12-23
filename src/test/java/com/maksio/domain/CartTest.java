package com.maksio.domain;

import com.maksio.domain.configuration.ComputerConfiguration;
import com.maksio.domain.configuration.ProductConfiguration;
import com.maksio.domain.option.Cpu;
import com.maksio.domain.option.Ram;
import com.maksio.exception.InsufficientStockException;
import com.maksio.exception.InvalidConfigurationException;
import com.maksio.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CartTest {
    private static final int STOCK = 3;
    private static final ComputerConfiguration BASIC = new ComputerConfiguration(Ram.GB_8, Cpu.I3);
    private static final ComputerConfiguration UPGRADED = new ComputerConfiguration(Ram.GB_16, Cpu.I5);

    private Computer computer;
    private Cart cart;

    @BeforeEach
    void setUp() {
        computer = new Computer(
            "Office PC", new BigDecimal("2500"), STOCK, Set.of(Ram.GB_8, Ram.GB_16), Set.of(Cpu.I3, Cpu.I5));
        computer.assignId(1L);
        cart = new Cart(1L);
    }

    @Test
    void shouldIncreaseQuantityWhenProductAndConfigurationAreTheSame() {
        cart.addItem(computer, UPGRADED, 1);

        cart.addItem(computer, new ComputerConfiguration(Ram.GB_16, Cpu.I5), 2);

        assertThat(cart.getItems()).hasSize(1);
        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(3);
        assertThat(cart.getTotalPrice()).isEqualByComparingTo("9000.00");
    }

    @Test
    void shouldAddNewItemWhenConfigurationIsDifferent() {
        cart.addItem(computer, BASIC, 1);

        cart.addItem(computer, UPGRADED, 1);

        assertThat(cart.getItems())
            .extracting(CartItem::getConfiguration)
            .containsExactly(BASIC, UPGRADED);
        assertThat(cart.getTotalPrice()).isEqualByComparingTo("5500.00");
    }

    @Test
    void shouldThrowWhenAllConfigurationsTogetherExceedStock() {
        cart.addItem(computer, BASIC, 2);

        assertThatThrownBy(() -> cart.addItem(computer, UPGRADED, 2))
            .isInstanceOf(InsufficientStockException.class)
            .hasMessage("Not enough stock for product Office PC: requested 4, available 3.");
        assertThat(cart.getItems()).hasSize(1);
    }

    @Test
    void shouldAcceptWholeStockWithoutReservingIt() {
        cart.addItem(computer, BASIC, 2);

        cart.addItem(computer, UPGRADED, 1);

        assertThat(cart.getItems()).hasSize(2);
        assertThat(computer.getAvailableQuantity()).isEqualTo(STOCK);
    }

    @Test
    void shouldKeepDifferentProductsApart() {
        Product charger = createElectronics(2L, "Charger", 1);
        Product cable = createElectronics(3L, "Cable", 1);
        cart.addItem(charger, ProductConfiguration.NONE, 1);

        cart.addItem(cable, ProductConfiguration.NONE, 1);

        assertThat(cart.getItems())
            .extracting(CartItem::getProduct)
            .containsExactly(charger, cable);
    }

    @Test
    void shouldKeepQuantityWhenAddedQuantityIsNegative() {
        cart.addItem(computer, BASIC, 2);

        assertThatThrownBy(() -> cart.addItem(computer, BASIC, -1))
            .isInstanceOf(ValidationException.class)
            .hasMessage("Quantity must be positive.");
        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(2);
    }

    @Test
    void shouldThrowWhenProductIsNotSavedYet() {
        Product unsaved = new Electronics("Charger", new BigDecimal("100"), STOCK);

        assertThatThrownBy(() -> cart.addItem(unsaved, ProductConfiguration.NONE, 1))
            .isInstanceOf(ValidationException.class)
            .hasMessage("Product id cannot be null.");
    }

    @Test
    void shouldStayEmptyWhenConfigurationIsNotAllowed() {
        ComputerConfiguration configuration = new ComputerConfiguration(Ram.GB_32, Cpu.I3);

        assertThatThrownBy(() -> cart.addItem(computer, configuration, 1))
            .isInstanceOf(InvalidConfigurationException.class)
            .hasMessage("RAM GB_32 is not available for product Office PC.");
        assertThat(cart.isEmpty()).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
        "0, 2",
        "1, 1"
    })
    void shouldRemoveOnlyItemAtGivenIndex(int index, int remainingQuantity) {
        cart.addItem(computer, BASIC, 1);
        cart.addItem(computer, UPGRADED, 2);

        cart.removeItem(index);

        assertThat(cart.getItems())
            .extracting(CartItem::getQuantity)
            .containsExactly(remainingQuantity);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 1})
    void shouldKeepItemsWhenRemovedIndexIsOutOfRange(int index) {
        cart.addItem(computer, BASIC, 1);

        assertThatThrownBy(() -> cart.removeItem(index))
            .isInstanceOf(ValidationException.class)
            .hasMessage("Item index is out of range.");
        assertThat(cart.getItems()).hasSize(1);
    }

    @Test
    void shouldNotAllowChangingCartThroughReturnedItems() {
        cart.addItem(computer, BASIC, 1);
        List<CartItem> items = cart.getItems();

        assertThatThrownBy(items::clear).isInstanceOf(UnsupportedOperationException.class);
        assertThat(cart.getItems()).hasSize(1);
    }

    @Test
    void shouldHaveZeroTotalWithTwoDecimalPlacesWhenEmpty() {
        BigDecimal totalPrice = cart.getTotalPrice();

        assertThat(totalPrice).hasToString("0.00");
    }

    @Test
    void shouldUseCurrentProductPriceInTotal() {
        cart.addItem(computer, UPGRADED, 2);
        computer.update(new BigDecimal("2000"), STOCK);

        BigDecimal totalPrice = cart.getTotalPrice();

        assertThat(totalPrice).isEqualByComparingTo("5000.00");
    }

    private static Product createElectronics(Long id, String name, int stock) {
        Product product = new Electronics(name, new BigDecimal("100"), stock);
        product.assignId(id);
        return product;
    }
}
