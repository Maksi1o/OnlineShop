package com.maksio.facade;

import com.maksio.domain.DiscountCode;
import com.maksio.dto.AddToCartRequest;
import com.maksio.dto.CartDto;
import com.maksio.dto.CreateProductRequest;
import com.maksio.dto.CustomerDto;
import com.maksio.dto.OrderDto;
import com.maksio.dto.ProductDto;
import com.maksio.dto.UpdateProductRequest;
import com.maksio.service.CartService;
import com.maksio.service.CustomerService;
import com.maksio.service.OrderProcessor;
import com.maksio.service.OrderService;
import com.maksio.service.ProductService;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RequiredArgsConstructor
public class ShopFacade {
    private final ProductService productService;
    private final CartService cartService;
    private final OrderService orderService;
    private final OrderProcessor orderProcessor;
    private final CustomerService customerService;

    public ProductDto addProduct(CreateProductRequest request) {
        return productService.addProduct(request);
    }

    public ProductDto getProduct(Long productId) {
        return productService.getProductById(productId);
    }

    public List<ProductDto> getAllProducts() {
        return productService.getAllProducts();
    }

    public ProductDto updateProduct(Long productId, UpdateProductRequest request) {
        return productService.updateProduct(productId, request);
    }

    public void removeProduct(Long productId) {
        productService.removeProduct(productId);
    }

    public CartDto addToCart(Long customerId, AddToCartRequest request) {
        return cartService.addToCart(customerId, request);
    }

    public CartDto removeFromCart(Long customerId, int itemIndex) {
        return cartService.removeFromCart(customerId, itemIndex);
    }

    public CartDto getCart(Long customerId) {
        return cartService.getCart(customerId);
    }

    public OrderDto placeOrder(Long customerId, DiscountCode discountCode) {
        return orderService.placeOrder(customerId, discountCode);
    }

    public OrderDto getOrder(Long orderId) {
        return orderService.getOrderById(orderId);
    }

    public String processOrder(Long orderId) {
        return orderProcessor.processOrder(orderId);
    }

    public List<String> processOrders(List<Long> orderIds) {
        return orderProcessor.processOrders(orderIds);
    }

    public CompletableFuture<String> processOrderAsync(Long orderId) {
        return orderProcessor.processOrderAsync(orderId);
    }

    public List<CustomerDto> getAllCustomers() {
        return customerService.getAllCustomers();
    }

}
