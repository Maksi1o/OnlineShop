package com.maksio.app;

import com.maksio.dto.CustomerDto;
import com.maksio.facade.ShopFacade;
import com.maksio.repository.CustomerRepository;
import com.maksio.repository.InMemoryCustomerRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AsyncDemo {
    private static final Long WRONG_ORDER_ID = 99L;

    public static void main(String[] args) {
        CustomerRepository customerRepository = new InMemoryCustomerRepository();
        ShopFacade shopFacade = Main.createShopFacade(customerRepository);
        Main.addCustomers(customerRepository);
        Main.addProducts(shopFacade);
        List<Long> orderIds = shopFacade.getAllCustomers().stream()
            .map(CustomerDto::id)
            .map(customerId -> ThreadsDemo.buyCharger(shopFacade, customerId))
            .toList();
        List<Long> orderIdsWithWrongOne = new ArrayList<>(orderIds);
        orderIdsWithWrongOne.add(WRONG_ORDER_ID);
        List<CompletableFuture<String>> invoiceFutures = orderIdsWithWrongOne.stream()
            .map(orderId -> shopFacade.processOrderAsync(orderId)
                .exceptionally(e -> "Order " + orderId + " failed: " + e.getCause().getMessage()))
            .toList();
        invoiceFutures.stream()
            .map(CompletableFuture::join)
            .forEach(System.out::println);
    }
}

