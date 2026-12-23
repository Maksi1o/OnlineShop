package com.maksio.service;

import com.maksio.dto.CustomerDto;

import java.util.List;

/**
 * Gives access to shop customers.
 */
public interface CustomerService {
    /**
     * Returns all customers.
     *
     * @return list of customers, empty if there are none
     */
    List<CustomerDto> getAllCustomers();
}
