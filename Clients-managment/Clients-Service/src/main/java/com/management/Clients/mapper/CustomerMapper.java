package com.management.Clients.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.management.Clients.dto.CustomerRequestDTO;
import com.management.Clients.dto.CustomerResponseDTO;
import com.management.Clients.entity.Customer;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    @Mapping(target = "adress", source = "address")
    CustomerResponseDTO toDTO(Customer customer);

    Customer toEntity(CustomerRequestDTO customerRequestDTO);

}
