package com.forgeguard.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record Incident(UUID id, Instant detectedAt, Severity severity, String eventType,
                       String explanation, List<String> recommendedActions, PowerSample sample) {
    public enum Severity { INFO, WARNING, CRITICAL }
}
