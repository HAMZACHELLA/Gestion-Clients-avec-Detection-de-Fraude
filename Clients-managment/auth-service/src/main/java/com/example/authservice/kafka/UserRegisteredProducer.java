package com.example.authservice.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class UserRegisteredProducer {

    private static final Logger log = LoggerFactory.getLogger(UserRegisteredProducer.class);
    private static final String TOPIC = "user-registered";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public UserRegisteredProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publish(UserRegisteredEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(TOPIC, event.getEmail(), payload)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish UserRegisteredEvent for {}", event.getEmail(), ex);
                    } else {
                        log.info("Published UserRegisteredEvent to topic {}", result.getRecordMetadata().topic());
                    }
                });
        } catch (JsonProcessingException ex) {
            log.error("Failed to serialize UserRegisteredEvent for {}", event.getEmail(), ex);
        }
    }
}
