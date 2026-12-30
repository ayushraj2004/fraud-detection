package com.fraudengine.fraudengine.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fraudengine.fraudengine.entity.UserScoreEntity;
import com.fraudengine.fraudengine.service.EventDemoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/demo")
public class EventDemoController {
    private final EventDemoService service;

    public EventDemoController(EventDemoService service) {
        this.service = service;
    }

    @PostMapping("/clients/register")
    @ResponseStatus(HttpStatus.CREATED)
    public EventDemoService.Registration register(@Valid @RequestBody RegisterRequest request) {
        return service.register(request.name());
    }

    @PostMapping("/events")
    @ResponseStatus(HttpStatus.CREATED)
    public UserScoreEntity submit(@RequestHeader("X-API-Key") String apiKey,
                                  @Valid @RequestBody EventRequest request) {
        return service.submit(apiKey, request.userId(), request.type(), request.metadata());
    }

    @GetMapping("/scores/{userId}")
    public UserScoreEntity score(@RequestHeader("X-API-Key") String apiKey,
                                 @PathVariable String userId) {
        return service.score(apiKey, userId);
    }

    public record RegisterRequest(@NotBlank String name) {
    }

    public record EventRequest(@NotBlank String userId,
                               @NotBlank String type,
                               @NotNull JsonNode metadata) {
    }
}
