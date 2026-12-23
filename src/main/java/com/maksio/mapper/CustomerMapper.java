package com.maksio.mapper;

import com.maksio.domain.Customer;
import com.maksio.dto.CustomerDto;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Objects;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CustomerMapper {
    public static CustomerDto toDto(Customer customer) {
        Objects.requireNonNull(customer, "Customer cannot be null.");
        return new CustomerDto(
            customer.id(),
            customer.name()
        );
    }
}
