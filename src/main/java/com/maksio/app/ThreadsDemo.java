package com.maksio.app;

import com.maksio.domain.DiscountCode;
import com.maksio.domain.configuration.NoConfiguration;
import com.maksio.dto.AddToCartRequest;
import com.maksio.dto.CustomerDto;
import com.maksio.facade.ShopFacade;
import com.maksio.repository.CustomerRepository;
import com.maksio.repository.InMemoryCustomerRepository;

import java.util.List;

public class ThreadsDemo {
    private static final Long CHARGER_ID = 3L;

    public static void main(String[] args) {
        CustomerRepository customerRepository = new InMemoryCustomerRepository();
        ShopFacade shopFacade = Main.createShopFacade(customerRepository);
        Main.addCustomers(customerRepository);
        Main.addProducts(shopFacade);
        List<Long> orderIds = shopFacade.getAllCustomers().stream()
            .map(CustomerDto::id)
            .map(customerId -> buyCharger(shopFacade, customerId))
            .toList();
        shopFacade.processOrders(orderIds)
            .forEach(System.out::println);
    }

    private static Long buyCharger(ShopFacade shopFacade, Long customerId) {
        shopFacade.addToCart(customerId, new AddToCartRequest(CHARGER_ID, NoConfiguration.NONE, 1));
        return shopFacade.placeOrder(customerId, DiscountCode.NONE).id();
    }
}
