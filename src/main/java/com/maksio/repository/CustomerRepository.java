package com.maksio.repository;

import com.maksio.domain.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository {
    Customer save(Customer customer);

    Optional<Customer> findById(Long id);

    List<Customer> findAll();
}
