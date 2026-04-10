package com.example.AnalyticsService.controller;

import com.example.AnalyticsService.model.FraudResult;
import com.example.AnalyticsService.service.FraudResultStoreService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/analytics/accounts")
public class FraudAccountsController {

    private final FraudResultStoreService resultStoreService;

    public FraudAccountsController(FraudResultStoreService resultStoreService) {
        this.resultStoreService = resultStoreService;
    }

    @GetMapping("/fraud")
    public List<FraudResult> getFraudAccounts() {
        return resultStoreService.getFraudAccounts();
    }

    @GetMapping("/passed")
    public List<FraudResult> getPassedAccounts() {
        return resultStoreService.getPassedAccounts();
    }

}
