package com.maksio.repository;

import com.maksio.domain.Customer;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryCustomerRepositoryTest {
    private static final Customer JARO = new Customer(null, "Jaro", "jaro@shop.com");
    private static final Customer WALDEMAR = new Customer(99L, "Waldemar", "waldo@shop.com");

    private final CustomerRepository customerRepository = new InMemoryCustomerRepository();

    @Test
    void shouldStoreCopyOfCustomerWithNextId() {
        customerRepository.save(JARO);

        Customer saved = customerRepository.save(WALDEMAR);

        assertThat(saved).isEqualTo(new Customer(2L, "Waldemar", "waldo@shop.com"));
        assertThat(customerRepository.findById(2L)).contains(saved);
        assertThat(customerRepository.findById(99L)).isEmpty();
    }

    @Test
    void shouldNotAddLaterCustomersToReturnedList() {
        Customer jaro = customerRepository.save(JARO);
        List<Customer> customers = customerRepository.findAll();

        customerRepository.save(WALDEMAR);

        assertThat(customers).containsExactly(jaro);
    }
}
