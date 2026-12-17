package com.maksio.cli;

import com.maksio.dto.CustomerDto;
import com.maksio.facade.ShopFacade;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class ShopCli {
    private static final int ORDER = 5;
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

    private Long chooseCustomer() {
        List<CustomerDto> customers = shopFacade.getAllCustomers();
        for (CustomerDto customer : customers) {
            System.out.println(customer.id() + ". " + customer.name());
        }
        return Long.valueOf(consoleReader.readIntRange("Who are you? ", 1, customers.size()));
    }

    public void run() {
        Long customerId = chooseCustomer();
        int option;
        do {
            printInfo();
            option = consoleReader.readIntRange("Choose option: ", EXIT, ORDER);
        } while (option != EXIT);
        System.out.println("Goodbye!");
    }

    private void printInfo() {
        System.out.println(MENU);
    }
}
