package com.management.Clients.service.Impl;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.management.Clients.dto.CustomerRequestDTO;
import com.management.Clients.dto.CustomerResponseDTO;
import com.management.Clients.entity.Customer;
import com.management.Clients.exception.EmailAlreadyExistsException;
import com.management.Clients.exception.CustomerNotFoundException;
import com.management.Clients.grpc.BillingServiceGrpcClient;
import com.management.Clients.kafka.KafkaProducer;
import com.management.Clients.kafka.UserRegisteredEvent;
import com.management.Clients.mapper.CustomerMapper;
import com.management.Clients.repository.CustomerRepository;
import com.management.Clients.service.CustomerService;

import jakarta.validation.constraints.Email;


@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;
    private final BillingServiceGrpcClient billingServiceGrpcClient;
    private final KafkaProducer kafkaProducer;

    public CustomerServiceImpl(CustomerRepository customerRepository, CustomerMapper customerMapper, BillingServiceGrpcClient billingServiceGrpcClient, KafkaProducer kafkaProducer) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
        this.billingServiceGrpcClient = billingServiceGrpcClient;
        this.kafkaProducer = kafkaProducer;
    }

    @Override
    public List<CustomerResponseDTO> getCustomers() {
        List<Customer> customers = customerRepository.findAll();

        List<CustomerResponseDTO> customerDTOs = customers.stream()
            .map(customerMapper::toDTO).toList();

        return customerDTOs;
    }

    @Override
    public CustomerResponseDTO createCustomer(CustomerRequestDTO customerRequestDTO) {

        if(customerRepository.existsByEmail(customerRequestDTO.getEmail())) {
            throw new EmailAlreadyExistsException("Email already in use");
        }

        Customer savedCustomer = customerRepository.save(
                customerMapper.toEntity(customerRequestDTO));

            billingServiceGrpcClient.createBillingAccount(
                savedCustomer.getId().toString(),
                savedCustomer.getName(),
                savedCustomer.getEmail()
            );

        kafkaProducer.sendEvent(savedCustomer);
        
        return customerMapper.toDTO(savedCustomer);
    }

    @Override
    public CustomerResponseDTO createCustomer(UserRegisteredEvent event) {
        CustomerRequestDTO request = new CustomerRequestDTO();
        request.setName(event.getName());
        request.setEmail(event.getEmail());
        request.setAddress(event.getAddress());
        request.setDateOfBirth(event.getDateOfBirth());
        request.setRegisteredDate(LocalDate.now().toString());

        return createCustomer(request);
    }

    @Override
    public CustomerResponseDTO updateCustomer(UUID id, CustomerRequestDTO customerRequestDTO) {
        Customer existingCustomer = customerRepository.findById(id).orElseThrow(() -> 
            new CustomerNotFoundException("Customer with id " + id + " not found"));

        if(customerRepository.existsByEmailAndIdNot(customerRequestDTO.getEmail(), id)) {
            throw new EmailAlreadyExistsException("Email already in use");
        }

        existingCustomer.setName(customerRequestDTO.getName());
        existingCustomer.setEmail(customerRequestDTO.getEmail());
        existingCustomer.setAddress(customerRequestDTO.getAddress());
        existingCustomer.setDateOfBirth(LocalDate.parse(customerRequestDTO.getDateOfBirth()));

        Customer updatedCustomer = customerRepository.save(existingCustomer);
        return customerMapper.toDTO(updatedCustomer);
    }

    @Override
    public void deleteCustomer(UUID id) {
        Customer existingCustomer = customerRepository.findById(id).orElseThrow(() -> 
            new CustomerNotFoundException("Customer with id " + id + " not found"));
        customerRepository.delete(existingCustomer);
    }
}
