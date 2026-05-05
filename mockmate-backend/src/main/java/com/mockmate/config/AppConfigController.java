package com.mockmate.config;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
public class AppConfigController {

    private final AppConfigService appConfigService;

    @PostMapping
    public ResponseEntity<AppConfigResponse> saveConfig(@Valid @RequestBody AppConfigRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(appConfigService.saveOrUpdateConfig(request));
    }

    @GetMapping
    public ResponseEntity<AppConfigResponse> getConfig() {
        return ResponseEntity.ok(appConfigService.getConfig());
    }
}
