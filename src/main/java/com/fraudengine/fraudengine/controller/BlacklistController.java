package com.fraudengine.fraudengine.controller;

import com.fraudengine.fraudengine.entity.BlacklistEntryEntity;
import com.fraudengine.fraudengine.repository.BlacklistRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/blacklist")
public class BlacklistController {
    private final BlacklistRepository repository;

    public BlacklistController(BlacklistRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BlacklistEntryEntity add(@Valid @RequestBody AddBlacklistRequest request) {
        BlacklistEntryEntity entry = new BlacklistEntryEntity();
        entry.setType(request.type().toUpperCase());
        entry.setValue(request.value());
        entry.setReason(request.reason());
        return repository.save(entry);
    }

    @GetMapping
    public List<BlacklistEntryEntity> all() {
        return repository.findAll();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        repository.deleteById(id);
    }

    public record AddBlacklistRequest(
            @NotBlank String type,
            @NotBlank String value,
            String reason) {
    }
}
