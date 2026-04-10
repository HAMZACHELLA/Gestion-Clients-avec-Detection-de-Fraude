package com.example.AnalyticsService.rules.implInterface;

import customer.events.CustomerEvent;

public interface FraudRule {

    boolean matches(CustomerEvent event);

    String reason();
}