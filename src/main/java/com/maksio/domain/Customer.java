package com.maksio.domain;

import com.maksio.validator.Validation;

public record Customer(Long id, String name, String email) {
    public Customer {
        Validation.requireNonNullValue(id, "Customer id");
        Validation.requireNotBlank(name, "Customer name");
        Validation.requireNotBlank(email, "Customer email");
    }
}
