package com.maksio.service;

import com.maksio.dto.CreateProductRequest;
import com.maksio.dto.ProductDto;
import com.maksio.dto.UpdateProductRequest;

import java.util.List;

public interface ProductService {
    ProductDto addProduct(CreateProductRequest request);

    ProductDto getProductById(Long id);

    List<ProductDto> getAllProducts();

    ProductDto updateProduct(Long id, UpdateProductRequest request);

    void removeProduct(Long id);
}
