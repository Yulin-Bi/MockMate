package com.mockmate.interview.controller;

import com.mockmate.interview.dto.InterviewConfigRequest;
import com.mockmate.interview.dto.InterviewConfigResponse;
import com.mockmate.interview.service.InterviewConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interviews/configs")
@RequiredArgsConstructor
public class InterviewConfigController {

    private final InterviewConfigService configService;

    @PostMapping
    public ResponseEntity<InterviewConfigResponse> createConfig(@Valid @RequestBody InterviewConfigRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(configService.createConfig(request));
    }

    @GetMapping
    public ResponseEntity<List<InterviewConfigResponse>> listActiveConfigs() {
        return ResponseEntity.ok(configService.listActiveConfigs());
    }

    @GetMapping("/all")
    public ResponseEntity<List<InterviewConfigResponse>> listAllConfigs() {
        return ResponseEntity.ok(configService.listAllConfigs());
    }

    @GetMapping("/{configId}")
    public ResponseEntity<InterviewConfigResponse> getConfig(@PathVariable Long configId) {
        return ResponseEntity.ok(configService.getConfig(configId));
    }

    @PutMapping("/{configId}")
    public ResponseEntity<InterviewConfigResponse> updateConfig(
            @PathVariable Long configId, @Valid @RequestBody InterviewConfigRequest request) {
        return ResponseEntity.ok(configService.updateConfig(configId, request));
    }

    @DeleteMapping("/{configId}")
    public ResponseEntity<Void> deleteConfig(@PathVariable Long configId) {
        configService.deleteConfig(configId);
        return ResponseEntity.noContent().build();
    }
}
