package com.maksio.facade;

import com.maksio.domain.DiscountCode;
import com.maksio.dto.AddToCartRequest;
import com.maksio.dto.CartDto;
import com.maksio.dto.CreateProductRequest;
import com.maksio.dto.CustomerDto;
import com.maksio.dto.OrderDto;
import com.maksio.dto.ProductDto;
import com.maksio.dto.UpdateProductRequest;
import com.maksio.exception.CustomerNotFoundException;
import com.maksio.exception.EmptyCartException;
import com.maksio.exception.InsufficientStockException;
import com.maksio.exception.InvalidConfigurationException;
import com.maksio.exception.OrderNotFoundException;
import com.maksio.exception.OrderProcessingException;
import com.maksio.exception.ProductNotFoundException;
import com.maksio.exception.ValidationException;
import com.maksio.service.CartService;
import com.maksio.service.CustomerService;
import com.maksio.service.OrderProcessor;
import com.maksio.service.OrderService;
import com.maksio.service.ProductService;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Single entry point to shop.
 * Contains no business logic, only delegates calls to services.
 */
@RequiredArgsConstructor
public class ShopFacade {
    private final ProductService productService;
    private final CartService cartService;
    private final OrderService orderService;
    private final OrderProcessor orderProcessor;
    private final CustomerService customerService;

    /**
     * Adds new product to shop.
     *
     * @param request data of product to create
     * @return added product with assigned id
     * @throws ValidationException if the request is null or product data is invalid
     */
    public ProductDto addProduct(CreateProductRequest request) {
        return productService.addProduct(request);
    }

    /**
     * Returns product with given id.
     *
     * @param productId id of product to find
     * @return found product
     * @throws ValidationException      if product id is null
     * @throws ProductNotFoundException if product with given id does not exist
     */
    public ProductDto getProduct(Long productId) {
        return productService.getProductById(productId);
    }

    /**
     * Returns all products.
     *
     * @return list of products, empty if shop has none
     */
    public List<ProductDto> getAllProducts() {
        return productService.getAllProducts();
    }

    /**
     * Updates price and available quantity of product.
     *
     * @param productId id of product to update
     * @param request   new price and available quantity
     * @return updated product
     * @throws ValidationException      if any argument is null, price is invalid or quantity is negative
     * @throws ProductNotFoundException if product with given id does not exist
     */
    public ProductDto updateProduct(Long productId, UpdateProductRequest request) {
        return productService.updateProduct(productId, request);
    }

    /**
     * Removes product from catalog.
     *
     * @param productId id of product to remove
     * @throws ValidationException      if product id is null
     * @throws ProductNotFoundException if product with given id does not exist
     */
    public void removeProduct(Long productId) {
        productService.removeProduct(productId);
    }

    /**
     * Adds product to customer's cart.
     *
     * @param customerId id of cart owner
     * @param request    product id, chosen configuration and quantity
     * @return updated cart
     * @throws ValidationException           if any argument is null or quantity is not positive
     * @throws ProductNotFoundException      if product with given id does not exist
     * @throws InvalidConfigurationException if configuration is not allowed for product
     * @throws InsufficientStockException    if not enough items in stock
     */
    public CartDto addToCart(Long customerId, AddToCartRequest request) {
        return cartService.addToCart(customerId, request);
    }

    /**
     * Removes item from customer's cart.
     *
     * @param customerId id of cart owner
     * @param itemIndex  position of item in cart, counted from 0
     * @return updated cart
     * @throws ValidationException if customer id is null or item index is out of range
     */
    public CartDto removeFromCart(Long customerId, int itemIndex) {
        return cartService.removeFromCart(customerId, itemIndex);
    }

    /**
     * Returns customer's cart.
     *
     * @param customerId id of cart owner
     * @return customer's cart, empty if customer has not added anything yet
     * @throws ValidationException if customer id is null
     */
    public CartDto getCart(Long customerId) {
        return cartService.getCart(customerId);
    }

    /**
     * Places order from customer's cart.
     * Decreases stock of ordered products and clears cart.
     *
     * @param customerId   id of customer placing order
     * @param discountCode discount code, NONE if customer has no code
     * @return placed order with assigned id
     * @throws ValidationException        if any argument is null
     * @throws CustomerNotFoundException  if customer with given id does not exist
     * @throws EmptyCartException         if customer's cart is empty
     * @throws ProductNotFoundException   if product from cart no longer exists
     * @throws InsufficientStockException if not enough items in stock
     */
    public OrderDto placeOrder(Long customerId, DiscountCode discountCode) {
        return orderService.placeOrder(customerId, discountCode);
    }

    /**
     * Returns order with given id.
     *
     * @param orderId id of order to find
     * @return found order
     * @throws ValidationException    if order id is null
     * @throws OrderNotFoundException if order with given id does not exist
     */
    public OrderDto getOrder(Long orderId) {
        return orderService.getOrderById(orderId);
    }

    /**
     * Processes order and generates its invoice.
     * Marks order as processed, so each order can be processed only once.
     *
     * @param orderId id of order to process
     * @return invoice as text
     * @throws ValidationException      if order id is null
     * @throws OrderNotFoundException   if order with given id does not exist
     * @throws OrderProcessingException if order is already processed
     */
    public String processOrder(Long orderId) {
        return orderProcessor.processOrder(orderId);
    }

    /**
     * Processes multiple orders concurrently.
     * If any order fails, exception is thrown and no invoices are returned,
     * but orders processed before failure stay processed.
     *
     * @param orderIds ids of orders to process
     * @return invoices in same order as given ids
     * @throws ValidationException      if any order id is null
     * @throws OrderNotFoundException   if any order does not exist
     * @throws OrderProcessingException if any order is already processed
     */
    public List<String> processOrders(List<Long> orderIds) {
        return orderProcessor.processOrders(orderIds);
    }

    /**
     * Processes order asynchronously.
     * Returns immediately, invoice is generated in background.
     *
     * @param orderId id of order to process
     * @return future with invoice; completes exceptionally with same exceptions as processOrder
     */
    public CompletableFuture<String> processOrderAsync(Long orderId) {
        return orderProcessor.processOrderAsync(orderId);
    }

    /**
     * Returns all customers.
     *
     * @return list of customers, empty if there are none
     */
    public List<CustomerDto> getAllCustomers() {
        return customerService.getAllCustomers();
    }
}
