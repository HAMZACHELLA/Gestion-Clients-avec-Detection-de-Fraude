package com.example.AnalyticsService.model;

import java.util.ArrayList;
import java.util.List;

public class FraudResult {

    private String customerId;
    private boolean fraud;
    private List<String> reasons = new ArrayList<>();

    public FraudResult(String customerId) {
        this.customerId = customerId;
    }

    public void addReason(String reason){
        reasons.add(reason);
    }

    public List<String> getReasons(){
        return reasons;
    }

    public boolean isFraud(){
        return fraud;
    }

    public void setFraud(boolean fraud){
        this.fraud = fraud;
    }

    public String getCustomerId(){
        return customerId;
    }
}