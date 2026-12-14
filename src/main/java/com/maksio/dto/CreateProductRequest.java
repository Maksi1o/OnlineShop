package com.maksio.dto;

import com.maksio.domain.Product;

public sealed interface CreateProductRequest
    permits CreateComputerRequest, CreateSmartphoneRequest, CreateElectronicsRequest {
    Product toProduct();
}
