package org.flight.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

/**
 * A quick "is the app running?" check, used by the hosting platform and the keep-alive ping.
 * It does not touch the database, so calling it often does not keep the database awake.
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    @GetMapping
    public Map<String, String> health() {
        return Map.of(
                "status", "UP",
                "time", Instant.now().toString());
    }
}
