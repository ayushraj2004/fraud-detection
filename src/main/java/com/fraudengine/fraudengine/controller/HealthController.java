package com.fraudengine.fraudengine.controller;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Map<String, Object> health() {

        return Map.of(
            "application", "Fraud Scoring Engine",
            "status", "UP",
            "message", "Backend is running successfully"
        );
    }
}