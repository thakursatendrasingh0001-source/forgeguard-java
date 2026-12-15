package com.forgeguard.engine;

import com.forgeguard.domain.Incident;
import com.forgeguard.domain.PowerSample;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Deterministic, explainable threshold rules. Thresholds are demo defaults, not a compliance claim. */
@Component
public class PowerQualityAnalyzer {
    public List<Incident> analyze(PowerSample s) {
        List<Incident> found = new ArrayList<>();
        if (s.voltageRms() < 207.0) add(found, s, Incident.Severity.WARNING, "VOLTAGE_SAG",
                "RMS voltage is below the demo lower-voltage threshold (207 V).",
                List.of("Check upstream supply and feeder loading", "Inspect loose connections", "Compare readings at the incoming panel"));
        if (s.voltageRms() > 253.0) add(found, s, Incident.Severity.CRITICAL, "VOLTAGE_SWELL",
                "RMS voltage is above the demo upper-voltage threshold (253 V).",
                List.of("Escalate to the electrical maintenance team", "Verify regulator and neutral integrity", "Protect sensitive loads pending inspection"));
        if (s.frequencyHz() < 49.5 || s.frequencyHz() > 50.5) add(found, s, Incident.Severity.WARNING, "FREQUENCY_DEVIATION",
                "Frequency is outside the configurable 49.5–50.5 Hz demo band.",
                List.of("Verify the frequency meter", "Check generator or grid operating conditions"));
        if (s.thdPercent() > 8.0) add(found, s, Incident.Severity.WARNING, "HARMONIC_DISTORTION",
                "Total harmonic distortion exceeds the demo 8% alert threshold.",
                List.of("Inspect nonlinear loads and drive filters", "Capture a detailed harmonic spectrum"));
        if (found.isEmpty()) add(found, s, Incident.Severity.INFO, "NORMAL",
                "No configured demo rule was triggered for this sample.", List.of("Continue monitoring"));
        return List.copyOf(found);
    }
    private void add(List<Incident> out, PowerSample s, Incident.Severity severity, String type, String why, List<String> actions) {
        out.add(new Incident(UUID.randomUUID(), s.timestamp(), severity, type, why, actions, s));
    }
}
