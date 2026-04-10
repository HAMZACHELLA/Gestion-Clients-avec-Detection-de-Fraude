package com.example.AnalyticsService.rules;

import customer.events.CustomerEvent;
import org.springframework.stereotype.Component;

import com.example.AnalyticsService.rules.implInterface.FraudRule;

import java.util.Set;

@Component
public class DisposableEmailRule implements FraudRule {

    private static final Set<String> DISPOSABLE = Set.of(
        "tempmail.com",
        "mailinator.com",
        "10minutemail.com"
    );

    @Override
    public boolean matches(CustomerEvent event) {

        String email = event.getEmail();

        if(email == null || !email.contains("@"))
            return true;

        String domain = email.substring(email.indexOf("@") + 1);

        return DISPOSABLE.contains(domain);
    }

    @Override
    public String reason() {
        return "Disposable email domain";
    }
}
