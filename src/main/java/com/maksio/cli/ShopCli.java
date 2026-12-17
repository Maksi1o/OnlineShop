package com.maksio.cli;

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
import com.maksio.exception.ShopException;
import com.maksio.facade.ShopFacade;
import lombok.RequiredArgsConstructor;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
public class ShopCli {
    private static final String RAM_OPTION = "RAM";
    private static final String CPU_OPTION = "CPU";
    private static final String COLOR_OPTION = "Color";
    private static final String BATTERY_OPTION = "Battery";
    private static final String ACCESSORY_OPTION = "Accessory";
    private static final int YES = 1;
    private static final int NO = 0;
    private static final int SHOW_PRODUCTS = 1;
    private static final int ADD_TO_CART = 2;
    private static final int SHOW_CART = 3;
    private static final int REMOVE_FROM_CART = 4;
    private static final int PLACE_ORDER = 5;
    private static final int EXIT = 0;
    private static final String MENU = """
        1. Show products
        2. Add to cart
        3. Show cart
        4. Remove from cart
        5. Place order
        0. Exit""";
    private final ShopFacade shopFacade;
    private final ConsoleReader consoleReader;

    public void run() {
        Long customerId = chooseCustomer();
        int option;
        do {
            printMenu();
            option = consoleReader.readIntRange("Choose option: ", EXIT, PLACE_ORDER);
            handleOption(option, customerId);
        } while (option != EXIT);
        System.out.println("Goodbye!");
    }

    private Long chooseCustomer() {
        List<CustomerDto> customers = shopFacade.getAllCustomers();
        for (CustomerDto customer : customers) {
            System.out.println(customer.id() + ". " + customer.name());
        }
        return Long.valueOf(consoleReader.readIntRange("Who are you? ", 1, customers.size()));
    }

    private void printMenu() {
        System.out.println(MENU);
    }

    private void handleOption(int option, Long customerId) {
        try {
            switch (option) {
                case SHOW_PRODUCTS -> showAllProducts();
                case ADD_TO_CART -> addToCart(customerId);
                case SHOW_CART -> showCart(customerId);
                case REMOVE_FROM_CART -> removeFromCart(customerId);
                case PLACE_ORDER -> placeOrder(customerId);
            }
        } catch (ShopException e) {
            System.out.println(e.getMessage());
        }
    }

    private void showAllProducts() {
        List<ProductDto> products = shopFacade.getAllProducts();
        for (ProductDto product : products) {
            System.out.println(product.id() + ". " + product.name() + ", price: "
                + product.price() + ", available: " + product.availableQuantity());
        }
    }

    private void showCart(Long customerId) {
        CartDto cart = shopFacade.getCart(customerId);
        int counter = 1;
        for (CartItemDto item : cart.items()) {
            System.out.println(counter + ". " + item.productName() + ", configuration: "
                + item.configuration().describe() + ", quantity: " + item.quantity() + ", price: " + item.unitPrice()
                + ", total price: " + item.totalPrice());
            counter++;
        }
        System.out.println("Total: " + cart.totalPrice());
    }

    private void removeFromCart(Long customerId) {
        showCart(customerId);
        int itemNumber = consoleReader.readInt("Choose a number: ");
        shopFacade.removeFromCart(customerId, itemNumber - 1);
        System.out.println("Item removed.");
    }

    private void addToCart(Long customerId) {
        showAllProducts();
        Long productId = Long.valueOf(consoleReader.readInt("Choose a number: "));
        ProductDto product = shopFacade.getProduct(productId);
        int quantity = consoleReader.readInt("Quantity: ");
        AddToCartRequest addToCartRequest = new AddToCartRequest(productId, chooseConfiguration(product), quantity);
        shopFacade.addToCart(customerId, addToCartRequest);
        System.out.println("Item added.");
    }

    private ProductConfiguration chooseConfiguration(ProductDto product) {
        return switch (product.type()) {
            case COMPUTER -> chooseComputerConfiguration(product);
            case SMARTPHONE -> chooseSmartphoneConfiguration(product);
            case ELECTRONICS -> ProductConfiguration.NONE;
        };
    }

    private ComputerConfiguration chooseComputerConfiguration(ProductDto product) {
        String ram = chooseOption(RAM_OPTION, product.allowedOptions().get(RAM_OPTION));
        String cpu = chooseOption(CPU_OPTION, product.allowedOptions().get(CPU_OPTION));
        return new ComputerConfiguration(Ram.valueOf(ram), Cpu.valueOf(cpu));
    }

    private SmartphoneConfiguration chooseSmartphoneConfiguration(ProductDto product) {
        String color = chooseOption(COLOR_OPTION, product.allowedOptions().get(COLOR_OPTION));
        String battery = chooseOption(BATTERY_OPTION, product.allowedOptions().get(BATTERY_OPTION));
        Set<Accessory> accessories = chooseAccessories(product.allowedOptions().get(ACCESSORY_OPTION));
        return new SmartphoneConfiguration(Color.valueOf(color), Battery.valueOf(battery), accessories);
    }

    private Set<Accessory> chooseAccessories(List<String> accessories) {
        Set<Accessory> accessorySet = new HashSet<>();
        for (String accessory : accessories) {
            int answer = consoleReader.readIntRange("Choose " + accessory + "? (1 = yes, 0 = no): ", NO, YES);
            if (answer == YES) {
                accessorySet.add(Accessory.valueOf(accessory));
            }
        }
        return accessorySet;
    }

    private String chooseOption(String optionName, List<String> options) {
        System.out.println(optionName + ": ");
        int counter = 1;
        for (String option : options) {
            System.out.println(counter + ". " + option);
            counter++;
        }
        return options.get(consoleReader.readIntRange("Choose a number: ", 1, options.size()) - 1);
    }

    private void placeOrder(Long customerId) {
        OrderDto order = shopFacade.placeOrder(customerId);
        Long id = order.id();
        System.out.println(shopFacade.processOrder(id));
    }
}

