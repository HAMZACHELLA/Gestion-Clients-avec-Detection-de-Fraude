package com.management.Clients.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.management.Clients.exception.EmailAlreadyExistsException;
import com.management.Clients.service.CustomerService;

@Service
public class UserRegisteredConsumer {

    private static final Logger log = LoggerFactory.getLogger(UserRegisteredConsumer.class);

    private final CustomerService customerService;
    private final ObjectMapper objectMapper;

    public UserRegisteredConsumer(CustomerService customerService, ObjectMapper objectMapper) {
        this.customerService = customerService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "user-registered")
    public void handleUserRegistered(String payload) {
        UserRegisteredEvent event;
        try {
            event = objectMapper.readValue(payload, UserRegisteredEvent.class);
        } catch (JsonProcessingException ex) {
            log.error("Failed to parse UserRegisteredEvent payload: {}", payload, ex);
            return;
        }

        try {
            customerService.createCustomer(event);
        } catch (EmailAlreadyExistsException ex) {
            log.warn("Customer already exists for email {}", event.getEmail());
        } catch (RuntimeException ex) {
            log.error("Failed to handle UserRegisteredEvent", ex);
            throw ex;
        }
    }
}
