package com.management.Clients.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.management.Clients.dto.CustomerRequestDTO;
import com.management.Clients.dto.CustomerResponseDTO;
import com.management.Clients.dto.validators.CreateCustomerValidationGroup;
import com.management.Clients.service.CustomerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.jaxb.SpringDataJaxb.PageRequestDto;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/customers")
@Tag(name = "Customer Management", description = "APIs for managing customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    @Operation(summary = "Get all customers", description = "Retrieve a list of all customers")
    public ResponseEntity<List<CustomerResponseDTO>> getCustomers() {
        List<CustomerResponseDTO> customers = customerService.getCustomers();
        return ResponseEntity.ok().body(customers);
    }

    @PostMapping("/create")
    @Operation(summary = "Create a new customer", description = "Create a new customer with the provided details")
    public ResponseEntity<CustomerResponseDTO> createCustomer(
        @Validated({Default.class, CreateCustomerValidationGroup.class}) 
        @RequestBody CustomerRequestDTO pageRequestDto) {
        
        CustomerResponseDTO createdCustomer = customerService.createCustomer(pageRequestDto);
        return ResponseEntity.ok().body(createdCustomer);
    }

    @PutMapping("/update/{id}")
    @Operation(summary = "Update an existing customer", description = "Update the details of an existing customer by ID")
    public ResponseEntity<CustomerResponseDTO> updateCustomer(
        @PathVariable UUID id, 
        @RequestBody @Validated({Default.class}) CustomerRequestDTO pageRequestDto) {

        CustomerResponseDTO updatedCustomer = customerService.updateCustomer(id, pageRequestDto);
        return ResponseEntity.ok().body(updatedCustomer);
    }

    @DeleteMapping("{id}")
    @Operation(summary = "Delete a customer", description = "Delete an existing customer by ID")
    public ResponseEntity<Void> deleteCustomer(@PathVariable UUID id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}