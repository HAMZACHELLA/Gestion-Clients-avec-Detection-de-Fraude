package com.example.authservice.service;

import java.util.Optional;
import com.example.authservice.model.User;

public interface UserService {

    Optional<User> findByEmail(String email);
    

}
