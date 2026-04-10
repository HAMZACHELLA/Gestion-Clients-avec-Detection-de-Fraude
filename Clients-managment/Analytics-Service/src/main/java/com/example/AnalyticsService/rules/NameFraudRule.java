package com.example.AnalyticsService.rules;

import customer.events.CustomerEvent;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

import com.example.AnalyticsService.rules.implInterface.FraudRule;


@Component
public class NameFraudRule implements FraudRule {

    private static final Pattern SUSPICIOUS =
        Pattern.compile("test|fake|admin|bot", Pattern.CASE_INSENSITIVE);

    @Override
    public boolean matches(CustomerEvent event) {

        String name = event.getName();

        if(name == null)
            return true;

        return SUSPICIOUS.matcher(name).find();
    }

    @Override
    public String reason() {
        return "Suspicious name";
    }
}