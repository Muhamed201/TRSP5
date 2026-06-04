package org.example.trsp5.controller;

import org.example.trsp5.dto.HealthResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @Value("${app.env:local}")
    private String appEnv;

    @GetMapping("/health")
    public HealthResponse health() {
        return new HealthResponse("ok", appEnv);
    }
}
