package com.maksio.domain;

import com.maksio.validator.Validation;

public record Customer(Long id, String name, String email) {
    public Customer {
        Validation.requireNotBlank(name, "Customer name");
        Validation.requireNotBlank(email, "Customer email");
    }

    public Customer withId(Long id) {
        return new Customer(id, name, email);
    }
}
