package com.management.Clients.service;

import java.util.List;
import java.util.UUID;

import com.management.Clients.dto.CustomerRequestDTO;
import com.management.Clients.dto.CustomerResponseDTO;
import com.management.Clients.kafka.UserRegisteredEvent;

public interface CustomerService {

    List<CustomerResponseDTO> getCustomers();

    CustomerResponseDTO createCustomer(CustomerRequestDTO customerRequestDTO);

    CustomerResponseDTO createCustomer(UserRegisteredEvent event);

    CustomerResponseDTO updateCustomer(UUID id, CustomerRequestDTO customerRequestDTO);

    void deleteCustomer(UUID id);
}
