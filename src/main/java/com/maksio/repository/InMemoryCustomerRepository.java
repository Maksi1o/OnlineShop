package com.maksio.repository;

import com.maksio.domain.Customer;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryCustomerRepository implements CustomerRepository {
    private final Map<Long, Customer> customers = new TreeMap<>();
    private final AtomicLong idCounter = new AtomicLong();

    @Override
    public Customer save(Customer customer) {
        long id = idCounter.incrementAndGet();
        Customer savedCustomer = customer.withId(id);
        customers.put(id, savedCustomer);
        return savedCustomer;
    }

    @Override
    public Optional<Customer> findById(Long id) {
        return Optional.ofNullable(customers.get(id));
    }

    @Override
    public List<Customer> findAll() {
        return List.copyOf(customers.values());
    }
}
