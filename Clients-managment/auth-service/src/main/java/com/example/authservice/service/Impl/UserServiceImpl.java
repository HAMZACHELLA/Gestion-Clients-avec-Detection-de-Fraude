package com.example.authservice.service.Impl;
import org.springframework.stereotype.Service;

import com.example.authservice.service.UserService;
import com.example.authservice.model.User;
import java.util.Optional;
import com.example.authservice.repository.UerRepository;

@Service
public class UserServiceImpl implements UserService {
    private final UerRepository userRepository;

    public UserServiceImpl(UerRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return Optional.ofNullable(userRepository.findByEmail(email));
    }

}
