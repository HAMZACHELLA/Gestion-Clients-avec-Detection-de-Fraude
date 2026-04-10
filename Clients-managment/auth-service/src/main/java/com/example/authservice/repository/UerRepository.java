package com.example.authservice.repository;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.authservice.model.User;


public interface UerRepository extends JpaRepository<User, UUID> {
    User findByEmail(String email);
    
}
