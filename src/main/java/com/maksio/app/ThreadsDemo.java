package com.maksio.app;

import com.maksio.domain.DiscountCode;
import com.maksio.domain.configuration.ProductConfiguration;
import com.maksio.dto.AddToCartRequest;
import com.maksio.dto.CustomerDto;
import com.maksio.dto.ProductDto;
import com.maksio.facade.ShopFacade;
import com.maksio.repository.CustomerRepository;
import com.maksio.repository.InMemoryCustomerRepository;

import java.util.List;

public class ThreadsDemo {
    private static final String CHARGER_NAME = "Charger";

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

    static Long buyCharger(ShopFacade shopFacade, Long customerId) {
        shopFacade.addToCart(customerId, new AddToCartRequest(findChargerId(shopFacade), ProductConfiguration.NONE, 1));
        return shopFacade.placeOrder(customerId, DiscountCode.NONE).id();
    }

    static Long findChargerId(ShopFacade shopFacade) {
        return shopFacade.getAllProducts().stream()
            .filter(product -> product.name().equals(CHARGER_NAME))
            .map(ProductDto::id)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("Charger not found."));
    }
}
