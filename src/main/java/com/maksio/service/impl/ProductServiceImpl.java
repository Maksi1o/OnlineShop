package com.maksio.service.impl;

import com.maksio.domain.Product;
import com.maksio.dto.CreateProductRequest;
import com.maksio.dto.ProductDto;
import com.maksio.dto.UpdateProductRequest;
import com.maksio.exception.ProductNotFoundException;
import com.maksio.mapper.ProductMapper;
import com.maksio.repository.ProductRepository;
import com.maksio.service.ProductService;
import com.maksio.validator.Validation;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;

    @Override
    public ProductDto addProduct(CreateProductRequest request) {
        Validation.requireNonNullValue(request, "Product request");
        return ProductMapper.toDto(productRepository.save(request.toProduct()));
    }

    @Override
    public ProductDto getProductById(Long id) {
        return ProductMapper.toDto(requireProduct(id));
    }

    @Override
    public List<ProductDto> getAllProducts() {
        return productRepository.findAll().stream()
            .map(ProductMapper::toDto)
            .toList();
    }

    @Override
    public ProductDto updateProduct(Long id, UpdateProductRequest request) {
        Validation.requireNonNullValue(request, "Update request");
        Product product = requireProduct(id);
        product.update(request.price(), request.availableQuantity());
        return ProductMapper.toDto(product);
    }

    @Override
    public void removeProduct(Long id) {
        requireProduct(id);
        productRepository.deleteById(id);
    }

    private Product requireProduct(Long id) {
        Validation.requireNonNullValue(id, "Product id");
        return productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));
    }
}
