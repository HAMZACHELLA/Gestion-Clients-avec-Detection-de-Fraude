package com.example.AnalyticsService.service;

import com.example.AnalyticsService.entity.FraudCheckRecord;
import com.example.AnalyticsService.model.FraudResult;
import com.example.AnalyticsService.repository.FraudCheckRecordRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class FraudResultStoreService {

    private static final String REASON_SEPARATOR = "||";

    private final FraudCheckRecordRepository fraudCheckRecordRepository;

    public FraudResultStoreService(FraudCheckRecordRepository fraudCheckRecordRepository) {
        this.fraudCheckRecordRepository = fraudCheckRecordRepository;
    }

    public void save(FraudResult result) {
        FraudCheckRecord record = new FraudCheckRecord();
        record.setCustomerId(result.getCustomerId());
        record.setFraud(result.isFraud());
        record.setReasons(serializeReasons(result.getReasons()));
        record.setCheckedAt(Instant.now());

        fraudCheckRecordRepository.save(record);
    }

    public List<FraudResult> getFraudAccounts() {
        Map<String, FraudCheckRecord> latestByCustomer = getLatestByCustomer(
                fraudCheckRecordRepository.findAllByOrderByCheckedAtDesc()
        );

        return latestByCustomer.values().stream()
                .filter(FraudCheckRecord::isFraud)
                .sorted(Comparator.comparing(FraudCheckRecord::getCustomerId))
                .map(this::toFraudResult)
                .toList();
    }

    public List<FraudResult> getPassedAccounts() {
        Map<String, FraudCheckRecord> latestByCustomer = getLatestByCustomer(
                fraudCheckRecordRepository.findAllByOrderByCheckedAtDesc()
        );

        return latestByCustomer.values().stream()
                .filter(record -> !record.isFraud())
                .sorted(Comparator.comparing(FraudCheckRecord::getCustomerId))
                .map(this::toFraudResult)
                .toList();
    }

    private Map<String, FraudCheckRecord> getLatestByCustomer(List<FraudCheckRecord> records) {
        Map<String, FraudCheckRecord> latestByCustomer = new HashMap<>();
        for (FraudCheckRecord record : records) {
            latestByCustomer.putIfAbsent(record.getCustomerId(), record);
        }
        return latestByCustomer;
    }

    private FraudResult toFraudResult(FraudCheckRecord record) {
        FraudResult result = new FraudResult(record.getCustomerId());
        result.setFraud(record.isFraud());
        deserializeReasons(record.getReasons()).forEach(result::addReason);
        return result;
    }

    private String serializeReasons(List<String> reasons) {
        if (reasons == null || reasons.isEmpty()) {
            return "";
        }
        return String.join(REASON_SEPARATOR, reasons);
    }

    private List<String> deserializeReasons(String reasons) {
        if (reasons == null || reasons.isBlank()) {
            return List.of();
        }

        return Arrays.stream(reasons.split(Pattern.quote(REASON_SEPARATOR), -1))
                .filter(reason -> !reason.isBlank())
                .toList();
    }
}
