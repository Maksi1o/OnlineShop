package com.maksio.cli;

import com.maksio.dto.CustomerDto;
import com.maksio.facade.ShopFacade;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class ShopCli {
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
        System.out.println(customerId);
    }
}
