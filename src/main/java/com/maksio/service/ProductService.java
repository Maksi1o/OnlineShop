package com.maksio.service;

import com.maksio.dto.CreateProductRequest;
import com.maksio.dto.ProductDto;
import com.maksio.dto.UpdateProductRequest;
import com.maksio.exception.ProductNotFoundException;
import com.maksio.exception.ValidationException;

import java.util.List;

/**
 * Product manager: adds, removes, updates and lists products.
 */
public interface ProductService {
    /**
     * Adds new product to shop.
     *
     * @param request data of product to create
     * @return added product with assigned id
     * @throws ValidationException if request is null or product data is invalid
     */
    ProductDto addProduct(CreateProductRequest request);

    /**
     * Returns product with given id.
     *
     * @param id id of product to find
     * @return found product
     * @throws ValidationException      if id is null
     * @throws ProductNotFoundException if product with given id does not exist
     */
    ProductDto getProductById(Long id);

    /**
     * Returns all products.
     *
     * @return list of products, empty if shop has none
     */
    List<ProductDto> getAllProducts();

    /**
     * Updates price and available quantity of product.
     *
     * @param id      id of product to update
     * @param request new price and available quantity
     * @return updated product
     * @throws ValidationException      if any argument is null, price is invalid or quantity is negative
     * @throws ProductNotFoundException if product with given id does not exist
     */
    ProductDto updateProduct(Long id, UpdateProductRequest request);

    /**
     * Removes product from catalog.
     *
     * @param id id of product to remove
     * @throws ValidationException      if id is null
     * @throws ProductNotFoundException if product with given id does not exist
     */
    void removeProduct(Long id);
}
