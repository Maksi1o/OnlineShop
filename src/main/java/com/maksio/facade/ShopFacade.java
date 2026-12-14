package com.maksio.facade;

import com.maksio.dto.*;
import com.maksio.service.CartService;
import com.maksio.service.ProductService;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class ShopFacade {
    private final ProductService productService;
    private final CartService cartService;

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
}
