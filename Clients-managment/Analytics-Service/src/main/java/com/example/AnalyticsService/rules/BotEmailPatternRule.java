package com.example.AnalyticsService.rules;

import customer.events.CustomerEvent;
import org.springframework.stereotype.Component;

import com.example.AnalyticsService.rules.implInterface.FraudRule;

import java.util.regex.Pattern;

@Component
public class BotEmailPatternRule implements FraudRule {

    private static final Pattern BOT =
        Pattern.compile(".*\\d{3,}@");

    @Override
    public boolean matches(CustomerEvent event) {

        String email = event.getEmail();

        if(email == null)
            return true;

        return BOT.matcher(email).find();
    }

    @Override
    public String reason() {
        return "Bot email pattern";
    }
}