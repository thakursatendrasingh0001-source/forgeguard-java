package com.forgeguard.engine;

import com.forgeguard.domain.Incident;
import com.forgeguard.domain.PowerSample;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class PowerQualityAnalyzerTest {
    private final PowerQualityAnalyzer analyzer = new PowerQualityAnalyzer();
    @Test void detectsVoltageSag() {
        var sample = new PowerSample(Instant.parse("2026-01-01T00:00:00Z"), 195, 10, 50, 2);
        var result = analyzer.analyze(sample);
        assertTrue(result.stream().anyMatch(i -> i.eventType().equals("VOLTAGE_SAG")));
    }
    @Test void normalSampleProducesInformationalEvent() {
        var sample = new PowerSample(Instant.now(), 230, 5, 50, 2);
        var result = analyzer.analyze(sample);
        assertEquals(1, result.size());
        assertEquals(Incident.Severity.INFO, result.getFirst().severity());
    }
    @Test void detectsHarmonicsAndFrequencyTogether() {
        var sample = new PowerSample(Instant.now(), 230, 5, 48.8, 12);
        var result = analyzer.analyze(sample);
        assertEquals(2, result.size());
    }
}
