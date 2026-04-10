package com.example.AnalyticsService.rules;

import customer.events.CustomerEvent;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

import com.example.AnalyticsService.rules.implInterface.FraudRule;


@Component
public class EmailFormatRule implements FraudRule {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    @Override
    public boolean matches(CustomerEvent event) {

        String email = event.getEmail();

        if(email == null)
            return true;

        return !EMAIL_PATTERN.matcher(email).matches();
    }

    @Override
    public String reason() {
        return "Invalid email format";
    }
}