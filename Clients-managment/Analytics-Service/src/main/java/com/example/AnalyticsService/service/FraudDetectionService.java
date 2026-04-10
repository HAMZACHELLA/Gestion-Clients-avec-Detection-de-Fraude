package com.example.AnalyticsService.service;

import com.example.AnalyticsService.model.FraudResult;
import com.example.AnalyticsService.rules.implInterface.FraudRule;
import customer.events.CustomerEvent;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.ArrayList;


@Service
public class FraudDetectionService {

    private final List<FraudRule> rules;

    public FraudDetectionService(List<FraudRule> rules) {
        this.rules = rules;
    }

    public FraudResult check(CustomerEvent event){

        FraudResult result = new FraudResult(event.getCustomerId());

        for(FraudRule rule : rules){

            if(rule.matches(event)){
                result.addReason(rule.reason());
            }

        }

        result.setFraud(!result.getReasons().isEmpty());

        return result;
    }
}