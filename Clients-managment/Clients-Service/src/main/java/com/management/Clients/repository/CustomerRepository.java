package com.management.Clients.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.management.Clients.entity.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    Boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, UUID id);



    
}



