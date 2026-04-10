package com.example.AnalyticsService.kafka;
import org.springframework.kafka.annotation.KafkaListener; 
import org.springframework.stereotype.Service;

import com.example.AnalyticsService.model.FraudResult;
import com.example.AnalyticsService.service.FraudDetectionService;
import com.example.AnalyticsService.service.FraudResultStoreService;
import com.google.protobuf.InvalidProtocolBufferException;

import customer.events.CustomerEvent;





@Service
public class KafkaConsumer {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(KafkaConsumer.class);

    private final FraudDetectionService fraudService;
    private final FraudResultStoreService resultStoreService;

    public KafkaConsumer(FraudDetectionService fraudService, FraudResultStoreService resultStoreService) {
        this.fraudService = fraudService;
        this.resultStoreService = resultStoreService;
    }

    @KafkaListener(topics = "customer", groupId = "analytics-group")
    public void consumeEvent(byte[] event) { 
        
        
        try {
            log.info("Received raw bytes length: {}", event.length);
            CustomerEvent customerEvent = CustomerEvent.parseFrom(event);

            log.info("Received customer event: [customerId={}, customerName={}, customerEmail={}]",
                customerEvent.getCustomerId(), 
                customerEvent.getName(), 
                customerEvent.getEmail());

            // fraud detection
            FraudResult result = fraudService.check(customerEvent);
            resultStoreService.save(result);

            if (result.isFraud()) {
                log.warn("FRAUD detected for customer {} reasons={}",
                        result.getCustomerId(),
                        result.getReasons());
            } else {
                log.info("Customer {} passed fraud checks",
                        result.getCustomerId());
            }
        } catch (InvalidProtocolBufferException e) {
            log.error("Error deserializing customer event: {}", e.getMessage());
        }

    }

}
