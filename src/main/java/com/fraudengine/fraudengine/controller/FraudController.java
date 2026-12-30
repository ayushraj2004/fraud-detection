package com.fraudengine.fraudengine.controller;

import com.fraudengine.fraudengine.entity.FraudResultEntity;
import com.fraudengine.fraudengine.model.TransactionRequest;
import com.fraudengine.fraudengine.repository.FraudResultRepository;
import com.fraudengine.fraudengine.service.FraudScoringService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/fraud")
public class FraudController {
    private final FraudScoringService service;
    private final FraudResultRepository results;

    public FraudController(FraudScoringService service, FraudResultRepository results) {
        this.service = service;
        this.results = results;
    }

    @PostMapping("/score")
    @ResponseStatus(HttpStatus.CREATED)
    public FraudResultEntity score(@Valid @RequestBody TransactionRequest request) {
        return service.score(request);
    }

    @GetMapping("/results")
    public List<FraudResultEntity> results() {
        return results.findAll();
    }

    @GetMapping("/results/{id}")
    public FraudResultEntity result(@PathVariable UUID id) {
        return results.findById(id).orElseThrow(() -> new IllegalArgumentException("Result not found"));
    }
}
