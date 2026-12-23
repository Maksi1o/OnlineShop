package com.maksio.service.impl;

import com.maksio.domain.Cart;
import com.maksio.domain.CartItem;
import com.maksio.domain.Customer;
import com.maksio.domain.DiscountCode;
import com.maksio.domain.Order;
import com.maksio.domain.OrderItem;
import com.maksio.domain.Product;
import com.maksio.dto.OrderDto;
import com.maksio.exception.CustomerNotFoundException;
import com.maksio.exception.EmptyCartException;
import com.maksio.exception.OrderNotFoundException;
import com.maksio.exception.ProductNotFoundException;
import com.maksio.mapper.OrderMapper;
import com.maksio.repository.CartRepository;
import com.maksio.repository.CustomerRepository;
import com.maksio.repository.OrderRepository;
import com.maksio.repository.ProductRepository;
import com.maksio.service.OrderService;
import com.maksio.validator.Validation;
import lombok.RequiredArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final Clock clock;

    @Override
    public synchronized OrderDto placeOrder(Long customerId, DiscountCode discountCode) {
        Customer customer = requireCustomer(customerId);
        Cart cart = requireNotEmptyCart(customerId);
        Map<Product, Integer> quantitiesByProduct = countQuantitiesByProduct(cart);
        quantitiesByProduct.forEach(Product::requireInStock);
        List<OrderItem> orderItems = cart.getItems().stream()
            .map(OrderItem::from)
            .toList();
        Order order = orderRepository.save(new Order(customer, orderItems, LocalDateTime.now(
            clock.withZone(ZoneOffset.UTC)), discountCode));
        quantitiesByProduct.forEach(Product::decreaseStock);
        cart.clear();
        cartRepository.save(cart);
        return OrderMapper.toDto(order);
    }

    @Override
    public OrderDto getOrderById(Long orderId) {
        Validation.requireNonNullValue(orderId, "Order id");
        return orderRepository.findById(orderId)
            .map(OrderMapper::toDto)
            .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    private Customer requireCustomer(Long customerId) {
        Validation.requireNonNullValue(customerId, "Customer id");
        return customerRepository.findById(customerId)
            .orElseThrow(() -> new CustomerNotFoundException(customerId));
    }

    private Cart requireNotEmptyCart(Long customerId) {
        return cartRepository.findByCustomerId(customerId)
            .filter(cart -> !cart.isEmpty())
            .orElseThrow(EmptyCartException::new);
    }

    private Map<Product, Integer> countQuantitiesByProduct(Cart cart) {
        return cart.getItems().stream()
            .collect(Collectors.groupingBy(
                item -> requireProduct(item.getProduct().getId()),
                Collectors.summingInt(CartItem::getQuantity)));
    }

    private Product requireProduct(Long productId) {
        return productRepository.findById(productId)
            .orElseThrow(() -> new ProductNotFoundException(productId));
    }
}
