package com.maksio.service.impl;

import com.maksio.dto.CustomerDto;
import com.maksio.mapper.CustomerMapper;
import com.maksio.repository.CustomerRepository;
import com.maksio.service.CustomerService;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;

    @Override
    public List<CustomerDto> getAllCustomers() {
        return customerRepository.findAll().stream()
            .map(CustomerMapper::toDto)
            .toList();
    }
}
