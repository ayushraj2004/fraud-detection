package com.fraudengine.fraudengine.controller;

import com.fraudengine.fraudengine.repository.FraudResultRepository;
import com.fraudengine.fraudengine.repository.TransactionRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final TransactionRepository transactions;
    private final FraudResultRepository results;

    public DashboardController(TransactionRepository transactions, FraudResultRepository results) {
        this.transactions = transactions;
        this.results = results;
    }

    @GetMapping("/metrics")
    public Map<String, Long> metrics() {
        long total = transactions.count();
        long blocked = results.findAll().stream().filter(r -> "BLOCK".equals(r.getDecision())).count();
        long review = results.findAll().stream().filter(r -> "REVIEW".equals(r.getDecision())).count();
        return Map.of("totalTransactions", total, "blocked", blocked, "review", review);
    }
}
