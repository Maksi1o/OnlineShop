package com.maksio.app;

import com.maksio.cli.ConsoleReader;
import com.maksio.cli.ShopCli;
import com.maksio.domain.Customer;
import com.maksio.domain.option.Accessory;
import com.maksio.domain.option.Battery;
import com.maksio.domain.option.Color;
import com.maksio.domain.option.Cpu;
import com.maksio.domain.option.Ram;
import com.maksio.dto.CreateComputerRequest;
import com.maksio.dto.CreateElectronicsRequest;
import com.maksio.dto.CreateSmartphoneRequest;
import com.maksio.facade.ShopFacade;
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

import java.math.BigDecimal;
import java.time.Clock;
import java.util.Scanner;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        CustomerRepository customerRepository = new InMemoryCustomerRepository();
        ShopFacade shopFacade = createShopFacade(customerRepository);
        addCustomers(customerRepository);
        addProducts(shopFacade);
        new ShopCli(shopFacade, new ConsoleReader(new Scanner(System.in))).run();
    }

    private static ShopFacade createShopFacade(CustomerRepository customerRepository) {
        CartRepository cartRepository = new InMemoryCartRepository();
        OrderRepository orderRepository = new InMemoryOrderRepository();
        ProductRepository productRepository = new InMemoryProductRepository();
        return new ShopFacade(
            new ProductServiceImpl(productRepository),
            new CartServiceImpl(cartRepository, productRepository),
            new OrderServiceImpl(
                orderRepository,
                cartRepository,
                productRepository,
                customerRepository,
                Clock.systemDefaultZone()),
            new OrderProcessorImpl(orderRepository),
            new CustomerServiceImpl(customerRepository));
    }

    private static void addCustomers(CustomerRepository customerRepository) {
        customerRepository.save(new Customer(1L, "Jaro", "Jaro@gmail.com"));
        customerRepository.save(new Customer(2L, "Kazimierz", "Kazior@gmail.com"));
        customerRepository.save(new Customer(3L, "Waldemar", "Waldo@gmail.com"));
    }

    private static void addProducts(ShopFacade shopFacade) {
        shopFacade.addProduct(new CreateComputerRequest(
            "Gaming PC",
            new BigDecimal("3000"),
            5,
            Set.of(Ram.GB_8, Ram.GB_16, Ram.GB_32),
            Set.of(Cpu.I3, Cpu.I5, Cpu.I7)));
        shopFacade.addProduct(new CreateSmartphoneRequest(
            "Iphone 14",
            new BigDecimal("4000"),
            10,
            Set.of(Color.BLUE, Color.BLACK, Color.WHITE),
            Set.of(Battery.MAH_3000),
            Set.of(Accessory.CASE, Accessory.CHARGER, Accessory.CAR_HOLDER, Accessory.SCREEN_PROTECTOR)));
        shopFacade.addProduct(new CreateElectronicsRequest(
            "Charger",
            new BigDecimal("100"),
            3));
    }
}