package com.maksio.service.impl;

import com.maksio.domain.Customer;
import com.maksio.dto.CustomerDto;
import com.maksio.repository.CustomerRepository;
import com.maksio.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {
    @Mock
    private CustomerRepository customerRepository;

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerServiceImpl(customerRepository);
    }

    @Test
    void shouldReturnCustomersInRepositoryOrder() {
        when(customerRepository.findAll()).thenReturn(List.of(
            new Customer(1L, "Waldemar", "waldo@shop.com"),
            new Customer(2L, "Jaro", "jaro@shop.com")));

        List<CustomerDto> customers = customerService.getAllCustomers();

        assertThat(customers).containsExactly(new CustomerDto(1L, "Waldemar"), new CustomerDto(2L, "Jaro"));
    }
}
