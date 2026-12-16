package com.rajvastra.ecommerce.common.api;

import java.time.Instant;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class SampleApiController {
    @GetMapping("/status")
    public Map<String, Object> status() {
        return Map.of("application", "enterprise-ecommerce", "status", "RUNNING", "timestamp", Instant.now());
    }
}

